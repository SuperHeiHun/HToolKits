package com.heihun.toolkits.antiboom;

import org.junit.jupiter.api.Test;

class AntiBoomTest {
    @Test void defaultConfig() { AntiBoomContracts.defaultConfigParsesWithUpstreamItems(); }
    @Test void modes() { AntiBoomContracts.modesFollowUpstreamAliasesAndFallbacks(); }
    @Test void entities() { AntiBoomContracts.entityListsSupportAliasesAndDisabling(); }
    @Test void regions() { AntiBoomContracts.regionsNormalizeBoundsAndSkipInvalidEntries(); }
    @Test void regionPriority() { AntiBoomContracts.regionModeWinsOverSourceMode(); }
    @Test void yaml() { AntiBoomContracts.yamlParserHandlesNestingListsAndComments(); }
    @Test void boatAliases() { AntiBoomContracts.boatAliasesMatchVanillaAndChestVariants(); }
    @Test void yamlWrite() { AntiBoomContracts.yamlWriteRoundTripsConfiguration(); }
    @Test void draft() { AntiBoomContracts.draftAppliesEditsPreservingUnknownsAndRegions(); }
    @Test void storeApply() throws Exception { AntiBoomContracts.storeApplyWritesAndReloadsTheFile(); }
}
