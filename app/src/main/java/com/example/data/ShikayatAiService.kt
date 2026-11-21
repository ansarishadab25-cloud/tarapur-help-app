package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class VerifiedShikayatOfficer(
    val id: String,
    val departmentName: String,
    val email: String,
    val portalUrl: String,
    val portalLabel: String,
    val hindiDesignation: String,
    val hindiAddress: String,
    val jurisdictionSummary: String
)

data class AiShikayatResult(
    val officer: VerifiedShikayatOfficer,
    val officerReason: String,
    val emailSubject: String,
    val hindiApplication: String
)

class ShikayatAiService {

    companion object {
        private const val TAG = "ShikayatAiService"
        private const val MODEL_NAME = "gemini-3.8-flash"
        private const val AI_TIMEOUT_MS = 60_000L

        val VERIFIED_OFFICERS: List<VerifiedShikayatOfficer> = listOf(
            VerifiedShikayatOfficer(
                id = "nagar_panchayat_tarapur",
                departmentName = "Nagar Panchayat Tarapur",
                email = "contact@np-tarapur.org.in",
                portalUrl = "https://www.tarapurnagarpanchayat.in/grievance",
                portalLabel = "Tarapur NP Portal",
                hindiDesignation = "कार्यपालक पदाधिकारी (Executive Officer)",
                hindiAddress = "नगर पंचायत भवन, मुख्य मार्ग, तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Tarapur town civic issues: water supply, nal-jal, drain/gutter/naala, road cleaning, garbage/kachra, street light, water vending machine/water ATM"
            ),
            VerifiedShikayatOfficer(
                id = "munger_nagar_nigam",
                departmentName = "Munger Nagar Nigam",
                email = "munger.ulb.complaint@gmail.com",
                portalUrl = "https://mmc.bihar.gov.in/",
                portalLabel = "Munger Nigam Portal",
                hindiDesignation = "नगर आयुक्त (Municipal Commissioner)",
                hindiAddress = "मुंगेर नगर निगम, मुंगेर, बिहार",
                jurisdictionSummary = "Munger city / Munger Nagar Nigam municipal civic issues (water, drains, roads, garbage, street lights in Munger city)"
            ),
            VerifiedShikayatOfficer(
                id = "co_ro_tarapur",
                departmentName = "CO / RO Tarapur",
                email = "cotarapur4@gmail.com",
                portalUrl = "https://biharbhumi.bihar.gov.in/",
                portalLabel = "Bihar Bhumi Portal",
                hindiDesignation = "अंचलाधिकारी / राजस्व अधिकारी (CO / RO)",
                hindiAddress = "अंचल कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Land revenue matters in Tarapur: mutation (dakhil-kharij), parimarjan plus, jamabandi correction, lagan rasid, LPC, land measurement (amin/mapi)"
            ),
            VerifiedShikayatOfficer(
                id = "dclr_tarapur",
                departmentName = "DCLR Tarapur",
                email = "dclrtrp@gmail.com",
                portalUrl = "https://biharbhumi.bihar.gov.in/",
                portalLabel = "Bihar Bhumi Portal",
                hindiDesignation = "भूमि सुधार उप समाहर्ता (DCLR)",
                hindiAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Mutation appeal against CO order, rejected dakhil-kharij appeal, BLDR Act land dispute, gair-majarua or serious land dispute"
            ),
            VerifiedShikayatOfficer(
                id = "bdo_bpro_tarapur",
                departmentName = "BDO / BPRO Tarapur",
                email = "bdo.tar-mg-bih@nic.in",
                portalUrl = "https://serviceonline.bihar.gov.in/",
                portalLabel = "Service Online (RTPS)",
                hindiDesignation = "प्रखंड विकास पदाधिकारी / प्रखंड पंचायती राज पदाधिकारी (BDO / BPRO)",
                hindiAddress = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "PM Awas Yojana, old-age/widow/disability pension, Gram Panchayat schemes, rural nal-jal, MNREGA, delayed birth/death certificate, RTPS certificates"
            ),
            VerifiedShikayatOfficer(
                id = "pgro_tarapur",
                departmentName = "PGRO Tarapur",
                email = "pgrotarapur01@gmail.com",
                portalUrl = "https://lokshikayat.bihar.gov.in/",
                portalLabel = "Bihar Lok Shikayat",
                hindiDesignation = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
                hindiAddress = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Unresolved, pending, or delayed public grievance escalation under Bihar Lok Shikayat (BPGR) when local office did not act in time"
            ),
            VerifiedShikayatOfficer(
                id = "sdm_tarapur",
                departmentName = "SDM Tarapur",
                email = "sdotrp@gmail.com",
                portalUrl = "https://lokshikayat.bihar.gov.in/",
                portalLabel = "Bihar Lok Shikayat",
                hindiDesignation = "अनुमंडल पदाधिकारी (SDM / SDO)",
                hindiAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Sub-division level escalation, PDS / Ration dealer (Kotedar) complaints, delayed birth/death certificate (>1 year order), law & order / subdivision administration"
            ),
            VerifiedShikayatOfficer(
                id = "sdpo_tarapur",
                departmentName = "SDPO Tarapur (Police)",
                email = "sdpo.tarapur-mgr@gov.in",
                portalUrl = "https://lokshikayat.bihar.gov.in/",
                portalLabel = "Bihar Lok Shikayat",
                hindiDesignation = "अनुमंडल पुलिस पदाधिकारी (SDPO)",
                hindiAddress = "अनुमंडल पुलिस कार्यालय, तारापुर, मुंगेर, बिहार - 813221",
                jurisdictionSummary = "Police complaints, FIR issues, law & order, theft, harassment, safety issues, traffic or police station inaction in Tarapur subdivision"
            ),
            VerifiedShikayatOfficer(
                id = "dm_munger",
                departmentName = "DM Munger",
                email = "dm-munger.bih@nic.in",
                portalUrl = "https://lokshikayat.bihar.gov.in/",
                portalLabel = "Bihar Lok Shikayat",
                hindiDesignation = "जिला पदाधिकारी (District Magistrate)",
                hindiAddress = "समाहरणालय मुंगेर, बिहार",
                jurisdictionSummary = "District-level escalation, major systemic complaints, disaster/emergency aid, or unresolved sub-division issues requiring District Magistrate intervention"
            )
        )

        fun findOfficerById(id: String): VerifiedShikayatOfficer? {
            return VERIFIED_OFFICERS.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }
        }
    }

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "officerId" to Schema.enumeration(
                values = VERIFIED_OFFICERS.map { it.id },
                description = "Exact ID of the best matching verified Tarapur/Munger officer for this complaint"
            ),
            "officerReason" to Schema.string(
                description = "Short 1-line explanation in simple Hindi/Hinglish (max 90 chars) explaining why this officer was selected"
            ),
            "emailSubject" to Schema.string(
                description = "Crisp, clear formal email subject line in Hindi (or Hindi/English) summarizing the complaint and ward/location"
            ),
            "hindiApplication" to Schema.string(
                description = "Complete, polite, ready-to-send formal Hindi government application in Devanagari script with सेवा में, officer title & address, दिनांक, विषय, महाशय, clear respectful body describing the citizen's issue, request for prompt action, and closing with भवदीय / भवदीया, Name, Ward/Village, Mobile, and स्थान: तारापुर, मुंगेर, बिहार (813221)"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.25f
                responseMimeType = "application/json"
                responseSchema = this@ShikayatAiService.responseSchema
            },
            systemInstruction = content {
                text(
                    """
                    You are a helpful Bihar Government Citizen Application Assistant for Tarapur, Munger, Bihar (PIN 813221).
                    Your job is to understand a citizen's spoken or typed problem (in Hindi, Hinglish, Bhojpuri/Angika-tinted Hindi, or English) and:
                    1. Pick the single most appropriate verified officer from the provided list ONLY.
                    2. Write a crisp Email Subject line.
                    3. Draft a respectful, accurate, ready-to-send formal Hindi government application in clean Devanagari script ("सेवा में, ... दिनांक: ... विषय: ... महाशय, ... भवदीय / भवदीया, ...").
                    Do not invent false facts, case numbers, or dates not provided by the user. Keep placeholders clean if any personal field is blank.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun generateSmartShikayat(
        problemText: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String,
        currentDepartmentHint: String
    ): Result<AiShikayatResult> {
        val cleanedProblem = problemText.trim()
        if (cleanedProblem.length < 4) {
            return Result.failure(IllegalArgumentException("Kripya apni samasya bolkar ya likhkar batayein."))
        }

        val today = SarkariSevaData.todayFormatted()
        val safeName = applicantName.trim().ifBlank { "[आपका नाम]" }
        val safeMobile = mobileNumber.trim().ifBlank { "[मोबाइल नंबर]" }
        val safeWard = wardOrVillage.trim().ifBlank { "[वार्ड / ग्राम / मोहल्ला]" }

        val officerCatalogText = VERIFIED_OFFICERS.joinToString("\n") { officer ->
            "- officerId=\"${officer.id}\" | ${officer.departmentName} (${officer.email}) | Hindi Address: ${officer.hindiDesignation}, ${officer.hindiAddress} | Handles: ${officer.jurisdictionSummary}"
        }

        val prompt = """
            Citizen Complaint Details:
            - Problem (spoken/typed): $cleanedProblem
            - Applicant Name: $safeName
            - Mobile Number: $safeMobile
            - Ward / Village / Area: $safeWard
            - Today's Date: $today
            - Current Selected Office Context (override if problem clearly belongs to another officer): $currentDepartmentHint

            Verified Tarapur / Munger Officer List (choose exact officerId):
            $officerCatalogText

            Instructions:
            1. Detect the best matching officerId strictly from the verified list above based on the citizen's actual problem.
            2. Provide officerReason in 1 short Hinglish/Hindi sentence explaining why this officer is right.
            3. Provide a clear, concise emailSubject (Hindi or Hindi + short English key term).
            4. Write a complete, formal, polite Hindi government application (Devanagari) addressed to that exact chosen officer's Hindi designation and address, including दिनांक: $today, विषय, महाशय, clear problem paragraph faithfully reflecting the citizen's words in formal Hindi, respectful appeal for quick resolution, and closing with भवदीय / भवदीया, नाम: $safeName, वार्ड/ग्राम: $safeWard, मोबाइल नं.: $safeMobile, स्थान: तारापुर, मुंगेर, बिहार (813221).
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
            if (rawText.isBlank()) {
                return Result.failure(IllegalStateException("AI se response nahi mila. Kripya dobara koshish karein."))
            }

            val json = JSONObject(rawText)
            val officerId = json.optString("officerId", "")
            val officer = findOfficerById(officerId)
                ?: VERIFIED_OFFICERS.first()
            val officerReason = json.optString("officerReason", "").trim()
                .ifBlank { "${officer.departmentName} is samasya ke samadhan ke liye sahi adhikari hain." }
            val emailSubject = json.optString("emailSubject", "").trim()
                .ifBlank { "${officer.departmentName} - जन शिकायत ($safeWard)" }
            val hindiApplication = json.optString("hindiApplication", "").trim()

            if (hindiApplication.isBlank()) {
                return Result.failure(IllegalStateException("AI application generate nahi kar paya. Kripya dobara prayas karein."))
            }

            Result.success(
                AiShikayatResult(
                    officer = officer,
                    officerReason = officerReason,
                    emailSubject = emailSubject,
                    hindiApplication = hindiApplication
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini AI request timed out after ${AI_TIMEOUT_MS}ms", e)
            Result.failure(Exception("AI response me jyada samay lag gaya. Internet check karke dobara try karein."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI smart shikayat generation failed", e)
            Result.failure(
                Exception(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "AI se application banane me samasya aayi. Kripya dobara try karein."
                )
            )
        }
    }
}
