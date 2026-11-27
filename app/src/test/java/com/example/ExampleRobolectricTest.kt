package com.example

import android.content.Context
import android.speech.RecognizerIntent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.ForumConstants
import com.example.data.ForumPost
import com.example.data.ForumReply
import com.example.data.HelpTask
import com.example.data.TarapurConstants
import com.example.data.UserProfile
import com.example.ui.ActiveForumConversation
import com.example.ui.AiAssistantUiState
import com.example.ui.AiShikayatUiState
import com.example.ui.OfflineGuideUiState
import com.example.ui.SpeechRecognitionUiState
import com.example.ui.UiState
import com.example.ui.VoiceLanguageOption
import com.example.ui.components.UserProfileFirestoreComponent
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SarkariSevaScreen
import com.example.ui.theme.TarapurTheme
import com.example.util.HindiVoiceRecognizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Tarapur Help & Seva", appName)
  }

  @Test
  fun `voice recognition and tts default strictly to hi-IN and reject ur-IN`() {
    val defaultUi = SpeechRecognitionUiState()
    assertEquals("hi-IN", defaultUi.recognitionLanguageTag)
    assertEquals("hi-IN", defaultUi.ttsLanguageTag)
    assertEquals(VoiceLanguageOption.HINDI_IN, VoiceLanguageOption.fromTag("ur-IN"))
    assertFalse(VoiceLanguageOption.entries.any { it.tag.equals("ur-IN", ignoreCase = true) })

    val intent = HindiVoiceRecognizer.buildRecognitionIntent(
      callingPackage = "com.example",
      languageTag = "ur-IN"
    )
    assertEquals("hi-IN", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
    assertEquals("hi-IN", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE))
    assertTrue(intent.getBooleanExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false))
  }

  @Test
  fun `home screen hides Tarapur Map Scan QR and service category filter row`() {
    composeTestRule.setContent {
      TarapurTheme(darkTheme = false, dynamicColor = false) {
        HomeScreen(
          opportunitiesState = UiState.Success(TarapurConstants.DEMO_TARAPUR_TASKS),
          userProfile = null,
          currentUserId = null,
          isGuest = true,
          isDarkMode = false,
          onToggleDarkMode = {},
          onAdminShieldClick = {},
          searchQuery = "",
          selectedAreaFilter = "All Tarapur Areas",
          selectedCategoryFilter = "All",
          onSearchQueryChange = {},
          onAreaFilterChange = {},
          onCategoryFilterChange = {},
          onOpenCreateTask = {},
          onApplyClick = {},
          onOpenProfile = {},
          isOnline = true,
          onOpenOfflineGuide = {},
          showSupportFooter = false,
          onOpenSupportModal = {},
          bottomContentPadding = 0.dp
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_sos_button").assertIsDisplayed()
    composeTestRule.onAllNodesWithTag("home_tarapur_map_button").assertCountEquals(0)
    composeTestRule.onAllNodesWithTag("home_qr_scan_button").assertCountEquals(0)
    composeTestRule.onAllNodesWithTag("home_service_category_row").assertCountEquals(0)
    listOf("all", "health", "documents", "local_help", "government").forEach { chipId ->
      composeTestRule.onAllNodesWithTag("home_service_chip_$chipId").assertCountEquals(0)
    }
  }

  @Test
  fun `sarkari seva hides map and qr buttons and displays AI Tarapur Sahayak only on main tab 0`() {
    composeTestRule.setContent {
      TarapurTheme(darkTheme = false, dynamicColor = false) {
        var subTab by remember { mutableIntStateOf(0) }
        SarkariSevaScreen(
          selectedSubTab = subTab,
          onSelectSubTab = { subTab = it },
          isGuest = false,
          userProfile = null,
          authDisplayName = "Citizen",
          isSubmitting = false,
          aiShikayatState = AiShikayatUiState.Idle,
          onGenerateAiShikayat = { _, _, _, _, _ -> },
          onResetAiShikayat = {},
          aiAssistantState = AiAssistantUiState.Idle,
          onAskTarapurAssistant = {},
          onResetTarapurAssistant = {},
          onOpenUrgentBloodTask = {},
          offlineGuideState = OfflineGuideUiState(isOnline = true),
          onOfflineSearchChange = {},
          onOfflineSelectSection = {},
          onRefreshOfflineCopy = {},
          onTogglePinContact = { _, _ -> },
          onToggleBookmarkGlossary = { _, _ -> },
          onOpenMeriShikayatein = {},
          onShowMessage = {},
          onRequireLoginToSave = {},
          onSaveComplaint = { _, _, _, _, _, _, _, _, _, _ -> },
          bottomContentPadding = 0.dp
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithTag("sarkari_map_button").assertCountEquals(0)
    composeTestRule.onAllNodesWithTag("sarkari_qr_scan_button").assertCountEquals(0)
    composeTestRule.onNodeWithTag("ai_tarapur_sahayak_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("sarkari_subtab_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithTag("ai_tarapur_sahayak_card").assertCountEquals(0)
  }

  @Test
  fun `user profile component displays saved info posted requests and active chats`() {
    val profile = UserProfile(
      id = "uid_1",
      userId = "uid_1",
      displayName = "Ravi Kumar",
      email = "ravi@tarapur.in",
      preferredArea = TarapurConstants.AREAS[5],
      whatsappNumber = "919876543210",
      kycStatus = "VERIFIED",
      availableVolunteer = true
    )
    val forumPost = ForumPost(
      id = "fp_1",
      userId = "uid_1",
      authorName = "Ravi Kumar",
      authorKycStatus = "VERIFIED",
      title = "Need medicine from Purani Bazaar",
      description = "Urgent BP tablets needed near Ward 06.",
      category = ForumConstants.CATEGORY_MEDICAL,
      area = TarapurConstants.AREAS[5],
      status = ForumConstants.STATUS_PENDING
    )
    val helpTask = HelpTask(
      id = "task_1",
      userId = "uid_1",
      posterName = "Ravi Kumar",
      title = "Fix inverter wiring",
      description = "Need local electrician.",
      category = TarapurConstants.CATEGORY_REPAIR_TECH,
      budgetInr = 500L,
      endDate = "Tomorrow",
      area = TarapurConstants.AREAS[5],
      status = TarapurConstants.TASK_STATUS_APPROVED
    )
    val reply = ForumReply(
      id = "fr_1",
      postId = "fp_1",
      postTitle = "Need medicine from Purani Bazaar",
      postAuthorId = "uid_1",
      volunteerId = "uid_2",
      volunteerName = "Suman Devi",
      volunteerKycStatus = "VERIFIED",
      message = "Main 15 min me pahunch sakti hoon.",
      status = ForumConstants.REPLY_ACCEPTED
    )
    val conversation = ActiveForumConversation(
      reply = reply,
      isRequester = true,
      partnerName = "Suman Devi",
      partnerVerified = true,
      category = ForumConstants.CATEGORY_MEDICAL,
      postStatus = ForumConstants.STATUS_IN_PROGRESS,
      postArea = TarapurConstants.AREAS[5]
    )

    var openedChatReplyId: String? = null
    var savedDisplayName: String? = null

    composeTestRule.setContent {
      TarapurTheme(darkTheme = false, dynamicColor = false) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          UserProfileFirestoreComponent(
            profileState = UiState.Success(profile),
            authDisplayName = "Ravi Kumar",
            authEmail = "ravi@tarapur.in",
            myPostedForumPostsState = UiState.Success(listOf(forumPost)),
            myPostedTasksState = UiState.Success(listOf(helpTask)),
            repliesByPostId = mapOf("fp_1" to listOf(reply)),
            activeChatConversationsState = UiState.Success(listOf(conversation)),
            isSubmitting = false,
            onSavePersonalInfo = { name, _, _, _, onSuccess ->
              savedDisplayName = name
              onSuccess()
            },
            onOpenKycModal = {},
            onUpdateForumPostStatus = { _, _ -> },
            onDeleteForumPost = {},
            onMarkTaskCompleted = {},
            onDeleteTask = {},
            onOpenPrivateChat = { openedChatReplyId = it.id },
            onOpenForumTab = {},
            onOpenCreateTask = {}
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    // Saved Personal Info card assertions
    composeTestRule.onNodeWithTag("profile_saved_info_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Ravi Kumar").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("+91 9876543210").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Available Volunteer ✓").performScrollTo().assertIsDisplayed()

    // Posted Help Requests assertions
    composeTestRule.onNodeWithTag("profile_posted_requests_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_forum_post_fp_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_task_task_1").performScrollTo().assertIsDisplayed()

    // Active Chat Conversations assertions + Open Chat callback
    composeTestRule.onNodeWithTag("profile_active_chats_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_chat_item_fr_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Suman Devi").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_open_chat_fr_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("fr_1", openedChatReplyId)

    // Edit & Save Personal Info callback
    composeTestRule.onNodeWithTag("profile_edit_personal_info_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_edit_display_name_input").performScrollTo().performTextReplacement("Ravi Prasad")
    composeTestRule.onNodeWithTag("profile_save_personal_info_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(savedDisplayName == "Ravi Prasad")
  }
}
