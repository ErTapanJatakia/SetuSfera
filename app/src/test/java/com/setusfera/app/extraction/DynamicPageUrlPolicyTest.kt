package com.setusfera.app.extraction

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicPageUrlPolicyTest {
    @Test fun allowsSameOriginNavigation() {
        assertTrue(DynamicPageUrlPolicy.isSameOriginNavigation("https://example.org/catalog?page=2", "https://example.org/"))
    }

    @Test fun blocksCrossOriginAndSchemeDowngrade() {
        assertFalse(DynamicPageUrlPolicy.isSameOriginNavigation("https://other.example/catalog", "https://example.org/"))
        assertFalse(DynamicPageUrlPolicy.isSameOriginNavigation("http://example.org/catalog", "https://example.org/"))
    }

    @Test fun treatsDefaultPortsAsSameOrigin() {
        assertTrue(DynamicPageUrlPolicy.isSameOriginNavigation("https://example.org:443/catalog", "https://example.org/"))
        assertFalse(DynamicPageUrlPolicy.isSameOriginNavigation("https://example.org:8443/catalog", "https://example.org/"))
    }

    @Test fun blocksUnsupportedAndPrivateTargets() {
        assertFalse(DynamicPageUrlPolicy.isSameOriginNavigation("javascript:alert(1)", "https://example.org/"))
        assertFalse(DynamicPageUrlPolicy.isSameOriginNavigation("http://127.0.0.1/", "http://127.0.0.1/"))
    }
}
