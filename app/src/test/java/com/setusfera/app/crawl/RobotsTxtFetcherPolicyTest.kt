package com.setusfera.app.crawl

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RobotsTxtFetcherPolicyTest {
    @Test fun unavailableRobotsPolicyFailsClosed() {
        assertFalse(RobotsTxtPolicy.denyAll().allows("/public"))
    }

    @Test fun emptyRobotsFileAllowsPublicPaths() {
        assertTrue(RobotsTxtPolicy.parse("").allows("/public"))
    }

    @Test fun emptyDisallowDoesNotBlockEverything() {
        val policy = RobotsTxtPolicy.parse("User-agent: *\nDisallow:")
        assertTrue(policy.allows("/"))
    }
}
