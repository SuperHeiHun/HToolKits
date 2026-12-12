package com.heihun.toolkits.extension;

/** Event subscription declaration. The event type belongs to the normal target Loader API boundary. */
public interface ExtensionEvent {
    String id();
    Class<?> eventType();
    void handle(Object event) throws Exception;
}
