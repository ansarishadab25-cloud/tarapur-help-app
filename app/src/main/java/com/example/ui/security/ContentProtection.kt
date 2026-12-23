package com.example.ui.security

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.AnnotatedString
import com.example.util.SecurityGuard

/**
 * No-op Compose TextToolbar that suppresses floating Copy / Cut / Paste / Select All
 * menus on all text fields and text surfaces inside the app.
 */
object NoCopyPasteTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {
        // Intentionally suppressed under SecurityGuard no-copy-paste policy.
    }

    override fun hide() {
        // Nothing to hide.
    }
}

/**
 * Blocking Compose ClipboardManager that prevents reading from or writing to the
 * system clipboard via Compose inputs or LocalClipboardManager calls.
 */
object BlockingClipboardManager : ClipboardManager {
    override fun setText(annotatedString: AnnotatedString) {
        // Blocked by SecurityGuard no-copy-paste policy.
    }

    override fun getText(): AnnotatedString? = null

    override fun hasText(): Boolean = false
}

/**
 * Wraps the UI tree to enforce no-copy-paste protection globally across Compose.
 */
@Composable
fun ContentProtectionProvider(
    content: @Composable () -> Unit
) {
    if (SecurityGuard.isCopyPasteAllowed()) {
        content()
    } else {
        CompositionLocalProvider(
            LocalTextToolbar provides NoCopyPasteTextToolbar,
            LocalClipboardManager provides BlockingClipboardManager,
            content = content
        )
    }
}

/**
 * Blocks hardware keyboard copy/cut/paste/select-all shortcuts (Ctrl/Cmd + C/V/X/A).
 */
fun Modifier.blockClipboardKeyEvents(): Modifier = onPreviewKeyEvent { event ->
    if (SecurityGuard.isCopyPasteAllowed()) {
        false
    } else {
        val hasShortcutModifier = event.isCtrlPressed || event.isMetaPressed
        val isClipboardKey = event.key == Key.C ||
            event.key == Key.V ||
            event.key == Key.X ||
            event.key == Key.A
        event.type == KeyEventType.KeyDown && hasShortcutModifier && isClipboardKey
    }
}

/**
 * Centralized guard for any legacy in-app copy button.
 */
fun tryCopyOrNotifyBlocked(
    context: Context,
    onShowMessage: ((String) -> Unit)? = null
): Boolean {
    if (!SecurityGuard.isCopyPasteAllowed()) {
        val message = SecurityGuard.COPY_BLOCKED_MESSAGE_HINDI
        if (onShowMessage != null) {
            onShowMessage(message)
        } else {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
        return false
    }
    return true
}
