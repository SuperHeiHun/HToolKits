package com.heihun.toolkits.antiboom;

import org.junit.Test;

public class AntiBoomTest {
    @Test public void defaultConfig() { AntiBoomContracts.defaultConfigParsesWithUpstreamItems(); }
    @Test public void modes() { AntiBoomContracts.modesFollowUpstreamAliasesAndFallbacks(); }
    @Test public void entities() { AntiBoomContracts.entityListsSupportAliasesAndDisabling(); }
    @Test public void regions() { AntiBoomContracts.regionsNormalizeBoundsAndSkipInvalidEntries(); }
    @Test public void regionPriority() { AntiBoomContracts.regionModeWinsOverSourceMode(); }
    @Test public void yaml() { AntiBoomContracts.yamlParserHandlesNestingListsAndComments(); }
    @Test public void boatAliases() { AntiBoomContracts.boatAliasesMatchVanillaAndChestVariants(); }
    @Test public void yamlWrite() { AntiBoomContracts.yamlWriteRoundTripsConfiguration(); }
    @Test public void draft() { AntiBoomContracts.draftAppliesEditsPreservingUnknownsAndRegions(); }
    @Test public void storeApply() throws Exception { AntiBoomContracts.storeApplyWritesAndReloadsTheFile(); }
}
