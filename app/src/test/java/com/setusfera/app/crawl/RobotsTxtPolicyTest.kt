package com.setusfera.app.crawl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RobotsTxtPolicyTest {
    @Test fun appliesWildcardAndMostSpecificAllowRule() {
        val policy = RobotsTxtPolicy.parse("""
            User-agent: *
            Disallow: /private
            Allow: /private/public$
        """.trimIndent())
        assertFalse(policy.allows("/private/account"))
        assertTrue(policy.allows("/private/public"))
        assertTrue(policy.allows("/products"))
    }

    @Test fun selectsSpecificAgentGroupOverWildcard() {
        val policy = RobotsTxtPolicy.parse("""
            User-agent: *
            Disallow: /
            User-agent: SetuSfera
            Allow: /catalog
        """.trimIndent())
        assertTrue(policy.allows("/catalog"))
        assertTrue(policy.allows("/anything"))
        assertFalse(policy.allows("/catalog", "OtherBot"))
    }

    @Test fun denyAllIsFailClosed() {
        assertFalse(RobotsTxtPolicy.denyAll().allows("/"))
    }

    @Test fun parsesAndDeduplicatesSitemapDirectives() {
        val policy = RobotsTxtPolicy.parse("""
            User-agent: *
            Disallow: /private
            Sitemap: https://example.org/sitemap.xml
            Sitemap: https://example.org/sitemap.xml
            Sitemap: https://example.org/news.xml
        """.trimIndent())
        assertEquals(
            listOf("https://example.org/sitemap.xml", "https://example.org/news.xml"),
            policy.sitemapUrls
        )
    }
}
