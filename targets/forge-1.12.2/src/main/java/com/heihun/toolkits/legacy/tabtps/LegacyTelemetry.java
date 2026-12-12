package com.heihun.toolkits.legacy.tabtps;

import com.heihun.toolkits.tabtps.MetricsSample;
import com.heihun.toolkits.tabtps.MetricsWire;
import com.heihun.toolkits.tabtps.ServerMetrics;
import com.heihun.toolkits.tabtps.ServerTpsSettings;
import com.heihun.toolkits.tabtps.TelemetryInbox;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LegacyTelemetry {
    private static final String CHANNEL_NAME = "htk_tabtps_v1";
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
    private static final Set<NetworkManager> PEERS = ConcurrentHashMap.newKeySet();
    public static final ServerTpsSettings SETTINGS = new ServerTpsSettings();
    private static Path config;
    private static MinecraftServer activeServer;
    private static ServerMetrics metrics;

    public static void register(Path configDirectory) {
        config = configDirectory.resolve("htoolkits-tabtps-server.properties");
        CHANNEL.registerMessage((SamplePacket packet, net.minecraftforge.fml.common.network.simpleimpl.MessageContext context) -> {
            TelemetryInbox.deliver(context.netHandler, packet.sample);
            return null;
        }, SamplePacket.class, 0, Side.CLIENT);
        MinecraftForge.EVENT_BUS.register(new LegacyTelemetry());
    }

    public static void reload() { SETTINGS.load(config); }

    public static ServerMetrics metrics(MinecraftServer server) {
        if (activeServer != server) {
            activeServer = server;
            metrics = new ServerMetrics();
            reload();
        }
        return metrics;
    }

    @SubscribeEvent
    public void registration(FMLNetworkEvent.CustomPacketRegistrationEvent<?> event) {
        if (event.getSide() != Side.SERVER || !event.getRegistrations().contains(CHANNEL_NAME)) return;
        if ("REGISTER".equals(event.getOperation())) PEERS.add(event.getManager());
        else PEERS.remove(event.getManager());
    }

    @SubscribeEvent
    public void disconnected(FMLNetworkEvent.ServerDisconnectionFromClientEvent event) { PEERS.remove(event.getManager()); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void startTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null && event.phase == TickEvent.Phase.START) metrics(server).beginTick(System.nanoTime());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void endTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null || !metrics(server).endTick(System.nanoTime()) || !SETTINGS.enabled) return;
        MetricsSample sample = metrics.snapshot(server.getCurrentPlayerCount(), server.getMaxPlayers())
                .withoutPrivateMetrics(SETTINGS.shareMemory, SETTINGS.shareCpu);
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (PEERS.contains(player.connection.netManager) && (!SETTINGS.operatorOnly || player.canUseCommand(2, "htktps"))) {
                CHANNEL.sendTo(new SamplePacket(sample), player);
            }
        }
    }

    public static void stopped() { activeServer = null; metrics = null; PEERS.clear(); }

    public static final class SamplePacket implements IMessage {
        private MetricsSample sample;
        public SamplePacket() {}
        private SamplePacket(MetricsSample sample) { this.sample = sample; }
        @Override public void fromBytes(ByteBuf buffer) {
            if (buffer.readableBytes() != MetricsWire.LENGTH) throw new IllegalArgumentException("Invalid telemetry packet.");
            byte[] bytes = new byte[MetricsWire.LENGTH];
            buffer.readBytes(bytes);
            sample = MetricsWire.decode(bytes);
        }
        @Override public void toBytes(ByteBuf buffer) { buffer.writeBytes(MetricsWire.encode(sample)); }
    }
}
