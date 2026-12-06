package com.setusfera.app.extraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.URI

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
        assertTrue(UrlPolicy.normalizeAndValidate("http://192.0.2.10").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("http://198.18.0.1").isFailure)
    }

    @Test fun recognizesNonPublicResolvedAddresses() {
        listOf(
            "0.0.0.1", "127.0.0.1", "10.0.0.1", "100.64.0.1",
            "169.254.1.1", "172.16.0.1", "192.0.2.1", "192.168.1.1",
            "198.18.0.1", "198.51.100.1", "203.0.113.1", "240.0.0.1"
        ).forEach { address ->
            assertFalse("$address must be blocked", UrlPolicy.isPublicAddress(InetAddress.getByName(address)))
        }
        assertTrue(UrlPolicy.isPublicAddress(InetAddress.getByName("8.8.8.8")))
    }

    @Test fun acceptsGlobalIpv6AndRejectsSpecialIpv6Ranges() {
        assertTrue(UrlPolicy.isPublicAddress(InetAddress.getByName("2001:4860:4860::8888")))
        listOf("::1", "fc00::1", "fe80::1", "ff02::1", "2001:db8::1", "2002::1")
            .forEach { address ->
                assertFalse("$address must be blocked", UrlPolicy.isPublicAddress(InetAddress.getByName(address)))
            }
    }

    @Test fun stripsBracketsFromIpv6DnsLookupHost() {
        val uri = URI("https://[2001:4860:4860::8888]/")
        assertEquals("2001:4860:4860::8888", UrlPolicy.dnsLookupHost(uri))
    }

    @Test fun acceptsPublicIpv6UrlButRejectsLocalIpv6Literals() {
        assertTrue(UrlPolicy.normalizeAndValidate("https://[2001:4860:4860::8888]/").isSuccess)
        assertTrue(UrlPolicy.normalizeAndValidate("http://[::1]/").isFailure)
        assertTrue(UrlPolicy.normalizeAndValidate("http://[fd00::1]/").isFailure)
    }
}
