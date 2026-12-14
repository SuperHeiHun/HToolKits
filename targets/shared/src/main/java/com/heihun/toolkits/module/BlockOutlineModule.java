package com.heihun.toolkits.module;

public final class BlockOutlineModule implements HtkModule {
    public static final String ID = "htk:block_outline";

    @Override public ModuleDescriptor descriptor() { return ModuleCatalog.find(ID); }
    @Override public void initialize(ModuleContext context) { /* 视觉配置由客户端统一加载。 */ }
}
