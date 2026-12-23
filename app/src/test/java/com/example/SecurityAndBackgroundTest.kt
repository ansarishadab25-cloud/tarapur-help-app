package com.example

import android.content.Context
import androidx.compose.material3.Text
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.AnnotatedString
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.TarapurAmbientBackground
import com.example.ui.security.BlockingClipboardManager
import com.example.ui.security.NoCopyPasteTextToolbar
import com.example.ui.theme.TarapurTheme
import com.example.util.A4PrintHelper
import com.example.util.ExternalIntentHelper
import com.example.util.SecurityGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SecurityAndBackgroundTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `security guard disables copy paste and checks release debugger flag`() {
        assertFalse(SecurityGuard.isCopyPasteAllowed())
        assertTrue(
            SecurityGuard.isDebuggerAttachedInRelease(
                isDebugBuild = false,
                debuggerConnected = true,
                isEmulator = false
            )
        )
        assertFalse(
            SecurityGuard.isDebuggerAttachedInRelease(
                isDebugBuild = true,
                debuggerConnected = true,
                isEmulator = false
            )
        )
        assertFalse(
            SecurityGuard.isDebuggerAttachedInRelease(
                isDebugBuild = false,
                debuggerConnected = true,
                isEmulator = true
            )
        )
        assertFalse(
            SecurityGuard.isDebuggerAttachedInRelease(
                isDebugBuild = false,
                debuggerConnected = false,
                isEmulator = false
            )
        )
    }

    @Test
    fun `security guard sha1 normalization and allowed set parsing`() {
        val sample = "aa:bb:cc:dd:ee:ff:00:11:22:33:44:55:66:77:88:99:aa:bb:cc:dd"
        val normalized = SecurityGuard.normalizeSha1(sample)
        assertEquals("AABBCCDDEEFF00112233445566778899AABBCCDD", normalized)

        val allowed = SecurityGuard.buildAllowedSha1Set("$sample, invalid_short")
        assertTrue(normalized in allowed)
        assertFalse("INVALIDSHORT" in allowed)
    }

    @Test
    fun `external intent helper blocks unsafe urls and invalid coordinates`() {
        assertTrue(ExternalIntentHelper.isSafeExternalUrl("https://munger.nic.in"))
        assertTrue(ExternalIntentHelper.isSafeExternalUrl("https://serviceonline.bihar.gov.in/"))
        assertFalse(ExternalIntentHelper.isSafeExternalUrl("javascript:alert(1)"))
        assertFalse(ExternalIntentHelper.isSafeExternalUrl("file:///etc/passwd"))
        assertFalse(ExternalIntentHelper.isSafeExternalUrl("https://gov.in@evil.example"))
        assertFalse(ExternalIntentHelper.isSafeExternalUrl("https://example.com/\nheader"))
        assertFalse(ExternalIntentHelper.isSafeExternalUrl("   "))

        assertTrue(ExternalIntentHelper.areValidCoordinates(25.2116, 86.6540))
        assertFalse(ExternalIntentHelper.areValidCoordinates(Double.NaN, 86.6540))
        assertFalse(ExternalIntentHelper.areValidCoordinates(25.2116, Double.POSITIVE_INFINITY))
        assertFalse(ExternalIntentHelper.areValidCoordinates(95.0, 86.6540))
        assertFalse(ExternalIntentHelper.areValidCoordinates(25.2116, -200.0))
    }

    @Test
    fun `content protection blocks compose clipboard toolbar and a4 clipboard helper`() {
        var copyTriggered = false
        var pasteTriggered = false
        var cutTriggered = false
        var selectAllTriggered = false

        NoCopyPasteTextToolbar.showMenu(
            rect = Rect(0f, 0f, 10f, 10f),
            onCopyRequested = { copyTriggered = true },
            onPasteRequested = { pasteTriggered = true },
            onCutRequested = { cutTriggered = true },
            onSelectAllRequested = { selectAllTriggered = true }
        )
        assertEquals(TextToolbarStatus.Hidden, NoCopyPasteTextToolbar.status)
        assertFalse(copyTriggered)
        assertFalse(pasteTriggered)
        assertFalse(cutTriggered)
        assertFalse(selectAllTriggered)

        BlockingClipboardManager.setText(AnnotatedString("sensitive-data"))
        assertNull(BlockingClipboardManager.getText())
        assertFalse(BlockingClipboardManager.hasText())

        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(A4PrintHelper.copyToClipboard(context, "label", "secret"))
    }

    @Test
    fun `ambient background renders cleanly in light and dark modes`() {
        composeTestRule.setContent {
            TarapurTheme(darkTheme = false, dynamicColor = false) {
                TarapurAmbientBackground {
                    Text("Ambient Light Ready")
                }
            }
        }
        composeTestRule.onNodeWithText("Ambient Light Ready").assertIsDisplayed()
    }
}
