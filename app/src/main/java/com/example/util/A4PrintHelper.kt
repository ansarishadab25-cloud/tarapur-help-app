package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

object A4PrintHelper {
    // Keep a strong reference until PrintManager finishes creating the adapter.
    private var activePrintWebView: WebView? = null

    fun printA4Document(
        context: Context,
        documentTitle: String,
        hindiHeaderTitle: String,
        bodyText: String,
        onError: (String) -> Unit = { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            onError("Is device par Print / Save PDF service uplabdh nahi hai.")
            return
        }

        try {
            val webView = WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                isLongClickable = false
                isHapticFeedbackEnabled = false
                setOnLongClickListener { true }
            }
            activePrintWebView = webView

            val safeJobName = documentTitle
                .replace(Regex("[^a-zA-Z0-9 _-]"), "")
                .trim()
                .ifBlank { "Tarapur_Form_A4" }

            webView.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = true

                override fun onPageFinished(view: WebView?, url: String?) {
                    val targetView = view ?: return
                    try {
                        val adapter = targetView.createPrintDocumentAdapter(safeJobName)
                        val attributes = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                        printManager.print(safeJobName, adapter, attributes)
                    } catch (e: Exception) {
                        onError("Print / PDF dialog khul nahi paya: ${e.localizedMessage ?: "Unknown error"}")
                    } finally {
                        activePrintWebView = null
                    }
                }
            }

            val html = buildA4HtmlDocument(
                title = hindiHeaderTitle.ifBlank { documentTitle },
                bodyText = bodyText
            )
            webView.loadDataWithBaseURL(null, html, "text/html; charset=UTF-8", "UTF-8", null)
        } catch (e: Exception) {
            activePrintWebView = null
            onError("Print preview tayar nahi ho paya: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    fun copyToClipboard(
        context: Context,
        label: String,
        text: String
    ): Boolean {
        if (!SecurityGuard.isCopyPasteAllowed()) {
            return false
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        return true
    }

    fun shareOnWhatsApp(
        context: Context,
        text: String
    ) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return

        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, cleanText)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(whatsappIntent)
        } catch (_: ActivityNotFoundException) {
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, cleanText)
            }
            val chooser = Intent.createChooser(fallbackIntent, "Share Application / Form").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(chooser)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "Share karne ke liye koi app uplabdh nahi hai.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun buildA4HtmlDocument(title: String, bodyText: String): String {
        val escapedTitle = TextUtils.htmlEncode(title)
        val escapedBody = TextUtils.htmlEncode(bodyText)
            .replace("\r\n", "\n")
            .replace("\n", "<br/>")

        return """
            <!DOCTYPE html>
            <html lang="hi">
            <head>
              <meta charset="UTF-8" />
              <style>
                @page {
                  size: A4 portrait;
                  margin: 18mm 18mm 18mm 18mm;
                }
                body {
                  font-family: "Noto Sans Devanagari", "Roboto", "DejaVu Sans", sans-serif;
                  color: #111111;
                  background: #ffffff;
                  font-size: 12.5pt;
                  line-height: 1.72;
                  margin: 0;
                  padding: 0;
                  -webkit-user-select: none;
                  user-select: none;
                  -webkit-touch-callout: none;
                }
                .header-strip {
                  border-bottom: 2px solid #0B2518;
                  padding-bottom: 8px;
                  margin-bottom: 18px;
                  display: flex;
                  justify-content: space-between;
                  align-items: baseline;
                }
                .doc-title {
                  font-size: 14pt;
                  font-weight: 700;
                  color: #0B2518;
                }
                .doc-location {
                  font-size: 9.5pt;
                  color: #444444;
                }
                .doc-body {
                  white-space: normal;
                  word-wrap: break-word;
                }
                .footer-note {
                  margin-top: 28px;
                  padding-top: 8px;
                  border-top: 1px dashed #999999;
                  font-size: 8.5pt;
                  color: #555555;
                  text-align: right;
                }
              </style>
            </head>
            <body>
              <div class="header-strip">
                <div class="doc-title">$escapedTitle</div>
                <div class="doc-location">तारापुर, मुंगेर, बिहार - 813221</div>
              </div>
              <div class="doc-body">$escapedBody</div>
              <div class="footer-note">Tarapur Help &amp; Seva — Citizen A4 Form &amp; Print Center</div>
            </body>
            </html>
        """.trimIndent()
    }
}
