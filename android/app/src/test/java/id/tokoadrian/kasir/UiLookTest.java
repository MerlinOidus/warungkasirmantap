package id.tokoadrian.kasir;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UiLookTest {
    @Test
    public void unknownSkinFallsBackToHijau() {
        assertEquals("hijau", UiLook.skin(null));
        assertEquals("hijau", UiLook.skin("neon"));
        assertEquals("laut", UiLook.skin("Laut"));
    }

    @Test
    public void columnsOnlyAllowTwoFourEight() {
        assertEquals(2, UiLook.columns(2));
        assertEquals(4, UiLook.columns(4));
        assertEquals(8, UiLook.columns(8));
        assertEquals(4, UiLook.columns(3));
        assertEquals(4, UiLook.columns(0));
    }

    @Test
    public void darkSkinsUseLightToolbarText() {
        assertTrue(UiLook.dark("malam"));
        assertTrue(UiLook.dark("arang"));
        assertFalse(UiLook.dark("hijau"));
        assertEquals("#FFFFFF", UiLook.chromeForeground("senja"));
        assertEquals("#EEF3F7", UiLook.chromeForeground("malam"));
    }
}
