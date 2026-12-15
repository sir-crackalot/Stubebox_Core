package de.stubebox.tv.core.metadata

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TmdbTitleRulesTest {
    @Test
    fun stripsTrailingProviderIdWithoutTreatingItAsAYear() {
        val result = TmdbTitleRules().normalize("Geklaute Weihnachten (2025) | | 2026")
        assertEquals("Geklaute Weihnachten", result.query)
        assertEquals(2025, result.year)
        assertEquals("Geklaute Weihnachten", TmdbTitleRules().normalize("Geklaute Weihnachten||61").query)
    }

    @Test
    fun removesOnlyLiteralRulesAtTitleEdges() {
        val rules = TmdbTitleRules("VOD -; DE |", "DE NEU; [NEW]")
        assertEquals("Geklaute Weihnachten", rules.normalize("VOD - DE | Geklaute Weihnachten de neu [NEW] ||61").query)
        assertEquals("Spiel DE NEU erklärt", rules.normalize("Spiel DE NEU erklärt").query)
        assertEquals("Mode Neu", rules.clean("Mode Neu"))
        assertEquals("DE NEU", rules.clean("DE NEU"))
        assertEquals("Formula 51", rules.normalize("Formula 51").query)
    }

    @Test
    fun changingRulesChangesTheCacheNamespace() {
        assertEquals("", TmdbTitleRules().matchScope)
        assertNotEquals(TmdbTitleRules(suffixes = "DE NEU").matchScope, TmdbTitleRules(prefixes = "DE NEU").matchScope)
        assertEquals(TmdbTitleRules(suffixes = "AA; BB").matchScope, TmdbTitleRules(suffixes = "BB; AA").matchScope)
    }
}
