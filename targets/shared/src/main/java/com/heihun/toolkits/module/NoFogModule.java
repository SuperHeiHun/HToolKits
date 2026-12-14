package com.heihun.toolkits.module;

public final class NoFogModule implements HtkModule {
    public static final String ID = "htk:no_fog";
    // 将线性雾推到可见范围以外，起止距离保持不同，避免着色器除以零。
    public static final float START = 65536F;
    public static final float END = 131072F;

    @Override public ModuleDescriptor descriptor() { return ModuleCatalog.find(ID); }
    @Override public void initialize(ModuleContext context) { /* 由客户端加载视觉配置。 */ }
}
