package com.heihun.toolkits.tabtps;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.server.tabtps.ServerTpsCommands;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = GammaMod.MOD_ID)
public final class NeoTelemetry {
    private static MinecraftServer activeServer;
    private static ServerMetrics metrics;
    private static final ServerTpsSettings SETTINGS = new ServerTpsSettings();

    private NeoTelemetry() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(SamplePayload.TYPE, SamplePayload.CODEC,
                (packet, context) -> TelemetryInbox.deliver(context.connection(), packet.sample));
    }

    private static ServerMetrics metrics(MinecraftServer server) {
        if (activeServer != server) {
            activeServer = server;
            metrics = new ServerMetrics();
            reload();
        }
        return metrics;
    }

    private static void reload() { SETTINGS.load(FMLPaths.CONFIGDIR.get().resolve("htoolkits-tabtps-server.properties")); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void startTick(ServerTickEvent.Pre event) { metrics(event.getServer()).beginTick(System.nanoTime()); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void endTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (!metrics(server).endTick(System.nanoTime()) || !SETTINGS.enabled) return;
        MetricsSample sample = metrics.snapshot(server.getPlayerCount(), server.getMaxPlayers())
                .withoutPrivateMetrics(SETTINGS.shareMemory, SETTINGS.shareCpu);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if ((!SETTINGS.operatorOnly || player.createCommandSourceStack().hasPermission(2)) && player.connection.hasChannel(SamplePayload.TYPE)) {
                PacketDistributor.sendToPlayer(player, new SamplePayload(sample));
            }
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        com.heihun.toolkits.server.WhereCommand.register(event.getDispatcher());
        reload();
        ServerTpsCommands.register(event.getDispatcher(), NeoTelemetry::metrics, () -> SETTINGS, NeoTelemetry::reload, player -> player.connection.latency());
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) { activeServer = null; metrics = null; }

    public record SamplePayload(MetricsSample sample) implements CustomPacketPayload {
        public static final Type<SamplePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(GammaMod.MOD_ID, "tabtps_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SamplePayload> CODEC = new StreamCodec<>() {
            @Override
            public SamplePayload decode(RegistryFriendlyByteBuf buffer) {
                if (buffer.readableBytes() != MetricsWire.LENGTH) throw new IllegalArgumentException("Invalid telemetry packet.");
                byte[] bytes = new byte[MetricsWire.LENGTH];
                buffer.readBytes(bytes);
                return new SamplePayload(MetricsWire.decode(bytes));
            }
            @Override
            public void encode(RegistryFriendlyByteBuf buffer, SamplePayload payload) { buffer.writeBytes(MetricsWire.encode(payload.sample)); }
        };
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
