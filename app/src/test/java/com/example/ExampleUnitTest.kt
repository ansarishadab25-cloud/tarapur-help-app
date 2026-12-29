package com.example

import com.example.auth.isValidGoogleWebClientId
import com.example.data.TarapurConstants
import com.example.ui.components.approximateTarapurWardCoords
import com.example.ui.components.friendlyEndDateLabel
import com.example.util.SecurityGuard
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun googleWebClientIdValidation_acceptsRealIdAndRejectsPlaceholders() {
    assertTrue(
      isValidGoogleWebClientId("27117844632-7uj97qgbsaajbsp564i5j9uvj8rhi7fr.apps.googleusercontent.com")
    )
    assertFalse(isValidGoogleWebClientId(null))
    assertFalse(isValidGoogleWebClientId(""))
    assertFalse(isValidGoogleWebClientId("123456789012-placeholder.apps.googleusercontent.com"))
    assertFalse(isValidGoogleWebClientId("default_web_client_id"))
  }

  @Test
  fun stripCountryCode91_preserves10DigitNumbersStartingWith91() {
    assertEquals("9123456789", TarapurConstants.stripCountryCode91("9123456789"))
    assertEquals("9876543210", TarapurConstants.stripCountryCode91("919876543210"))
    assertEquals("9876543210", TarapurConstants.stripCountryCode91("+91 98765-43210"))
    assertEquals("9876543210", TarapurConstants.stripCountryCode91("9876543210"))
    assertEquals("", TarapurConstants.stripCountryCode91(null))
  }

  @Test
  fun verificationStatusLabel_returnsClearHindiLabels() {
    assertEquals("सत्यापित ✓", TarapurConstants.verificationStatusLabel(TarapurConstants.VERIFY_VERIFIED))
    assertEquals("जाँच में", TarapurConstants.verificationStatusLabel(TarapurConstants.VERIFY_SUBMITTED))
    assertEquals("शुरू हुआ", TarapurConstants.verificationStatusLabel(TarapurConstants.VERIFY_INITIATED))
    assertEquals("बाकी है", TarapurConstants.verificationStatusLabel(TarapurConstants.VERIFY_NOT_STARTED))
  }

  @Test
  fun madadHelpers_returnFiniteTarapurCoordsAndHindiDates() {
    val (lat, lng) = approximateTarapurWardCoords(TarapurConstants.AREAS[9])
    assertTrue(lat.isFinite() && lat in 24.5..26.0)
    assertTrue(lng.isFinite() && lng in 86.0..87.5)
    assertEquals("कल (Tomorrow)", friendlyEndDateLabel("Tomorrow"))
    assertEquals("आज (Today)", friendlyEndDateLabel("Today"))
    assertEquals("27 Dec 2026", friendlyEndDateLabel("27 Dec 2026"))
  }

  @Test
  fun buildAllowedSha1Set_includesDebugCertOnlyInDebugBuild() {
    val debugCertSha1 = "9B64FA12C665751BA81C8AE925C81AC023D07FE8"
    val releaseCertRaw = "aa:bb:cc:dd:ee:ff:00:11:22:33:44:55:66:77:88:99:aa:bb:cc:dd"
    val releaseCertNormalized = "AABBCCDDEEFF00112233445566778899AABBCCDD"

    val debugAllowed = SecurityGuard.buildAllowedSha1Set(
      releaseCertSha1Config = releaseCertRaw,
      isDebugBuild = true
    )
    assertTrue(debugAllowed.contains(debugCertSha1))
    assertTrue(debugAllowed.contains(releaseCertNormalized))

    val releaseAllowed = SecurityGuard.buildAllowedSha1Set(
      releaseCertSha1Config = releaseCertRaw,
      isDebugBuild = false
    )
    assertFalse(releaseAllowed.contains(debugCertSha1))
    assertTrue(releaseAllowed.contains(releaseCertNormalized))

    val emptyReleaseAllowed = SecurityGuard.buildAllowedSha1Set(
      releaseCertSha1Config = "",
      isDebugBuild = false
    )
    assertTrue(emptyReleaseAllowed.isEmpty())
  }
}
