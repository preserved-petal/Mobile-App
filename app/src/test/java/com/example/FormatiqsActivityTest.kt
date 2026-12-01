package com.example

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FormatiqsActivityTest {
    private fun request(url: String) = object : WebResourceRequest {
        override fun getUrl() = Uri.parse(url)
        override fun isForMainFrame() = true
        override fun isRedirect() = false
        override fun hasGesture() = true
        override fun getMethod() = "GET"
        override fun getRequestHeaders(): Map<String, String> = emptyMap()
    }

    @Test fun bundledPagesStayInsideTheAppAndDeviceFilesAreBlocked() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val container = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
        val web = container.getChildAt(0) as WebView
        assertEquals("https://appassets.androidplatform.net/assets/index.html", shadowOf(web).lastLoadedUrl)
        assertFalse(web.settings.allowFileAccess)
        assertFalse(web.settings.allowContentAccess)
        assertTrue(web.settings.javaScriptEnabled)
        assertFalse(web.webViewClient.shouldOverrideUrlLoading(web, request("https://appassets.androidplatform.net/assets/about.html")))
        assertTrue(web.webViewClient.shouldOverrideUrlLoading(web, request("javascript:alert(1)")))
        assertNull(shadowOf(activity).nextStartedActivity)
        controller.pause().stop().destroy()
    }

    @Test fun externalContactLinksOpenAnExplicitEmailIntent() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val container = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
        val web = container.getChildAt(0) as WebView
        assertTrue(web.webViewClient.shouldOverrideUrlLoading(web, request("mailto:coe@formatiqs.in")))
        val intent = shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto:coe@formatiqs.in", intent.dataString)
        controller.pause().stop().destroy()
    }
}
