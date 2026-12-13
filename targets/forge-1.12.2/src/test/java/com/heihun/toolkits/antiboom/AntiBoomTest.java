package com.heihun.toolkits.antiboom;

import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.assertTrue;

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
    @Test public void griefListenerIsAccessibleToForgeEventWrapper() throws Exception {
        Class<?> listener = Class.forName("com.heihun.toolkits.legacy.antiboom.AntiBoomHook$GriefListener");
        assertTrue("Forge-generated event wrapper must access the listener class", Modifier.isPublic(listener.getModifiers()));
        assertTrue("The event listener remains a static nested class", Modifier.isStatic(listener.getModifiers()));
        assertTrue("The event handler must be public", Modifier.isPublic(
                listener.getDeclaredMethod("onMobGriefing", EntityMobGriefingEvent.class).getModifiers()));
    }
}
