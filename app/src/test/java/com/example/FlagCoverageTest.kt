package com.example

import com.example.ui.components.COUNTRY_FLAG_SPECS
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class FlagCoverageTest {
    @Test
    fun allIsoCountriesHaveFlatFlags() {
        val missing = Locale.getISOCountries().filter { it !in COUNTRY_FLAG_SPECS }
        assertTrue("Missing ISO country flags: $missing", missing.isEmpty())
    }
}
