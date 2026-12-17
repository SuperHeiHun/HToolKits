package com.heihun.toolkits.legacy.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;

/**
 * Small 1.12.2 coremod bridge. It replaces the gamma value read in EntityRenderer's
 * lightmap update with LegacyState.renderGamma(), and replaces the vanilla night-vision
 * branch with a client-only visual predicate. The rest of the renderer remains vanilla.
 */
public final class LegacyTransformer implements net.minecraft.launchwrapper.IClassTransformer {
    private static final String ENTITY_RENDERER = "net.minecraft.client.renderer.EntityRenderer";
    private static final String ENTITY_PLAYER_SP = "net.minecraft.client.entity.EntityPlayerSP";
    private static final String STATE = "com/heihun/toolkits/legacy/LegacyState";
    private static final String POTION_ACTIVE_DESCRIPTOR = "(Lnet/minecraft/potion/Potion;)Z";
    private static final String NIGHT_VISION_DESCRIPTOR = "(Lnet/minecraft/entity/EntityLivingBase;F)F";
    private static final String TAB_TPS = "com/heihun/toolkits/legacy/tabtps/LegacyTabTpsClient";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass != null && ("net.minecraft.client.gui.achievement.GuiStats$StatsGeneral".equals(transformedName)
                || "net.minecraft.client.gui.achievement.GuiStats$Stats".equals(transformedName)
                || "net.minecraft.client.gui.achievement.GuiStats$StatsMobsList".equals(transformedName))) {
            return transformStatsSearch(basicClass);
        }
        if (basicClass != null && ("net.minecraft.client.gui.GuiIngame".equals(transformedName)
                || "net.minecraft.client.gui.GuiNewChat".equals(transformedName))) return transformText(basicClass);
        if (basicClass != null && "net.minecraft.client.renderer.RenderGlobal".equals(transformedName)) {
            return transformOutline(basicClass);
        }
        if (basicClass != null && ("xaero.map.gui.GuiMap".equals(name) || "xaero.map.gui.GuiMap".equals(transformedName))) {
            return XaeroMapTransformer.transform(basicClass);
        }
        if (basicClass != null && ("net.minecraft.client.network.NetHandlerPlayClient".equals(transformedName)
                || "net.minecraft.client.gui.GuiPlayerTabOverlay".equals(transformedName))) {
            return transformTabTps(transformedName, basicClass);
        }
        if (basicClass != null && ENTITY_PLAYER_SP.equals(transformedName)) return transformPortalInventory(basicClass);
        if (basicClass == null || (!ENTITY_RENDERER.equals(name) && !ENTITY_RENDERER.equals(transformedName))) {
            return basicClass;
        }
        ClassReader reader = new ClassReader(basicClass);
        ClassWriter writer = new ClassWriter(reader, 0);
        final int[] targets = new int[3];
        final String classOwner = reader.getClassName();
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String methodName, String descriptor, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, methodName, descriptor, signature, exceptions);
                String mappedMethod = mapMethodName(classOwner, methodName, descriptor);
                if ("(F)V".equals(descriptor) && isAnyName(methodName, mappedMethod, "renderRainSnow", "func_78474_d")) {
                    return new MethodVisitor(Opcodes.ASM5, delegate) {
                        @Override public void visitCode() {
                            super.visitCode();
                            visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "isWeatherHidden", "()Z", false);
                            org.objectweb.asm.Label show = new org.objectweb.asm.Label();
                            visitJumpInsn(Opcodes.IFEQ, show);
                            visitInsn(Opcodes.RETURN);
                            visitLabel(show);
                            visitFrame(Opcodes.F_SAME, 0, null, 0, null);
                        }
                    };
                }
                // 只拦截落雨粒子，保留原版雨声计算。
                if ("()V".equals(descriptor) && isAnyName(methodName, mappedMethod, "addRainParticles", "func_78484_h")) {
                    return new MethodVisitor(Opcodes.ASM5, delegate) {
                        @Override public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
                            if (opcode == Opcodes.INVOKEVIRTUAL && owner.equals("net/minecraft/client/multiplayer/WorldClient")
                                    && (name.equals("spawnParticle") || name.equals("func_175688_a"))
                                    && desc.equals("(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V")) {
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "rainParticle", "(L" + owner + ";" + desc.substring(1), false);
                            } else super.visitMethodInsn(opcode, owner, name, desc, itf);
                        }
                    };
                }
                final boolean visualUpdate = "(F)V".equals(descriptor)
                        && (isAnyName(methodName, mappedMethod, "updateLightmap", "func_78472_g")
                        || isAnyName(methodName, mappedMethod, "updateFogColor", "func_78466_h"));
                if (!visualUpdate) {
                    return delegate;
                }
                return new MethodVisitor(Opcodes.ASM5, delegate) {
                    @Override
                    public void visitFieldInsn(int opcode, String owner, String fieldName, String fieldDescriptor) {
                        String mappedField = mapFieldName(owner, fieldName, fieldDescriptor);
                        if (opcode == Opcodes.GETFIELD && "F".equals(fieldDescriptor)
                                && isAnyName(fieldName, mappedField, "gammaSetting", "field_74333_Y")) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "renderGamma",
                                    "(Ljava/lang/Object;)F", false);
                            targets[0]++;
                            return;
                        }
                        super.visitFieldInsn(opcode, owner, fieldName, fieldDescriptor);
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String calledName,
                                                String calledDescriptor, boolean isInterface) {
                        String mappedCalledName = mapMethodName(owner, calledName, calledDescriptor);
                        String mappedDescriptor = FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(calledDescriptor);
                        // Compare complete JVM descriptors, including the argument's ';' before ')Z'.
                        if (opcode != Opcodes.INVOKESTATIC && isAnyName(calledName, mappedCalledName,
                                "isPotionActive", "func_70644_a")
                                && POTION_ACTIVE_DESCRIPTOR.equals(mappedDescriptor)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "shouldFakeNightVision",
                                    "(Ljava/lang/Object;Ljava/lang/Object;)Z", false);
                            targets[1]++;
                            return;
                        }
                        if (opcode != Opcodes.INVOKESTATIC && isAnyName(calledName, mappedCalledName,
                                "getNightVisionBrightness", "func_180438_a")
                                && NIGHT_VISION_DESCRIPTOR.equals(mappedDescriptor)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "nightVisionBrightness",
                                    "(Ljava/lang/Object;Ljava/lang/Object;F)F", false);
                            targets[2]++;
                            return;
                        }
                        super.visitMethodInsn(opcode, owner, calledName, calledDescriptor, isInterface);
                    }
                };
            }
        }, 0);
        if (targets[0] != 1 || targets[1] < 2 || targets[2] < 2) {
            throw new IllegalStateException("Gamma 1.12.2 coremod could not locate EntityRenderer lightmap hooks: gamma="
                    + targets[0] + ", potion=" + targets[1] + ", nightVisionScale=" + targets[2]);
        }
        return writer.toByteArray();
    }

    private static byte[] transformStatsSearch(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor out = super.visitMethod(access, name, desc, signature, exceptions);
                if ("<init>".equals(name) || isAnyName(name, mapMethodName(reader.getClassName(), name, desc),
                        "sortByColumn", "func_148212_h")) return out;
                return new MethodVisitor(Opcodes.ASM5, out) {
                    @Override public void visitFieldInsn(int opcode, String owner, String field, String descriptor) {
                        super.visitFieldInsn(opcode, owner, field, descriptor);
                        if ((opcode == Opcodes.GETFIELD || opcode == Opcodes.GETSTATIC)
                                && "Ljava/util/List;".equals(descriptor)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, "com/heihun/toolkits/legacy/LegacyStatsSearch",
                                    "filter", "(Ljava/util/List;)Ljava/util/List;", false);
                        }
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }

    private static byte[] transformText(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor out = super.visitMethod(access, name, desc, signature, exceptions);
                boolean title = ("displayTitle".equals(name) || "func_175178_a".equals(name))
                        && "(Ljava/lang/String;Ljava/lang/String;III)V".equals(desc);
                boolean overlay = ("setOverlayMessage".equals(name) || "func_110326_a".equals(name))
                        && "(Ljava/lang/String;Z)V".equals(desc);
                boolean chat = ("printChatMessageWithOptionalDeletion".equals(name) || "func_146234_a".equals(name))
                        && "(Lnet/minecraft/util/text/ITextComponent;I)V".equals(desc);
                if (!title && !overlay && !chat) return out;
                return new MethodVisitor(Opcodes.ASM5, out) {
                    @Override public void visitCode() {
                        super.visitCode();
                        if (title) {
                            // 保留原版的 null 控制信号和标题计时，让未屏蔽的副标题仍可显示。
                            for (int slot = 1; slot <= 2; slot++) {
                                visitVarInsn(Opcodes.ALOAD, slot);
                                visitMethodInsn(Opcodes.INVOKESTATIC, STATE, slot == 1 ? "filterTitle" : "filterSubtitle",
                                        "(Ljava/lang/String;)Ljava/lang/String;", false);
                                visitVarInsn(Opcodes.ASTORE, slot);
                            }
                        } else {
                            visitVarInsn(Opcodes.ALOAD, 1);
                            visitMethodInsn(Opcodes.INVOKESTATIC, STATE, chat ? "blockChat" : "blockOverlay",
                                    chat ? "(Lnet/minecraft/util/text/ITextComponent;)Z" : "(Ljava/lang/String;)Z", false);
                            org.objectweb.asm.Label show = new org.objectweb.asm.Label();
                            visitJumpInsn(Opcodes.IFEQ, show);
                            visitInsn(Opcodes.RETURN);
                            visitLabel(show);
                            visitFrame(Opcodes.F_SAME, 0, null, 0, null);
                        }
                    }

                };
            }
        }, 0);
        return writer.toByteArray();
    }

    private static byte[] transformPortalInventory(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        String owner = reader.getClassName();
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!"()V".equals(descriptor) || !isAnyName(name, mapMethodName(owner, name, descriptor), "onLivingUpdate", "func_70636_d")) return delegate;
                return new MethodVisitor(Opcodes.ASM5, delegate) {
                    @Override public void visitMethodInsn(int opcode, String calledOwner, String calledName,
                                                           String calledDescriptor, boolean isInterface) {
                        String mapped = mapMethodName(calledOwner, calledName, calledDescriptor);
                        if (opcode != Opcodes.INVOKESTATIC && calledOwner.endsWith("EntityPlayerSP")
                                && isAnyName(calledName, mapped, "closeScreen", "func_71053_j")
                                && "()V".equals(calledDescriptor)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "closePortalScreen", "(Ljava/lang/Object;)V", false);
                        } else if (opcode != Opcodes.INVOKESTATIC && calledOwner.endsWith("Minecraft")
                                && isAnyName(calledName, mapped, "displayGuiScreen", "func_147108_a")
                                && "(Lnet/minecraft/client/gui/GuiScreen;)V".equals(calledDescriptor)) {
                            super.visitMethodInsn(Opcodes.INVOKESTATIC, STATE, "displayPortalScreen",
                                    "(Ljava/lang/Object;Ljava/lang/Object;)V", false);
                        } else {
                            super.visitMethodInsn(opcode, calledOwner, calledName, calledDescriptor, isInterface);
                        }
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }

    private static byte[] transformOutline(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, 0);
        int[] matches = {0};
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                MethodVisitor out = super.visitMethod(access, name, desc, signature, exceptions);
                if (!("drawSelectionBox".equals(name) || "func_72731_b".equals(name))
                        || !"(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/RayTraceResult;IF)V".equals(desc)) return out;
                return new MethodVisitor(Opcodes.ASM5, out) {
                    @Override public void visitMethodInsn(int opcode, String owner, String method, String descriptor, boolean itf) {
                        if (opcode == Opcodes.INVOKESTATIC && owner.equals(reader.getClassName())
                                && ("drawSelectionBoundingBox".equals(method) || "func_189697_a".equals(method))
                                && "(Lnet/minecraft/util/math/AxisAlignedBB;FFFF)V".equals(descriptor)) {
                            matches[0]++;
                            super.visitMethodInsn(opcode, STATE, "drawBlockOutline", descriptor, false);
                        } else super.visitMethodInsn(opcode, owner, method, descriptor, itf);
                    }
                };
            }
        }, 0);
        // 其他渲染模组替换了调用时保留其实现。
        return matches[0] == 1 ? writer.toByteArray() : bytes;
    }

    private byte[] transformTabTps(String transformedName, byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        String classOwner = reader.getClassName();
        boolean packetHandler = transformedName.endsWith("NetHandlerPlayClient");
        final int[] hooks = {0};
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, descriptor, signature, exceptions);
                String mapped = mapMethodName(classOwner, name, descriptor);
                if (packetHandler && isAnyName(name, mapped, "handleTimeUpdate", "func_147285_a")
                        && "(Lnet/minecraft/network/play/server/SPacketTimeUpdate;)V".equals(FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(descriptor))) {
                    return new MethodVisitor(Opcodes.ASM5, delegate) {
                        @Override public void visitInsn(int opcode) {
                            if (opcode == Opcodes.RETURN) {
                                super.visitVarInsn(Opcodes.ALOAD, 1);
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, TAB_TPS, "onTimePacket", "(Ljava/lang/Object;)V", false);
                                hooks[0]++;
                            }
                            super.visitInsn(opcode);
                        }
                    };
                }
                if (!packetHandler && isAnyName(name, mapped, "renderPlayerlist", "func_175249_a")) {
                    return new MethodVisitor(Opcodes.ASM5, delegate) {
                        @Override public void visitFieldInsn(int opcode, String owner, String field, String fieldDescriptor) {
                            super.visitFieldInsn(opcode, owner, field, fieldDescriptor);
                            if (opcode == Opcodes.GETFIELD
                                    && "Lnet/minecraft/util/text/ITextComponent;".equals(FMLDeobfuscatingRemapper.INSTANCE.mapDesc(fieldDescriptor))
                                    && isAnyName(field, mapFieldName(owner, field, fieldDescriptor), "footer", "field_175255_h")) {
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, TAB_TPS, "appendFooter", "(Ljava/lang/Object;)Ljava/lang/Object;", false);
                                super.visitTypeInsn(Opcodes.CHECKCAST, Type.getType(fieldDescriptor).getInternalName());
                                hooks[0]++;
                            }
                        }
                    };
                }
                return delegate;
            }
        }, 0);
        if (hooks[0] == 0) {
            throw new IllegalStateException("HToolKits TabTPS could not locate client hooks in " + transformedName);
        }
        return writer.toByteArray();
    }

    private static String mapMethodName(String owner, String methodName, String descriptor) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(owner, methodName, descriptor);
    }

    private static String mapFieldName(String owner, String fieldName, String descriptor) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapFieldName(owner, fieldName, descriptor);
    }

    private static boolean isAnyName(String raw, String mapped, String... names) {
        for (String name : names) {
            if (name.equals(raw) || name.equals(mapped)) {
                return true;
            }
        }
        return false;
    }
}
