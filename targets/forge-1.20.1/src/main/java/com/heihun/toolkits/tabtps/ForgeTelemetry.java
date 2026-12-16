package com.heihun.toolkits.tabtps;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.server.tabtps.ServerTpsCommands;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = GammaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeTelemetry {
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(GammaMod.MOD_ID, "tabtps_v1"))
            .networkProtocolVersion(() -> "1")
            .clientAcceptedVersions(NetworkRegistry.acceptMissingOr("1"))
            .serverAcceptedVersions(NetworkRegistry.acceptMissingOr("1"))
            .simpleChannel();
    private static MinecraftServer activeServer;
    private static ServerMetrics metrics;
    private static final ServerTpsSettings SETTINGS = new ServerTpsSettings();

    private ForgeTelemetry() {}

    public static void register() {
        CHANNEL.messageBuilder(SamplePacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buffer) -> buffer.writeBytes(MetricsWire.encode(packet.sample)))
                .decoder(buffer -> new SamplePacket(read(buffer)))
                .consumerMainThread((packet, context) -> TelemetryInbox.deliver(context.get().getNetworkManager(), packet.sample))
                .add();
    }

    private static MetricsSample read(FriendlyByteBuf buffer) {
        if (buffer.readableBytes() != MetricsWire.LENGTH) throw new IllegalArgumentException("Invalid telemetry packet.");
        byte[] bytes = new byte[MetricsWire.LENGTH];
        buffer.readBytes(bytes);
        return MetricsWire.decode(bytes);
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
    public static void startTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) metrics(event.getServer()).beginTick(System.nanoTime());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void endTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        if (!metrics(server).endTick(System.nanoTime()) || !SETTINGS.enabled) return;
        MetricsSample sample = metrics.snapshot(server.getPlayerCount(), server.getMaxPlayers())
                .withoutPrivateMetrics(SETTINGS.shareMemory, SETTINGS.shareCpu);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if ((!SETTINGS.operatorOnly || player.createCommandSourceStack().hasPermission(2))
                    && CHANNEL.isRemotePresent(player.connection.connection)) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SamplePacket(sample));
            }
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        com.heihun.toolkits.server.WhereCommand.register(event.getDispatcher());
        reload();
        ServerTpsCommands.register(event.getDispatcher(), ForgeTelemetry::metrics, () -> SETTINGS, ForgeTelemetry::reload, player -> player.latency);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        activeServer = null;
        metrics = null;
    }

    private static final class SamplePacket {
        private final MetricsSample sample;
        private SamplePacket(MetricsSample sample) { this.sample = sample; }
    }
}
