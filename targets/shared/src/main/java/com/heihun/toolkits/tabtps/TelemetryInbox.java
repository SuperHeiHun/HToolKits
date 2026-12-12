package com.heihun.toolkits.tabtps;

import java.util.function.BiConsumer;

/** A client installs the receiver; dedicated-server networking never loads Minecraft client classes. */
public final class TelemetryInbox {
    private static volatile BiConsumer<Object, MetricsSample> receiver = (connection, sample) -> {};

    private TelemetryInbox() {}
    public static void install(BiConsumer<Object, MetricsSample> callback) { receiver = callback; }
    public static void deliver(Object connection, MetricsSample sample) { receiver.accept(connection, sample); }
}
