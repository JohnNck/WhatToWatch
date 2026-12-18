package com.example.whattowatch.updates

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReleaseTest {
    private val url = "https://github.com/JohnNck/WhatToWatch/releases/download/v1.2/WhatToWatch-3.apk"
    private val release = Gson().fromJson(
        """{"tag_name":"v1.2","body":"New trailers","assets":[
            {"name":"WhatToWatch-3.apk","browser_download_url":"$url"}
        ]}""", Release::class.java
    )

    @Test fun offersNewerApkWithNotes() {
        assertEquals(Update("v1.2", "New trailers", url), release.updateFor(2))
    }

    @Test fun neverOffersSameOrOlderCode() {
        assertNull(release.updateFor(3))
        assertNull(release.updateFor(4))
    }

    @Test fun ignoresMissingAssetsAndUnexpectedLinks() {
        assertNull(release.copy(assets = null).updateFor(2))
        assertNull(release.copy(tag = "v1.3").updateFor(2))
        val bad = Asset("WhatToWatch-3.apk", "https://example.org/download.apk")
        assertNull(release.copy(assets = listOf(bad)).updateFor(2))
    }
}
