package com.legacy.os

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacySecurityTest {
    @Test
    fun flagsHttpLinks() {
        val result = assessSubmittedLink("http://example.com")
        assertEquals("POTENTIALLY SUSPICIOUS LINK", result.title)
        assertTrue(result.indicators.any { it.contains("HTTP") })
    }

    @Test
    fun flagsKnownShorteners() {
        val result = assessSubmittedLink("https://bit.ly/example")
        assertTrue(result.indicators.any { it.contains("link-shortening") })
    }

    @Test
    fun flagsUserInfoThatCanDisguiseDestination() {
        val result = assessSubmittedLink("https://trusted.example@attacker.example/login")
        assertTrue(result.indicators.any { it.contains("text before the host") })
    }

    @Test
    fun flagsNumericIpAddressDestinations() {
        val result = assessSubmittedLink("https://192.0.2.10/login")
        assertTrue(result.indicators.any { it.contains("numeric IP address") })
    }

    @Test
    fun doesNotTreatOutOfRangeDottedNumbersAsIpv4() {
        val result = assessSubmittedLink("https://999.2.3.4/login")
        assertTrue(result.indicators.none { it.contains("numeric IP address") })
    }

    @Test
    fun flagsInternationalisedDomainLabels() {
        val result = assessSubmittedLink("https://xn--pple-43d.example")
        assertTrue(result.indicators.any { it.contains("internationalised label") })
    }

    @Test
    fun rejectsMalformedOrMissingHost() {
        val result = assessSubmittedLink("https:///")
        assertEquals("LINK COULD NOT BE CHECKED", result.title)
    }

    @Test
    fun doesNotCallAnUnrecognisedHttpsLinkSafe() {
        val result = assessSubmittedLink("https://example.com")
        assertEquals("NO OBVIOUS URL WARNING SIGNS", result.title)
        assertTrue(result.explanation.contains("does not verify"))
    }
    @Test
    fun refusesUnsupportedUrlSchemes() {
        val result = assessSubmittedLink("ftp://example.com/download")
        assertEquals("LINK COULD NOT BE CHECKED", result.title)
        assertTrue(result.explanation.contains("only examines HTTP and HTTPS"))
    }

    @Test
    fun rejectsMailtoSchemeInsteadOfTreatingAddressAsHttps() {
        val result = assessSubmittedLink("mailto:security@example.com")
        assertEquals("LINK COULD NOT BE CHECKED", result.title)
        assertTrue(result.explanation.contains("only examines HTTP and HTTPS"))
    }

    @Test
    fun rejectsJavascriptScheme() {
        val result = assessSubmittedLink("javascript:alert(1)")
        assertEquals("LINK COULD NOT BE CHECKED", result.title)
    }

    @Test
    fun trimsWhitespaceAroundWebsiteAddress() {
        val result = assessSubmittedLink("  https://example.com  ")
        assertEquals("NO OBVIOUS URL WARNING SIGNS", result.title)
    }

    @Test
    fun acceptsUppercaseHttpsScheme() {
        val result = assessSubmittedLink("HTTPS://example.com")
        assertEquals("NO OBVIOUS URL WARNING SIGNS", result.title)
    }

}
