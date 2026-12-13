package com.esum.learnfarmore.ui.settings

import kotlin.test.Test
import kotlin.test.assertTrue

class AppLinksTest {

    @Test
    fun cloudWaitlistUrlIsValidHttpsUrl() {
        assertTrue(AppLinks.CLOUD_WAITLIST_URL.isNotBlank())
        assertTrue(AppLinks.CLOUD_WAITLIST_URL.startsWith("https://"))
    }

    @Test
    fun sourceRepoUrlIsValidHttpsUrl() {
        assertTrue(AppLinks.SOURCE_REPO_URL.isNotBlank())
        assertTrue(AppLinks.SOURCE_REPO_URL.startsWith("https://"))
    }
}
