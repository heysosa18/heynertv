package dev.heyner.tvhome.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BannerOverrideNameTest {
    @Test fun replacesDotsWithUnderscores() =
        assertEquals("banner_override_com_android_mgstv", bannerOverrideName("com.android.mgstv"))

    @Test fun lowercasesAndSanitizes() =
        assertEquals("banner_override_tv_foo_bar", bannerOverrideName("tv.Foo-Bar"))
}
