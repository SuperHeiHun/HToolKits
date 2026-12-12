package com.heihun.toolkits.extension;

/** Command declaration. Target adapters map this to their native permission and command dispatcher. */
public interface ExtensionCommand {
    String id();
    String usage();
    String execute(String[] arguments) throws Exception;
}
