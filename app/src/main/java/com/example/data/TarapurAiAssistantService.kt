package com.example.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

data class TarapurDepartmentRoute(
    val id: String,
    val displayTitleHindi: String,
    val englishSubtitle: String,
    val helplineNumber: String,
    val helplineLabel: String,
    val portalUrl: String?,
    val portalLabel: String?,
    val officerEmail: String?,
    val officerDepartmentName: String?,
    val officerDesignationHindi: String?,
    val officerAddressHindi: String?,
    val isUrgentBlood: Boolean = false,
    val routingDescription: String
)

data class TarapurAiAssistantResult(
    val userQuery: String,
    val department: TarapurDepartmentRoute,
    val shortHindiAnswer: String,
    val emailSubject: String,
    val hindiApplication: String,
    val isFromCache: Boolean = false,
    val groundedSources: List<GroundedWebSource> = emptyList(),
    val usedLiveSearch: Boolean = false,
    val liveSearchQueries: List<String> = emptyList()
) {
    fun toShikayatTarget(): ShikayatTarget? {
        val email = department.officerEmail?.takeIf { it.isNotBlank() } ?: return null
        return ShikayatTarget(
            departmentName = department.officerDepartmentName ?: department.displayTitleHindi,
            officerDesignationHindi = department.officerDesignationHindi ?: "संबंधित पदाधिकारी",
            officeAddressHindi = department.officerAddressHindi ?: "तारापुर, मुंगेर, बिहार - 813221",
            issueTitle = "${department.displayTitleHindi} — AI सहायक",
            hindiSubject = emailSubject.ifBlank { "${department.displayTitleHindi} के संबंध में आवेदन" },
            defaultProblemDetails = userQuery,
            officerEmail = email,
            portalUrl = department.portalUrl ?: SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = department.portalLabel ?: "Bihar Lok Shikayat",
            prefilledHindiLetter = hindiApplication.takeIf { it.isNotBlank() },
            prefilledAiReason = "AI तारापुर सहायक द्वारा चयनित विभाग: ${department.displayTitleHindi}"
        )
    }
}

data class LiveBiharSearchResult(
    val query: String,
    val hindiSummary: String,
    val sources: List<GroundedWebSource>,
    val searchQueries: List<String>,
    val usedLiveGoogleSearch: Boolean,
    val checkedAtMillis: Long = System.currentTimeMillis()
)

class TarapurAiAssistantService {

    companion object {
        private const val TAG = "TarapurAiAssistant"
        private const val AI_TIMEOUT_MS = 60_000L

        val DEPARTMENTS: List<TarapurDepartmentRoute> = listOf(
            TarapurDepartmentRoute(
                id = "nagar_panchayat",
                displayTitleHindi = "तारापुर नगर पंचायत (17 वार्ड)",
                englishSubtitle = "Street Light, Naala, Kachra, Paani & Holding Tax",
                helplineNumber = "+919401674074",
                helplineLabel = "Call +91 9401674074",
                portalUrl = "https://www.tarapurnagarpanchayat.in/grievance",
                portalLabel = "Tarapur NP Portal",
                officerEmail = "contact@np-tarapur.org.in",
                officerDepartmentName = "Nagar Panchayat Tarapur",
                officerDesignationHindi = "कार्यपालक पदाधिकारी (Executive Officer)",
                officerAddressHindi = "नगर पंचायत भवन, मुख्य मार्ग, तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Tarapur 17 Wards civic problems: street light, dark road, drain/naala/gutter, garbage/kachra pickup, water supply/nal-jal, water ATM, holding/property tax"
            ),
            TarapurDepartmentRoute(
                id = "hospital",
                displayTitleHindi = "तारापुर अनुमंडल अस्पताल व स्वास्थ्य सेवा",
                englishSubtitle = "Doctor, Free Medicine, Ambulance 102 & Health 104",
                helplineNumber = "104",
                helplineLabel = "Call Health 104 (Ambulance 102)",
                portalUrl = TarapurEssentialsData.SHS_BIHAR_URL,
                portalLabel = "State Health Society Bihar",
                officerEmail = "sdotrp@gmail.com",
                officerDepartmentName = "SDM Tarapur (Hospital Complaint)",
                officerDesignationHindi = "अनुमंडल पदाधिकारी (SDM / SDO)",
                officerAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Sub-Divisional Hospital Tarapur, doctor absent, free medicine/pathology test not given, 102 ambulance, referral, hospital cleanliness or bed issue"
            ),
            TarapurDepartmentRoute(
                id = "school",
                displayTitleHindi = "सरकारी स्कूल व शिक्षा शिकायत",
                englishSubtitle = "Teacher, Mid-Day Meal (MDM), Scholarship & Building",
                helplineNumber = "1100",
                helplineLabel = "Call Bihar Sahyog 1100",
                portalUrl = SarkariSevaData.SAHYOG_PORTAL_URL,
                portalLabel = "Bihar Sahyog Portal",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                officerDepartmentName = "BDO Tarapur (School Complaint)",
                officerDesignationHindi = "प्रखंड विकास पदाधिकारी (BDO)",
                officerAddressHindi = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Government school complaints in Tarapur: teacher absent, no classes, Mid-Day Meal (MDM) bad or stopped, scholarship/cycle/poshak money not received, school toilet/water/building"
            ),
            TarapurDepartmentRoute(
                id = "bijli_sbpdcl",
                displayTitleHindi = "तारापुर बिजली सेवा (SBPDCL)",
                englishSubtitle = "Power Cut, Smart Meter, Bill & Transformer",
                helplineNumber = "1912",
                helplineLabel = "Call SBPDCL 1912",
                portalUrl = "https://www.sbpdcl.co.in/ComplaintFormLatest.aspx",
                portalLabel = "SBPDCL Online Complaint",
                officerEmail = "pgrotarapur01@gmail.com",
                officerDepartmentName = "PGRO Tarapur (Bijli Escalation)",
                officerDesignationHindi = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
                officerAddressHindi = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Electricity supply cut (bijli kati hai), transformer burnt, loose electric wire, smart meter recharge, wrong electricity bill, SBPDCL connection"
            ),
            TarapurDepartmentRoute(
                id = "ration_epds",
                displayTitleHindi = "राशन कार्ड व डीलर शिकायत (ePDS / AePDS)",
                englishSubtitle = "Dealer Kam Anaj, Kalabazari & Ration Card List",
                helplineNumber = "1967",
                helplineLabel = "Call Ration 1967",
                portalUrl = "https://epds.bihar.gov.in/",
                portalLabel = "ePDS Bihar Portal",
                officerEmail = "sdotrp@gmail.com",
                officerDepartmentName = "SDM Tarapur (PDS / Ration)",
                officerDesignationHindi = "अनुमंडल पदाधिकारी (SDM / SDO)",
                officerAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Ration card new/correction, PDS dealer (kotedar) giving less grain, black marketing, biometric/ePOS issue, ration card list check"
            ),
            TarapurDepartmentRoute(
                id = "kisan_dbt",
                displayTitleHindi = "किसान व कृषि सेवा (DBT Agriculture Bihar)",
                englishSubtitle = "Kisan Registration, Diesel/Seed Subsidy & PM-KISAN",
                helplineNumber = "18001801551",
                helplineLabel = "Call Kisan 1800-180-1551",
                portalUrl = "https://dbtagriculture.bihar.gov.in/",
                portalLabel = "DBT Agriculture Bihar",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                officerDepartmentName = "BDO Tarapur (Krishi / Kisan)",
                officerDesignationHindi = "प्रखंड विकास पदाधिकारी (BDO)",
                officerAddressHindi = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Farmer registration (kisan panjikaran), krishi input anudan, diesel subsidy, seed subsidy, agricultural machinery, paddy procurement (PACS), PM-KISAN"
            ),
            TarapurDepartmentRoute(
                id = "jameen_co_dclr",
                displayTitleHindi = "जमीन, दाखिल-खारिज व परिमार्जन (CO / DCLR)",
                englishSubtitle = "Bihar Bhumi, Mutation, Lagan, Bhu-Naksha & Survey",
                helplineNumber = "9031671394",
                helplineLabel = "Call CO Tarapur 9031671394",
                portalUrl = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
                portalLabel = "Bihar Bhumi Portal",
                officerEmail = "cotarapur4@gmail.com",
                officerDepartmentName = "CO Tarapur (Jameen / Revenue)",
                officerDesignationHindi = "अंचलाधिकारी / राजस्व अधिकारी (CO / RO)",
                officerAddressHindi = "अंचल कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Land mutation (dakhil-kharij) pending/rejected, parimarjan plus jamabandi correction, lagan rasid, LPC, khatiyan, bhu-naksha, land measurement (amin), DLRS survey, DCLR land dispute"
            ),
            TarapurDepartmentRoute(
                id = "rtps",
                displayTitleHindi = "RTPS / Service Online Bihar प्रमाण-पत्र",
                englishSubtitle = "Jati, Aay, Niwas, NCL, EWS, Birth & Character Cert",
                helplineNumber = "9031071641",
                helplineLabel = "Call BDO Tarapur 9031071641",
                portalUrl = SarkariSevaData.RTPS_PORTAL_URL,
                portalLabel = "Service Online (RTPS)",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                officerDepartmentName = "BDO Tarapur (RTPS)",
                officerDesignationHindi = "प्रखंड विकास पदाधिकारी (BDO)",
                officerAddressHindi = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Caste (jati), Income (aay), Residence (niwas), NCL, EWS, birth/death certificate, marriage, driving license, character certificate via Service Online Bihar RTPS"
            ),
            TarapurDepartmentRoute(
                id = "bdo_bpro",
                displayTitleHindi = "प्रखंड विकास व ग्राम पंचायत (BDO / BPRO)",
                englishSubtitle = "PM Awas, Pension, MNREGA & Rural Nal-Jal",
                helplineNumber = "9031071641",
                helplineLabel = "Call BDO Tarapur 9031071641",
                portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
                portalLabel = "Bihar Lok Shikayat",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                officerDepartmentName = "BDO / BPRO Tarapur",
                officerDesignationHindi = "प्रखंड विकास पदाधिकारी (BDO)",
                officerAddressHindi = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "PM Awas Yojana, old-age/widow/disability pension, MNREGA wages/job card, Gram Panchayat Mukhiya/Sachiv, rural road/drain/nal-jal, BPRO Tarapur"
            ),
            TarapurDepartmentRoute(
                id = "affidavit_notary",
                displayTitleHindi = "शपथ पत्र एवं नोटरी गाइड (Affidavit / Notary)",
                englishSubtitle = "Notary Public vs Executive Magistrate (SDO Court Tarapur)",
                helplineNumber = "9473191395",
                helplineLabel = "Call SDO Office 9473191395",
                portalUrl = SarkariSevaData.RTPS_PORTAL_URL,
                portalLabel = "Service Online Bihar",
                officerEmail = "sdotrp@gmail.com",
                officerDepartmentName = "SDM / SDO Office Tarapur",
                officerDesignationHindi = "अनुमंडल पदाधिकारी (SDM / SDO)",
                officerAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "How to make affidavit (shapat patra), Notary Public vs Executive / 1st Class Magistrate affidavit at SDO Court Tarapur, name spelling correction, gap certificate, delayed birth affidavit"
            ),
            TarapurDepartmentRoute(
                id = "rti_jaankari",
                displayTitleHindi = "सूचना का अधिकार — बिहार RTI (JAANKARI)",
                englishSubtitle = "Online RTI Filing, Status & First Appeal",
                helplineNumber = "155311",
                helplineLabel = "Call RTI 155311 (Enquiry 155310)",
                portalUrl = "https://jaankari.bihar.gov.in/",
                portalLabel = "Bihar RTI (JAANKARI)",
                officerEmail = "sdotrp@gmail.com",
                officerDepartmentName = "PIO / SDM Office Tarapur (RTI)",
                officerDesignationHindi = "लोक सूचना पदाधिकारी (PIO) — अनुमंडल कार्यालय",
                officerAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Right to Information (RTI), asking official records/information from any Bihar govt office, JAANKARI portal, RTI tracking or appeal"
            ),
            TarapurDepartmentRoute(
                id = "sdpo_police",
                displayTitleHindi = "पुलिस व कानून-व्यवस्था (SDPO Tarapur / 112)",
                englishSubtitle = "Emergency 112, Cyber 1930, Women 181 & SDPO",
                helplineNumber = "112",
                helplineLabel = "Call Police 112",
                portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
                portalLabel = "Bihar Lok Shikayat",
                officerEmail = "sdpo.tarapur-mgr@gov.in",
                officerDepartmentName = "SDPO Tarapur (Police)",
                officerDesignationHindi = "अनुमंडल पुलिस पदाधिकारी (SDPO)",
                officerAddressHindi = "अनुमंडल पुलिस कार्यालय, तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Police emergency, FIR not lodged, theft, fight, threat, harassment, cyber fraud (1930), women safety (181), traffic or police station complaint in Tarapur"
            ),
            TarapurDepartmentRoute(
                id = "pgro_sdm_dm",
                displayTitleHindi = "लोक शिकायत / SDM / DM (Escalation)",
                englishSubtitle = "60-Day Legal Redressal, PGRO Tarapur, SDM & DM Munger",
                helplineNumber = "18003456284",
                helplineLabel = "Call Lok Shikayat 1800-345-6284",
                portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
                portalLabel = "Bihar Lok Shikayat",
                officerEmail = "pgrotarapur01@gmail.com",
                officerDepartmentName = "PGRO Tarapur (Lok Shikayat)",
                officerDesignationHindi = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
                officerAddressHindi = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
                routingDescription = "Long-pending unresolved government complaint, officer not listening, bribe/corruption complaint, escalation to PGRO Tarapur, SDM Tarapur, DM Munger or Janta Darbar"
            ),
            TarapurDepartmentRoute(
                id = "urgent_blood_help",
                displayTitleHindi = "तारापुर इमरजेंसी ब्लड हेल्प (Urgent Blood)",
                englishSubtitle = "Free Voluntary Blood Donor Request (₹0 Help)",
                helplineNumber = "104",
                helplineLabel = "Call Health 104 / Ambulance 102",
                portalUrl = TarapurEssentialsData.SHS_BIHAR_URL,
                portalLabel = "State Health Society Bihar",
                officerEmail = null,
                officerDepartmentName = null,
                officerDesignationHindi = null,
                officerAddressHindi = null,
                isUrgentBlood = true,
                routingDescription = "Urgent blood needed, blood donor required (A+, B+, O+, AB+, negative groups) for patient at Anumandal Hospital Tarapur or nearby hospital"
            )
        )

        fun findDepartment(id: String): TarapurDepartmentRoute {
            return DEPARTMENTS.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }
                ?: DEPARTMENTS.first { it.id == "pgro_sdm_dm" }
        }
    }

    private fun isInstantEmergencyOrHelplineQuery(query: String): Boolean {
        val q = query.lowercase()
        val hasEmergency = listOf(
            "blood", "ब्लड", "खून", "donor", "डोनर", "rakt", "रक्त",
            "ambulance", "एम्बुलेंस", "emergency", "इमरजेंसी"
        ).any { it in q }
        val asksForNumber = listOf("number", "नंबर", "no.", "helpline", "हेल्पलाइन", "phone", "फोन", "call", "कॉल", "contact")
            .any { it in q }
        val isShortQuery = q.split(Regex("\\s+")).size <= 6
        return (hasEmergency && isShortQuery) || (asksForNumber && isShortQuery && listOf(
            "police", "पुलिस", "hospital", "अस्पताल", "bijli", "बिजली", "ration", "राशन",
            "ambulance", "एम्बुलेंस", "health", "स्वास्थ्य", "sdo", "sdm", "bdo", "co ",
            "नगर पंचायत", "nagar panchayat", "kisan", "किसान", "rti", "cyber", "साइबर", "mahila", "महिला"
        ).any { it in q })
    }

    private fun needsLiveGoogleSearch(query: String): Boolean {
        val q = query.lowercase()
        return listOf(
            "aaj", "आज", "today", "latest", "taza", "ताज़ा", "ताजा", "new ", "नई", "नया",
            "update", "अपडेट", "notice", "नोटिस", "bharti", "भर्ती", "vacancy", "वैकेंसी",
            "exam", "परीक्षा", "result", "रिजल्ट", "admit", "एडमिट", "admission", "दाखिला",
            "scholarship", "छात्रवृत्ति", "last date", "लास्ट डेट", "deadline", "तिथि",
            "university", "विश्वविद्यालय", "bpsc", "bssc", "btsc", "csbc", "medhasoft", "pms",
            "news", "खबर", "समाचार", "yojana", "योजना", "status", "स्टेटस", "kab ", "कब "
        ).any { it in q }
    }

    suspend fun askAssistant(
        query: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String,
        preferFastVoice: Boolean = false
    ): Result<TarapurAiAssistantResult> {
        val cleanedQuery = query.trim()
        if (cleanedQuery.length < 3) {
            return Result.failure(IllegalArgumentException("Kripya apni samasya ya sawal bolkar ya likhkar batayein."))
        }

        val safeWard = wardOrVillage.trim().ifBlank { "Tarapur, Munger" }

        // Instant zero-latency path for emergencies & direct Tarapur helpline number requests
        if (isInstantEmergencyOrHelplineQuery(cleanedQuery)) {
            return Result.success(resolveLocalTarapurFallback(cleanedQuery, safeWard))
        }

        val catalog = DEPARTMENTS.joinToString("\n") { dept ->
            "${dept.id}: ${dept.displayTitleHindi} (Helpline ${dept.helplineNumber}) — ${dept.routingDescription}"
        }
        val allowedDeptIds = DEPARTMENTS.joinToString(", ") { "\"${it.id}\"" }

        // Run Google Search Grounding ONLY when live/fresh web info is actually needed
        val shouldSearchLive = !preferFastVoice && needsLiveGoogleSearch(cleanedQuery)
        if (shouldSearchLive && GeminiRestClient.hasConfiguredApiKey()) {
            val groundedPrompt = """
                You are "AI तारापुर सहायक" for Tarapur, Munger, Bihar (PIN 813221).
                User question (Ward/Area: $safeWard): "$cleanedQuery"

                Use live Google Search strictly from OFFICIAL portals ONLY (.gov.in, .nic.in, .ac.in, tarapurnagarpanchayat.in — NEVER cite third-party blogs or private news sites):
                - Civic: tarapurnagarpanchayat.in, munger.nic.in
                - Land: biharbhumi.bihar.gov.in, bhuabhilekh.bihar.gov.in, land.bihar.gov.in/Ror2025/RoR.aspx, bhunaksha.bihar.gov.in, bhulagan.bihar.gov.in, parimarjanplus.bihar.gov.in, dlrs.bihar.gov.in/services
                - Education & Scholarship: pmsonline.bihar.gov.in, medhasoft.bihar.gov.in, mungeruniversity.ac.in
                - Bharti & Yojana: bpsc.bihar.gov.in, bssc.bihar.gov.in, csbc.bihar.gov.in, btsc.bihar.gov.in, udyami.bihar.gov.in

                Pick ONE best department id from [$allowedDeptIds]:
                $catalog

                Respond strictly in this clean 3-line format (no markdown stars), using Simple Hindi with clear key English terms (e.g. Dakhil-Kharij, Jamabandi, Exam Form, Scholarship, Last Date):
                DEPT: <exact_department_id>
                SUBJECT: <short Hindi email subject or empty if urgent_blood_help>
                ANSWER: <warm, accurate Simple Hindi answer with key English terms in 2-3 crisp sentences including latest verified dates/steps and official Tarapur helpline or portal name>
            """.trimIndent()

            val groundedAttempt = runCatching {
                GeminiRestClient.generateGroundedText(
                    prompt = groundedPrompt,
                    temperature = 0.2,
                    maxOutputTokens = 420
                )
            }
            if (groundedAttempt.isSuccess) {
                val grounded = groundedAttempt.getOrThrow()
                val parsed = parseGroundedAssistantLines(
                    cleanedQuery = cleanedQuery,
                    safeWard = safeWard,
                    rawText = grounded.text,
                    sources = OfficialDomainValidator.filterOfficialSources(grounded.sources),
                    searchQueries = grounded.searchQueries,
                    usedGoogleSearch = grounded.usedGoogleSearch
                )
                return Result.success(parsed)
            }
        }

        // Fast structured JSON call (pooled OkHttp + zero thinking budget = ~1-2s!)
        val maxSentences = if (preferFastVoice) "2 very short spoken sentences" else "2 short sentences"
        val prompt = """
            You are "AI तारापुर सहायक" for Tarapur, Munger, Bihar (813221).
            User query (Ward/Area: $safeWard): "$cleanedQuery"

            Departments (pick ONE exact id from [$allowedDeptIds]):
            $catalog

            Rules:
            - Never invent phone numbers or URLs. Use only verified Tarapur/Bihar offices & helplines above.
            - Reply in warm, simple Devanagari Hindi ($maxSentences max) giving exact next steps & helpline.

            Return ONLY valid JSON with these 3 short string keys:
            {"departmentId":"one of [$allowedDeptIds]","shortHindiAnswer":"$maxSentences in simple Hindi","emailSubject":"concise Hindi email subject (empty string if urgent_blood_help)"}
        """.trimIndent()

        return try {
            val rawText = GeminiRestClient.generateJsonText(
                prompt = prompt,
                temperature = 0.2,
                maxOutputTokens = if (preferFastVoice) 260 else 380
            )
            val json = GeminiRestClient.parseJsonObject(rawText)
            val departmentId = json.optString("departmentId", "pgro_sdm_dm")
            val department = findDepartment(departmentId)
            val shortAnswer = json.optString("shortHindiAnswer", "").trim()
                .ifBlank { "${department.displayTitleHindi} इस सेवा/समस्या के लिए सही विभाग है। नीचे दिए गए बटन से कॉल, पोर्टल या शिकायत शुरू करें।" }
            val emailSubject = json.optString("emailSubject", "").trim()

            Result.success(
                TarapurAiAssistantResult(
                    userQuery = cleanedQuery,
                    department = department,
                    shortHindiAnswer = shortAnswer,
                    emailSubject = emailSubject,
                    hindiApplication = ""
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "AI Tarapur Sahayak timed out; using verified local Tarapur knowledge fallback", e)
            Result.success(resolveLocalTarapurFallback(cleanedQuery, safeWard))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Live Gemini call failed (${e.message}); using verified local Tarapur knowledge fallback", e)
            Result.success(resolveLocalTarapurFallback(cleanedQuery, safeWard))
        }
    }

    /**
     * Automatically fetches today's verified live updates via Gemini + Google Search Grounding
     * strictly from official Tarapur/Munger/Bihar .gov.in, .nic.in, .ac.in, and tarapurnagarpanchayat.in portals.
     */
    suspend fun fetchAutoLiveOfficialUpdates(): Result<CachedLiveUpdatesBundle> {
        val nowMillis = System.currentTimeMillis()
        if (!GeminiRestClient.hasConfiguredApiKey()) {
            return Result.success(
                CachedLiveUpdatesBundle(
                    items = LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS,
                    fetchedAtMillis = nowMillis,
                    usedLiveGoogleSearch = false
                )
            )
        }

        val prompt = """
            You are the official live updates engine for "Tarapur Help & Seva" (Tarapur, Munger, Bihar - PIN 813221).
            Use live Google Search RIGHT NOW to gather today's latest verified notices and active announcements strictly from these official government and university portals ONLY (NEVER use unofficial third-party blogs, YouTube, or private job/news websites):
            1. TARAPUR_MUNGER: https://www.tarapurnagarpanchayat.in/ and https://munger.nic.in/ (Tarapur Nagar Panchayat notices, Munger District DM/SDO notices or officer updates)
            2. LAND_BHUMI: https://biharbhumi.bihar.gov.in/ (Dakhil-Kharij, Jamabandi, LPC, e-Mapi), https://bhuabhilekh.bihar.gov.in/bhu-lekh/ (Khatiyan, Survey, digital land records), https://land.bihar.gov.in/Ror2025/RoR.aspx (Apna Khata RoR 2025), https://bhunaksha.bihar.gov.in/, https://bhulagan.bihar.gov.in/, https://parimarjanplus.bihar.gov.in/, https://dlrs.bihar.gov.in/services (DLRS Bihar Special Land Survey)
            3. SCHOLARSHIP: https://pmsonline.bihar.gov.in/ and https://medhasoft.bihar.gov.in/ (Bihar Scholarship deadlines, finalization, DBT status)
            4. MUNGER_UNIVERSITY: https://mungeruniversity.ac.in/ (exam forms, admissions, admit cards, results)
            5. SARKARI_BHARTI: https://bpsc.bihar.gov.in/, https://bssc.bihar.gov.in/, https://csbc.bihar.gov.in/, https://btsc.bihar.gov.in/ (Bihar Sarkari Bharti notices, vacancies, exam dates)
            6. SARKARI_YOJANA: https://udyami.bihar.gov.in/ and https://www.7nishchay-yuvaupmission.bihar.gov.in/ (Bihar Sarkari Yojana updates)

            Write 7 concise update items (at least 1 for TARAPUR_MUNGER, 2 for LAND_BHUMI covering Bihar Bhumi + Bhu-Abhilekh/DLRS/Parimarjan, 1 for SCHOLARSHIP, 1 for MUNGER_UNIVERSITY, 1 for SARKARI_BHARTI, 1 for SARKARI_YOJANA).
            Language: Simple Hindi with clear key English terms (e.g., Dakhil-Kharij, Jamabandi, Khatiyan, Exam Form, Scholarship, Last Date, Admit Card).
            Never fabricate exact deadlines—if a specific deadline is not confirmed on the official portal today, summarize the current official notice/service status accurately.

            Output STRICTLY one item per line using this exact pipe format (no markdown, no bullets, no extra prose):
            ITEM|CATEGORY|TITLE|SUMMARY|BADGE|OFFICIAL_URL|URGENT
            Where:
            - CATEGORY is one of: TARAPUR_MUNGER, LAND_BHUMI, SCHOLARSHIP, MUNGER_UNIVERSITY, SARKARI_BHARTI, SARKARI_YOJANA
            - TITLE is short (max 80 chars, Simple Hindi + English terms)
            - SUMMARY is 1-2 crisp sentences (max 210 chars, Simple Hindi + English terms)
            - BADGE is short status/date label (e.g. "Active Today", "Last Date: ...", "Special Survey", "Official Notice")
            - OFFICIAL_URL must be one of the official .gov.in / .nic.in / .ac.in / tarapurnagarpanchayat.in URLs listed above
            - URGENT is true or false
        """.trimIndent()

        return try {
            val grounded = GeminiRestClient.generateGroundedText(
                prompt = prompt,
                temperature = 0.2,
                maxOutputTokens = 1400
            )
            val verifiedGroundedSources = OfficialDomainValidator.filterOfficialSources(grounded.sources)
            val parsedItems = parseAutoLiveUpdateLines(
                rawText = grounded.text,
                verifiedGroundedSources = verifiedGroundedSources
            )
            val finalItems = if (parsedItems.size >= 4) {
                ensureAllCategoriesPresent(parsedItems)
            } else {
                // Supplement fallback items with any newly grounded official sources
                LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS.map { base ->
                    val matchingExtras = verifiedGroundedSources.filter { src ->
                        src.url != base.sourceUrl && matchesCategory(src.domain, base.category)
                    }
                    base.copy(
                        extraSources = (base.extraSources + matchingExtras)
                            .distinctBy { it.url.lowercase() }
                            .take(4)
                    )
                }
            }

            Result.success(
                CachedLiveUpdatesBundle(
                    items = finalItems,
                    fetchedAtMillis = nowMillis,
                    usedLiveGoogleSearch = grounded.usedGoogleSearch || parsedItems.size >= 4,
                    searchQueries = grounded.searchQueries
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Auto live official updates fetch fell back to verified catalog: ${e.message}")
            Result.failure(e)
        }
    }

    private fun parseAutoLiveUpdateLines(
        rawText: String,
        verifiedGroundedSources: List<GroundedWebSource>
    ): List<LiveOfficialUpdateItem> {
        val cleaned = rawText.replace("**", "").trim()
        val items = mutableListOf<LiveOfficialUpdateItem>()
        cleaned.lines().forEachIndexed { index, rawLine ->
            val line = rawLine.trim().removePrefix("-").removePrefix("*").trim()
            if (!line.startsWith("ITEM|", ignoreCase = true)) return@forEachIndexed
            val parts = line.split("|").map { it.trim() }
            if (parts.size < 6) return@forEachIndexed

            val category = AutoLiveUpdateCategory.fromId(parts[1])
            val title = parts[2].take(110).trim()
            val summary = parts[3].take(280).trim()
            val badge = parts[4].take(40).ifBlank { "Official Update" }
            val rawUrl = parts[5]
            val isUrgent = parts.getOrNull(6)?.equals("true", ignoreCase = true) == true
            if (title.length < 4 || summary.length < 10) return@forEachIndexed

            val safePortal = if (OfficialDomainValidator.isStrictOfficialUrl(rawUrl)) {
                val host = OfficialDomainValidator.extractHost(rawUrl)
                val catalog = OfficialDomainValidator.VERIFIED_PORTALS.firstOrNull {
                    host == it.domain || host.endsWith(".${it.domain}")
                }
                OfficialDomainValidator.OfficialPortalMeta(
                    domain = host,
                    label = catalog?.label ?: host,
                    url = rawUrl
                )
            } else {
                OfficialDomainValidator.matchCatalogPortalByHint("$title $summary $rawUrl", category)
            }

            val extraOfficialSources = verifiedGroundedSources.filter { src ->
                !src.url.equals(safePortal.url, ignoreCase = true) && matchesCategory(src.domain, category)
            }.take(3)

            items.add(
                LiveOfficialUpdateItem(
                    id = "live_${category.id}_$index",
                    category = category,
                    titleHindi = title,
                    summaryHindi = summary,
                    statusOrDateBadge = badge,
                    sourceLabel = safePortal.label,
                    sourceDomain = safePortal.domain,
                    sourceUrl = safePortal.url,
                    extraSources = extraOfficialSources,
                    isUrgent = isUrgent
                )
            )
        }
        return items
    }

    private fun ensureAllCategoriesPresent(parsed: List<LiveOfficialUpdateItem>): List<LiveOfficialUpdateItem> {
        val result = parsed.toMutableList()
        val presentCats = parsed.map { it.category }.toSet()
        LiveOfficialUpdatesCacheStore.DEFAULT_VERIFIED_FALLBACK_ITEMS.forEach { fallback ->
            if (fallback.category !in presentCats) {
                result.add(fallback)
            }
        }
        return result
    }

    private fun matchesCategory(domain: String, category: AutoLiveUpdateCategory): Boolean {
        val d = domain.lowercase()
        return when (category) {
            AutoLiveUpdateCategory.TARAPUR_MUNGER -> "tarapurnagarpanchayat" in d || "munger.nic" in d
            AutoLiveUpdateCategory.LAND_BHUMI -> listOf("biharbhumi", "bhuabhilekh", "land.bihar", "bhunaksha", "bhulagan", "parimarjan", "dlrs").any { it in d }
            AutoLiveUpdateCategory.SCHOLARSHIP -> "pmsonline" in d || "medhasoft" in d
            AutoLiveUpdateCategory.MUNGER_UNIVERSITY -> "mungeruniversity" in d
            AutoLiveUpdateCategory.SARKARI_BHARTI -> listOf("bpsc", "bssc", "csbc", "btsc").any { it in d }
            AutoLiveUpdateCategory.SARKARI_YOJANA -> "udyami" in d || "7nishchay" in d
        }
    }

    /**
     * Real-time Google Search Grounding for the "Latest Bihar Updates" section
     * (Tarapur Civic, Bihar Bhumi/Survey, Bihar Sarkari Bharti, Scholarship deadlines, Munger University exam notices, Bihar Yojana news).
     */
    suspend fun searchLatestBiharUpdates(query: String): Result<LiveBiharSearchResult> {
        val cleaned = query.trim()
        if (cleaned.length < 3) {
            return Result.failure(IllegalArgumentException("Kripya Bihar update ya exam/bharti ka sawal likhein."))
        }

        val prompt = """
            You are "Tarapur Help & Seva" Live Bihar & Tarapur Updates Assistant (Tarapur, Munger, Bihar - 813221).
            Search Google in real-time for the user's query: "$cleaned"

            Focus STRICTLY on OFFICIAL government and university portals ONLY (.gov.in, .nic.in, .ac.in, tarapurnagarpanchayat.in — NEVER cite unofficial blogs or private websites):
            - Tarapur & Munger: tarapurnagarpanchayat.in, munger.nic.in
            - Bihar Land & Survey: biharbhumi.bihar.gov.in, bhuabhilekh.bihar.gov.in/bhu-lekh/, land.bihar.gov.in/Ror2025/RoR.aspx, bhunaksha.bihar.gov.in, bhulagan.bihar.gov.in, parimarjanplus.bihar.gov.in, dlrs.bihar.gov.in/services
            - Education & Scholarship: pmsonline.bihar.gov.in, medhasoft.bihar.gov.in, mungeruniversity.ac.in
            - Bharti & Yojana: btsc.bihar.gov.in, bpsc.bihar.gov.in, bssc.bihar.gov.in, csbc.bihar.gov.in, udyami.bihar.gov.in, 7nishchay-yuvaupmission.bihar.gov.in

            Write a crisp, helpful summary in Simple Hindi with clear key English terms (3-5 short bullet points or sentences) with:
            - Latest status / notice / important dates (if found)
            - Exact official portal name the resident or student should open
            - Never fabricate dates; if exact deadline is not confirmed, advise checking the linked official portal directly.
            Keep plain text (no markdown asterisks).
        """.trimIndent()

        return try {
            val grounded = GeminiRestClient.generateGroundedText(
                prompt = prompt,
                temperature = 0.2,
                maxOutputTokens = 768
            )
            val strictGroundedSources = OfficialDomainValidator.filterOfficialSources(grounded.sources)
            val mergedSources = buildList {
                addAll(strictGroundedSources)
                for (curated in curatedOfficialSourcesForQuery(cleaned)) {
                    if (none { it.url.equals(curated.url, ignoreCase = true) }) {
                        add(curated)
                    }
                }
            }.take(6)

            Result.success(
                LiveBiharSearchResult(
                    query = cleaned,
                    hindiSummary = grounded.text.replace("**", "").trim(),
                    sources = mergedSources,
                    searchQueries = grounded.searchQueries,
                    usedLiveGoogleSearch = grounded.usedGoogleSearch
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Live Bihar Search grounding fallback activated: ${e.message}")
            Result.success(buildCuratedBiharSearchFallback(cleaned))
        }
    }

    /**
     * Dedicated 'Sarkari Updates' engine using Google Search Grounding strictly for
     * Tarapur Block / Tarapur Sub-Division / Munger District, Bihar official news & Yojana details.
     * STRICT DOMAIN POLICY: Displays ONLY `.gov.in` and `.nic.in` government domains.
     */
    suspend fun fetchTarapurSarkariUpdates(): Result<TarapurSarkariUpdatesBundle> {
        val nowMillis = System.currentTimeMillis()
        if (!GeminiRestClient.hasConfiguredApiKey()) {
            return Result.success(
                TarapurSarkariUpdatesBundle(
                    items = TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS,
                    fetchedAtMillis = nowMillis,
                    usedLiveGoogleSearch = false
                )
            )
        }

        val prompt = """
            You are the dedicated "Sarkari Updates" Google Search Grounding engine for Tarapur Block, Tarapur Sub-Division, Munger District, Bihar (PIN 813221).
            Use live Google Search RIGHT NOW to fetch the latest official government news, Munger/Tarapur district announcements, and active Bihar & Central Yojana details for Tarapur residents.

            STRICT DOMAIN RULE: Cite and use ONLY official `.gov.in` and `.nic.in` government portals (NEVER use .com, .org, .in blogs, private news sites, YouTube, or .ac.in):
            - TARAPUR_NEWS: https://munger.nic.in/notice_category/announcements/ , https://state.bihar.gov.in/ , https://lokshikayat.bihar.gov.in/
            - YOJANA: https://udyami.bihar.gov.in/ , https://www.7nishchay-yuvaupmission.bihar.gov.in/ , https://pmsonline.bihar.gov.in/
            - PENSION_RATION: https://epds.bihar.gov.in/ , https://www.sspmis.bihar.gov.in/
            - KISAN_AWAS: https://pmayg.nic.in/ , https://dbtagriculture.bihar.gov.in/
            - LAND_RTPS: https://biharbhumi.bihar.gov.in/ , https://dlrs.bihar.gov.in/services , https://serviceonline.bihar.gov.in/

            Produce 6 concise, verified updates covering Tarapur/Munger official notices and major Yojana schemes (at least 1 each for TARAPUR_NEWS, YOJANA, PENSION_RATION, KISAN_AWAS, LAND_RTPS).
            Language: Simple Hindi with clear key English terms (e.g., Yojana, Last Date, e-KYC, DBT, Subsidy, Munger DM, Tarapur Block).
            Never fabricate fake deadlines; if a specific date is not confirmed today, accurately summarize the active official notice/scheme status and eligibility.

            Output STRICTLY one update per line in this exact pipe format (no markdown, no bullets):
            UPDATE|TOPIC|TITLE|SUMMARY|ACTION_OR_ELIGIBILITY|BADGE|GOV_OR_NIC_URL|URGENT
            Where:
            - TOPIC is one of: TARAPUR_NEWS, YOJANA, PENSION_RATION, KISAN_AWAS, LAND_RTPS
            - TITLE max 85 chars (Simple Hindi + English terms)
            - SUMMARY max 200 chars (1-2 crisp sentences)
            - ACTION_OR_ELIGIBILITY max 160 chars (who is eligible or exact Tarapur office/portal step)
            - BADGE short label (e.g., "Munger NIC Notice", "Active Yojana", "e-KYC Open", "DBT Subsidy")
            - GOV_OR_NIC_URL MUST be an official .gov.in or .nic.in URL only
            - URGENT is true or false
        """.trimIndent()

        return try {
            val grounded = GeminiRestClient.generateGroundedText(
                prompt = prompt,
                temperature = 0.2,
                maxOutputTokens = 1450
            )
            val strictGovSources = OfficialDomainValidator.filterStrictGovOrNicSources(grounded.sources)
            val parsedItems = parseTarapurSarkariUpdateLines(
                rawText = grounded.text,
                strictGovSources = strictGovSources
            )
            val finalItems = if (parsedItems.size >= 3) {
                ensureAllSarkariTopicsPresent(parsedItems)
            } else {
                TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS.map { base ->
                    val matchingExtras = strictGovSources.filter { src ->
                        !src.url.equals(base.portalUrl, ignoreCase = true) && matchesSarkariTopic(src.domain, base.topic)
                    }
                    base.copy(
                        extraGovSources = OfficialDomainValidator.filterStrictGovOrNicSources(
                            base.extraGovSources + matchingExtras
                        ).take(4)
                    )
                }
            }

            Result.success(
                TarapurSarkariUpdatesBundle(
                    items = finalItems,
                    fetchedAtMillis = nowMillis,
                    usedLiveGoogleSearch = grounded.usedGoogleSearch || parsedItems.size >= 3,
                    searchQueries = grounded.searchQueries
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Tarapur Sarkari Updates fetch fell back to verified .gov.in/.nic.in catalog: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * On-demand Google Search Grounding for any Tarapur region news or Bihar/Central Yojana query,
     * strictly displaying ONLY `.gov.in` and `.nic.in` sources.
     */
    suspend fun searchTarapurSarkariNewsAndYojana(query: String): Result<LiveBiharSearchResult> {
        val cleaned = query.trim()
        if (cleaned.length < 3) {
            return Result.failure(IllegalArgumentException("Kripya Tarapur news ya kisi sarkari yojana ka naam likhein."))
        }

        val prompt = """
            You are the "Sarkari Updates" Google Search Grounding assistant specifically for Tarapur, Munger, Bihar (PIN 813221).
            Search Google in real time for: "$cleaned" (Tarapur, Munger, Bihar official government update or Yojana details).

            STRICT DOMAIN RULE: Use ONLY official `.gov.in` and `.nic.in` government websites (such as munger.nic.in, state.bihar.gov.in, udyami.bihar.gov.in, 7nishchay-yuvaupmission.bihar.gov.in, pmayg.nic.in, epds.bihar.gov.in, sspmis.bihar.gov.in, dbtagriculture.bihar.gov.in, biharbhumi.bihar.gov.in, dlrs.bihar.gov.in, serviceonline.bihar.gov.in, pmsonline.bihar.gov.in, lokshikayat.bihar.gov.in). NEVER cite unofficial blogs or non-government sites.

            Write a crisp, helpful response in Simple Hindi with clear key English terms (3-5 short sentences/points) covering:
            - Latest official news/status for Tarapur / Munger / Bihar
            - Yojana benefit & eligibility (if asking about a scheme)
            - Exact official .gov.in or .nic.in portal name to check or apply
            Plain text only (no markdown asterisks). Never fabricate unverified dates.
        """.trimIndent()

        return try {
            val grounded = GeminiRestClient.generateGroundedText(
                prompt = prompt,
                temperature = 0.2,
                maxOutputTokens = 768
            )
            val strictGovSources = OfficialDomainValidator.filterStrictGovOrNicSources(grounded.sources)
            val mergedSources = buildList {
                addAll(strictGovSources)
                for (curated in StrictTarapurGovCatalog.curatedGovNicSourcesForQuery(cleaned)) {
                    if (none { it.url.equals(curated.url, ignoreCase = true) }) {
                        add(curated)
                    }
                }
            }.let { OfficialDomainValidator.filterStrictGovOrNicSources(it) }.take(6)

            Result.success(
                LiveBiharSearchResult(
                    query = cleaned,
                    hindiSummary = grounded.text.replace("**", "").trim(),
                    sources = mergedSources,
                    searchQueries = grounded.searchQueries,
                    usedLiveGoogleSearch = grounded.usedGoogleSearch
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Tarapur Sarkari Updates search fallback activated: ${e.message}")
            val curated = StrictTarapurGovCatalog.curatedGovNicSourcesForQuery(cleaned)
            val domainsLabel = curated.joinToString(", ") { it.domain }
            Result.success(
                LiveBiharSearchResult(
                    query = cleaned,
                    hindiSummary = "\"$cleaned\" के लिए तारापुर व मुंगेर क्षेत्र की आधिकारिक सरकारी सूचनाएं केवल सत्यापित .gov.in और .nic.in पोर्टल ($domainsLabel) पर देखें। नीचे दिए गए आधिकारिक सरकारी लिंक को 1-टैप में खोलें।",
                    sources = curated,
                    searchQueries = emptyList(),
                    usedLiveGoogleSearch = false
                )
            )
        }
    }

    private fun parseTarapurSarkariUpdateLines(
        rawText: String,
        strictGovSources: List<GroundedWebSource>
    ): List<TarapurSarkariUpdateItem> {
        val cleaned = rawText.replace("**", "").trim()
        val items = mutableListOf<TarapurSarkariUpdateItem>()
        cleaned.lines().forEachIndexed { index, rawLine ->
            val line = rawLine.trim().removePrefix("-").removePrefix("*").trim()
            if (!line.startsWith("UPDATE|", ignoreCase = true)) return@forEachIndexed
            val parts = line.split("|").map { it.trim() }
            if (parts.size < 7) return@forEachIndexed

            val topic = SarkariUpdateTopic.fromId(parts[1])
            val title = parts[2].take(110).trim()
            val summary = parts[3].take(260).trim()
            val actionOrEligibility = parts[4].take(200).trim()
            val badge = parts[5].take(38).ifBlank { "Official .gov.in" }
            val rawUrl = parts[6]
            val isUrgent = parts.getOrNull(7)?.equals("true", ignoreCase = true) == true
            if (title.length < 4 || summary.length < 10) return@forEachIndexed

            val safePortal = if (OfficialDomainValidator.isStrictGovOrNicUrl(rawUrl)) {
                val host = OfficialDomainValidator.extractHost(rawUrl)
                val catalog = StrictTarapurGovCatalog.VERIFIED_GOV_NIC_PORTALS.firstOrNull {
                    host == it.domain || host.endsWith(".${it.domain}")
                }
                StrictGovPortalMeta(
                    domain = host,
                    label = catalog?.label ?: host,
                    hindiPurpose = catalog?.hindiPurpose ?: "",
                    url = rawUrl,
                    topic = topic
                )
            } else {
                StrictTarapurGovCatalog.matchStrictGovPortalByHint("$title $summary $rawUrl", topic)
            }

            // Double-verify final URL is strictly .gov.in or .nic.in
            if (!OfficialDomainValidator.isStrictGovOrNicUrl(safePortal.url)) return@forEachIndexed

            val extraSources = strictGovSources.filter { src ->
                !src.url.equals(safePortal.url, ignoreCase = true) && matchesSarkariTopic(src.domain, topic)
            }.take(3)

            items.add(
                TarapurSarkariUpdateItem(
                    id = "tarapur_gov_${topic.id}_$index",
                    topic = topic,
                    titleHindi = title,
                    summaryHindi = summary,
                    eligibilityOrAction = actionOrEligibility,
                    statusBadge = badge,
                    portalName = safePortal.label,
                    portalDomain = safePortal.domain,
                    portalUrl = safePortal.url,
                    extraGovSources = OfficialDomainValidator.filterStrictGovOrNicSources(extraSources),
                    isUrgent = isUrgent
                )
            )
        }
        return items
    }

    private fun ensureAllSarkariTopicsPresent(
        parsed: List<TarapurSarkariUpdateItem>
    ): List<TarapurSarkariUpdateItem> {
        val result = parsed.toMutableList()
        val presentTopics = parsed.map { it.topic }.toSet()
        TarapurSarkariUpdatesCacheStore.DEFAULT_TARAPUR_GOV_NIC_ITEMS.forEach { fallback ->
            if (fallback.topic !in presentTopics) {
                result.add(fallback)
            }
        }
        return result
    }

    private fun matchesSarkariTopic(domain: String, topic: SarkariUpdateTopic): Boolean {
        val d = domain.lowercase()
        return when (topic) {
            SarkariUpdateTopic.ALL -> OfficialDomainValidator.isStrictGovOrNicHost(d)
            SarkariUpdateTopic.TARAPUR_NEWS -> "munger.nic" in d || "state.bihar.gov" in d || "lokshikayat" in d
            SarkariUpdateTopic.YOJANA -> "udyami" in d || "7nishchay" in d || "pmsonline" in d || "medhasoft" in d
            SarkariUpdateTopic.PENSION_RATION -> "epds" in d || "sspmis" in d
            SarkariUpdateTopic.KISAN_AWAS -> "pmayg" in d || "dbtagriculture" in d || "pmkisan" in d
            SarkariUpdateTopic.LAND_RTPS -> "biharbhumi" in d || "dlrs" in d || "serviceonline" in d || "bhuabhilekh" in d || "parimarjan" in d
        }
    }

    private fun parseGroundedAssistantLines(
        cleanedQuery: String,
        safeWard: String,
        rawText: String,
        sources: List<GroundedWebSource>,
        searchQueries: List<String>,
        usedGoogleSearch: Boolean
    ): TarapurAiAssistantResult {
        val cleanText = rawText.replace("**", "").trim()
        val lines = cleanText.lines()
        val deptLine = lines.firstOrNull { it.trim().startsWith("DEPT:", ignoreCase = true) }
            ?.substringAfter(":")?.trim().orEmpty()
        val subjectLine = lines.firstOrNull { it.trim().startsWith("SUBJECT:", ignoreCase = true) }
            ?.substringAfter(":")?.trim().orEmpty()
        val answerIdx = lines.indexOfFirst { it.trim().startsWith("ANSWER:", ignoreCase = true) }
        val answerText = if (answerIdx >= 0) {
            val firstPart = lines[answerIdx].substringAfter(":").trim()
            val rest = lines.drop(answerIdx + 1).joinToString(" ").trim()
            listOf(firstPart, rest).filter { it.isNotBlank() }.joinToString(" ").trim()
        } else {
            cleanText
        }

        val fallback = resolveLocalTarapurFallback(cleanedQuery, safeWard)
        val matchedDept = if (deptLine.isNotBlank() && DEPARTMENTS.any { it.id.equals(deptLine, ignoreCase = true) }) {
            findDepartment(deptLine)
        } else {
            fallback.department
        }

        val strictSources = OfficialDomainValidator.filterOfficialSources(sources)
        val combinedSources = buildList {
            addAll(strictSources)
            for (curated in curatedOfficialSourcesForQuery(cleanedQuery)) {
                if (none { it.url.equals(curated.url, ignoreCase = true) }) {
                    add(curated)
                }
            }
        }.take(6)

        return TarapurAiAssistantResult(
            userQuery = cleanedQuery,
            department = matchedDept,
            shortHindiAnswer = answerText.ifBlank { fallback.shortHindiAnswer },
            emailSubject = subjectLine.ifBlank { fallback.emailSubject },
            hindiApplication = "",
            isFromCache = false,
            groundedSources = combinedSources,
            usedLiveSearch = usedGoogleSearch,
            liveSearchQueries = searchQueries
        )
    }

    private fun curatedOfficialSourcesForQuery(query: String): List<GroundedWebSource> {
        val q = query.lowercase()
        val list = mutableListOf<GroundedWebSource>()
        if (listOf("tarapur", "तारापुर", "nagar panchayat", "नगर पंचायत", "ward", "वार्ड", "munger", "मुंगेर", "dm", "sdo", "officer", "holding").any { it in q }) {
            list.add(GroundedWebSource("Tarapur Nagar Panchayat", "https://www.tarapurnagarpanchayat.in/", "tarapurnagarpanchayat.in", true))
            list.add(GroundedWebSource("Munger District NIC", "https://munger.nic.in/", "munger.nic.in", true))
        }
        if (listOf("bhumi", "भूमि", "jameen", "जमीन", "ज़मीन", "dakhil", "दाखिल", "mutation", "jamabandi", "जमाबंदी", "lpc", "mapi", "मापी", "khatiyan", "खतियान", "survey", "सर्वे", "dlrs", "parimarjan", "परिमार्जन", "naksha", "नक्शा", "lagan", "लगान", "ror", "apna khata", "अपना खाता", "bhuabhilekh").any { it in q }) {
            list.add(GroundedWebSource("Bihar Bhumi Portal", "https://biharbhumi.bihar.gov.in/", "biharbhumi.bihar.gov.in", true))
            list.add(GroundedWebSource("Bihar Bhu-Abhilekh", "https://bhuabhilekh.bihar.gov.in/bhu-lekh/", "bhuabhilekh.bihar.gov.in", true))
            list.add(GroundedWebSource("Apna Khata RoR 2025", "https://land.bihar.gov.in/Ror2025/RoR.aspx", "land.bihar.gov.in", true))
            list.add(GroundedWebSource("Bhu-Naksha Bihar", "https://bhunaksha.bihar.gov.in/", "bhunaksha.bihar.gov.in", true))
            list.add(GroundedWebSource("Bhu-Lagan Bihar", "https://bhulagan.bihar.gov.in/", "bhulagan.bihar.gov.in", true))
            list.add(GroundedWebSource("Parimarjan Plus", "https://parimarjanplus.bihar.gov.in/", "parimarjanplus.bihar.gov.in", true))
            list.add(GroundedWebSource("DLRS Special Survey", "https://dlrs.bihar.gov.in/services", "dlrs.bihar.gov.in", true))
        }
        if (listOf("munger", "मुंगेर", "university", "विश्वविद्यालय", "exam", "परीक्षा", "result", "रिजल्ट", "umis", "college", "admission").any { it in q }) {
            list.add(GroundedWebSource("Munger University Official", "https://mungeruniversity.ac.in/", "mungeruniversity.ac.in", true))
            list.add(GroundedWebSource("Munger University Notifications", "https://mungeruniversity.ac.in/AllNotification", "mungeruniversity.ac.in", true))
        }
        if (listOf("scholarship", "छात्रवृत्ति", "medhasoft", "मेधासॉफ्ट", "pms", "bc", "ebc", "matric", "inter", "snatak").any { it in q }) {
            list.add(GroundedWebSource("Bihar Post Matric Scholarship (PMS)", "https://pmsonline.bihar.gov.in/", "pmsonline.bihar.gov.in", true))
            list.add(GroundedWebSource("MedhaSoft Bihar Portal", "https://medhasoft.bihar.gov.in/", "medhasoft.bihar.gov.in", true))
        }
        if (listOf("bharti", "भर्ती", "vacancy", "job", "नौकरी", "btsc", "bpsc", "bssc", "police", "csbc", "sipahi", "teacher").any { it in q }) {
            list.add(GroundedWebSource("BPSC Bihar Official Portal", "https://bpsc.bihar.gov.in/", "bpsc.bihar.gov.in", true))
            list.add(GroundedWebSource("BSSC Bihar Official Portal", "https://bssc.bihar.gov.in/", "bssc.bihar.gov.in", true))
            list.add(GroundedWebSource("CSBC Bihar Police Bharti", "https://csbc.bihar.gov.in/", "csbc.bihar.gov.in", true))
            list.add(GroundedWebSource("BTSC Bihar Official Portal", "https://btsc.bihar.gov.in/", "btsc.bihar.gov.in", true))
        }
        if (listOf("yojana", "योजना", "udyami", "उद्यमी", "student credit", "kyp", "7 nishchay", "निश्चय", "scheme").any { it in q }) {
            list.add(GroundedWebSource("Mukhyamantri Udyami Yojana", "https://udyami.bihar.gov.in/", "udyami.bihar.gov.in", true))
            list.add(GroundedWebSource("7 Nishchay Yuva Mission (SCC/KYP)", "https://www.7nishchay-yuvaupmission.bihar.gov.in/", "7nishchay-yuvaupmission.bihar.gov.in", true))
        }
        return list.distinctBy { it.url.lowercase() }
    }

    private fun buildCuratedBiharSearchFallback(cleaned: String): LiveBiharSearchResult {
        val q = cleaned.lowercase()
        val curated = curatedOfficialSourcesForQuery(cleaned).ifEmpty {
            listOf(
                GroundedWebSource("Tarapur Nagar Panchayat", "https://www.tarapurnagarpanchayat.in/", "tarapurnagarpanchayat.in", true),
                GroundedWebSource("Munger District NIC", "https://munger.nic.in/", "munger.nic.in", true),
                GroundedWebSource("Bihar Bhumi Portal", "https://biharbhumi.bihar.gov.in/", "biharbhumi.bihar.gov.in", true),
                GroundedWebSource("Bihar Bhu-Abhilekh", "https://bhuabhilekh.bihar.gov.in/bhu-lekh/", "bhuabhilekh.bihar.gov.in", true),
                GroundedWebSource("MedhaSoft Bihar Scholarship", "https://medhasoft.bihar.gov.in/", "medhasoft.bihar.gov.in", true),
                GroundedWebSource("Munger University", "https://mungeruniversity.ac.in/", "mungeruniversity.ac.in", true)
            )
        }
        val summary = when {
            listOf("bhumi", "भूमि", "jameen", "जमीन", "dakhil", "दाखिल", "khatiyan", "खतियान", "survey", "सर्वे", "parimarjan", "परिमार्जन", "naksha", "नक्शा", "lagan", "लगान").any { it in q } ->
                "Dakhil-Kharij, Jamabandi, LPC, e-Mapi, Khatiyan (Bhu-Abhilekh), Apna Khata RoR 2025, Bhu-Naksha, Bhu-Lagan, Parimarjan Plus व DLRS Special Land Survey के ताज़ा अपडेट्स के लिए नीचे दिए गए आधिकारिक बिहार भूमि पोर्टल्स खोलें।"
            listOf("tarapur", "तारापुर", "nagar panchayat", "नगर पंचायत", "munger.nic", "officer").any { it in q } ->
                "तारापुर नगर पंचायत (Ward 01–17) व मुंगेर जिला प्रशासन के आधिकारिक Notices, Holding Tax एवं Officer Updates के लिए नीचे दिए गए tarapurnagarpanchayat.in और munger.nic.in पोर्टल सीधे खोलें।"
            listOf("munger", "मुंगेर", "university", "विश्वविद्यालय", "exam", "परीक्षा", "result").any { it in q } ->
                "Munger University की नवीनतम Exam Form तिथि, Admit Card, Admission और Result अपडेट्स के लिए नीचे दिए गए आधिकारिक mungeruniversity.ac.in पोर्टल को सीधे खोलें। किसी भी अफवाह या प्राइवेट वेबसाइट पर भरोसा न करें।"
            listOf("scholarship", "छात्रवृत्ति", "medhasoft", "pms").any { it in q } ->
                "Bihar Post Matric Scholarship (BC/EBC/SC/ST) एवं MedhaSoft DBT Payment Status जांचने के लिए नीचे दिए गए आधिकारिक pmsonline.bihar.gov.in व medhasoft.bihar.gov.in पोर्टल खोलें। Aadhaar-Bank NPCI Seeding अवश्य जांच लें।"
            listOf("bharti", "भर्ती", "vacancy", "btsc", "bpsc", "bssc", "police", "csbc").any { it in q } ->
                "बिहार की ताज़ा सरकारी भर्तियों (BPSC, BSSC, CSBC Bihar Police एवं BTSC) के विज्ञापन, Admit Card और Last Date की पुष्टि के लिए नीचे दिए गए आधिकारिक .gov.in पोर्टल सीधे खोलें।"
            else ->
                "बिहार सरकार की नवीनतम योजनाओं (Udyami Yojana, Student Credit Card, KYP), Bihar Bhumi और तारापुर/मुंगेर अपडेट्स की सटीक जानकारी के लिए नीचे दिए गए सत्यापित आधिकारिक पोर्टल खोलें।"
        }
        return LiveBiharSearchResult(
            query = cleaned,
            hindiSummary = summary,
            sources = curated.take(6),
            searchQueries = emptyList(),
            usedLiveGoogleSearch = false
        )
    }

    private fun resolveLocalTarapurFallback(
        cleanedQuery: String,
        safeWard: String
    ): TarapurAiAssistantResult {
        val q = cleanedQuery.lowercase()

        fun hasAny(vararg keywords: String): Boolean = keywords.any { it in q }

        val deptId = when {
            hasAny("blood", "ब्लड", "खून", "donor", "डोनर", "rakt", "रक्त", "o+", "a+", "b+", "ab+") ->
                "urgent_blood_help"
            hasAny("hospital", "अस्पताल", "doctor", "डॉक्टर", "dawai", "दवाई", "medicine", "ambulance", "एम्बुलेंस", "health", "स्वास्थ्य", "102", "104", "bimari", "इलाज") ->
                "hospital"
            hasAny("bijli", "बिजली", "light kat", "power", "transformer", "ट्रांसफार्मर", "smart meter", "मीटर", "bill", "sbpdcl", "nbpdcl", "1912", "electric") ->
                "bijli_sbpdcl"
            hasAny("street light", "स्ट्रीट लाइट", "naala", "नाला", "nali", "नाली", "kachra", "कचरा", "garbage", "drain", "holding tax", "nagar panchayat", "नगर पंचायत", "water atm", "ward ") ->
                "nagar_panchayat"
            hasAny("mutation", "दाखिल", "खारिज", "dakhil", "parimarjan", "परिमार्जन", "jamabandi", "जमाबंदी", "jameen", "जमीन", "ज़मीन", "lagan", "लगान", "khatiyan", "खतियान", "bhumi", "भूमि", "amin", "dclr", "co ", "lpc", "survey") ->
                "jameen_co_dclr"
            hasAny("ration", "राशन", "dealer", "डीलर", "kotedar", "कोटेदार", "anaj", "अनाज", "epds", "pds", "1967") ->
                "ration_epds"
            hasAny("jati", "jaati", "जाति", "aay", "आय", "niwas", "निवास", "certificate", "प्रमाण", "rtps", "ews", "ncl", "caste", "income", "residence", "character", "birth", "death", "serviceonline") ->
                "rtps"
            hasAny("affidavit", "शपथ", "notary", "नोटरी", "magistrate", "shapat", "stamp") ->
                "affidavit_notary"
            hasAny("rti", "सूचना का अधिकार", "jaankari", "जानकारी", "155311") ->
                "rti_jaankari"
            hasAny("police", "पुलिस", "fir", "chori", "चोरी", "fight", "मारपीट", "threat", "धमकी", "cyber", "साइबर", "1930", "112", "181", "thana", "थाना", "sdpo") ->
                "sdpo_police"
            hasAny("school", "स्कूल", "teacher", "शिक्षक", "mdm", "मिड डे", "scholarship", "छात्रवृत्ति", "medhasoft", "मेधासॉफ्ट", "college", "shiksha", "शिक्षा") ->
                "school"
            hasAny("kisan", "किसान", "krishi", "कृषि", "diesel", "डीजल", "seed", "बीज", "subsidy", "अनुदान", "dbt", "pacs", "पैक्स", "pm kisan", "pm-kisan", "fasal", "फसल") ->
                "kisan_dbt"
            hasAny("awas", "आवास", "pension", "पेंशन", "mnrega", "मनरेगा", "mukhiya", "मुखिया", "gram panchayat", "ग्राम पंचायत", "sadak", "सड़क", "road", "nal jal", "नल जल", "bdo", "bpro") ->
                "bdo_bpro"
            else ->
                "pgro_sdm_dm"
        }

        val dept = findDepartment(deptId)
        val hindiAnswer = when (deptId) {
            "urgent_blood_help" ->
                "तारापुर में इमरजेंसी ब्लड डोनर के लिए नीचे लाल बटन से तुरंत फ्री (₹0) ब्लड रिक्वेस्ट पोस्ट करें। आवश्यकता होने पर स्वास्थ्य हेल्पलाइन 104 या एम्बुलेंस 102 पर कॉल करें।"
            "hospital" ->
                "तारापुर अनुमंडल अस्पताल से जुड़ी समस्या, डॉक्टर या दवाई की कमी के लिए स्वास्थ्य हेल्पलाइन 104 या फ्री एम्बुलेंस 102 पर कॉल करें। आप नीचे से SDM तारापुर को औपचारिक हिंदी शिकायत भी भेज सकते हैं।"
            "bijli_sbpdcl" ->
                "तारापुर में बिजली कटौती, ट्रांसफार्मर या स्मार्ट मीटर की समस्या के लिए तुरंत SBPDCL हेल्पलाइन 1912 पर कॉल करें। नीचे दिए पोर्टल लिंक से ऑनलाइन शिकायत दर्ज करें या PGRO तारापुर को आवेदन भेजें।"
            "nagar_panchayat" ->
                "$safeWard में स्ट्रीट लाइट, नाला, कचरा या पानी की समस्या के लिए तारापुर नगर पंचायत हेल्पलाइन +91 9401674074 पर संपर्क करें। आप नीचे दिए बटन से कार्यपालक पदाधिकारी को सीधे हिंदी शिकायत ईमेल कर सकते हैं।"
            "jameen_co_dclr" ->
                "दाखिल-खारिज (Mutation), परिमार्जन या जमाबंदी सुधार के लिए बिहार भूमि पोर्टल पर स्टेटस देखें और अंचलाधिकारी (CO) तारापुर 9031671394 पर संपर्क करें। नीचे से CO तारापुर को तैयार हिंदी आवेदन भी भेजें।"
            "ration_epds" ->
                "राशन कार्ड या डीलर द्वारा कम अनाज देने की शिकायत के लिए टोल-फ्री हेल्पलाइन 1967 पर कॉल करें। आप ePDS बिहार पोर्टल जांचें और नीचे से SDM तारापुर को औपचारिक शिकायत भेजें।"
            "rtps" ->
                "जाति, आय, निवास, NCL, EWS या अन्य प्रमाण-पत्र के लिए Service Online Bihar (RTPS) पोर्टल से ऑनलाइन आवेदन करें। सहायता के लिए प्रखंड कार्यालय तारापुर 9031071641 पर संपर्क करें।"
            "affidavit_notary" ->
                "तारापुर अनुमंडल कार्यालय (SDO Court) परिसर से नोटरी पब्लिक या कार्यपालक दंडाधिकारी (Executive Magistrate) द्वारा शपथ पत्र बनवाया जाता है। जानकारी के लिए SDO कार्यालय 9473191395 पर संपर्क करें।"
            "rti_jaankari" ->
                "बिहार के किसी भी सरकारी विभाग से जानकारी लेने के लिए JAANKARI पोर्टल पर ऑनलाइन RTI दाखिल करें। सहायता के लिए RTI हेल्पलाइन 155311 पर कॉल करें।"
            "sdpo_police" ->
                "आपातकालीन पुलिस सहायता के लिए तुरंत 112 डायल करें (साइबर फ्रॉड के लिए 1930, महिला हेल्पलाइन 181)। आप नीचे से SDPO तारापुर को औपचारिक शिकायत भी भेज सकते हैं।"
            "school" ->
                "सरकारी स्कूल, शिक्षक, मिड-डे मील या छात्रवृत्ति संबंधी समस्या के लिए बिहार सहयोग 1100 पर कॉल करें। आप नीचे से BDO तारापुर को हिंदी आवेदन भेज सकते हैं।"
            "kisan_dbt" ->
                "किसान पंजीकरण, डीजल/बीज अनुदान या PM-KISAN सहायता के लिए DBT Agriculture Bihar पोर्टल खोलें या किसान हेल्पलाइन 1800-180-1551 पर कॉल करें।"
            "bdo_bpro" ->
                "पीएम आवास, पेंशन, मनरेगा, ग्राम पंचायत सड़क या नल-जल से जुड़ी समस्या के लिए BDO तारापुर 9031071641 पर संपर्क करें। नीचे दिए बटन से सीधे हिंदी शिकायत आवेदन तैयार करें।"
            else ->
                "आपकी समस्या के त्वरित समाधान के लिए बिहार लोक शिकायत (60-दिन कानूनी निवारण) टोल-फ्री नंबर 1800-345-6284 पर कॉल करें। नीचे दिए बटन से PGRO तारापुर को औपचारिक हिंदी शिकायत भेजें।"
        }

        val subject = if (dept.isUrgentBlood) {
            ""
        } else {
            "${dept.displayTitleHindi} — ${cleanedQuery.take(48)}"
        }

        return TarapurAiAssistantResult(
            userQuery = cleanedQuery,
            department = dept,
            shortHindiAnswer = hindiAnswer,
            emailSubject = subject,
            hindiApplication = "",
            isFromCache = false
        )
    }
}
