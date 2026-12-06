package com.setusfera.app.extraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

class UrlPolicyTest {
    @Test fun normalizesHttpsUrl() {
        assertEquals("https://example.com/path?q=1", UrlPolicy.normalizeAndValidate(" HTTPS://Example.com/path?q=1 ").getOrThrow())
    }

    @Test fun rejectsNonHttpSchemes() {
        assertTrue(UrlPolicy.normalizeAndValidate("file:///etc/passwd").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("javascript:alert(1)").isFailure)
    }

    @Test fun rejectsCredentialsAndLocalHosts() {
        assertTrue(UrlPolicy.normalizeAndValidate("https://user:pass@example.com").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("http://localhost").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("http://192.168.1.10").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("http://10.0.0.2").isFailure)
    }

    @Test fun recognizesNonPublicResolvedAddresses() {
        assertFalse(UrlPolicy.isPublicAddress(InetAddress.getByName("127.0.0.1")))
        assertFalse(UrlPolicy.isPublicAddress(InetAddress.getByName("10.0.0.1")))
        assertTrue(UrlPolicy.isPublicAddress(InetAddress.getByName("8.8.8.8")))
    }
}
