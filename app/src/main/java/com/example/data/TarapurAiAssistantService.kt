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
    val hindiApplication: String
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

class TarapurAiAssistantService {

    companion object {
        private const val TAG = "TarapurAiAssistant"
        private const val MODEL_NAME = "gemini-3.8-flash"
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

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "departmentId" to Schema.enumeration(
                values = DEPARTMENTS.map { it.id },
                description = "Exact ID of the single best matching Tarapur/Munger department from the 14 verified departments"
            ),
            "shortHindiAnswer" to Schema.string(
                description = "Crisp, practical 2 to 3 line answer in simple Hindi/Hinglish telling the citizen exactly what to do next, which Tarapur office/portal/helpline handles it, and key documents if relevant"
            ),
            "emailSubject" to Schema.string(
                description = "Concise formal Hindi email subject line for the complaint/application (empty string only if urgent_blood_help)"
            ),
            "hindiApplication" to Schema.string(
                description = "Complete, polite, ready-to-send formal Hindi government application in Devanagari script addressed to the matched officer with सेवा में, दिनांक, विषय, महाशय, clear problem body, and closing with भवदीय/भवदीया, Name, Ward, Mobile, तारापुर, मुंगेर (813221). Empty string only if urgent_blood_help."
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                temperature = 0.25f
                responseMimeType = "application/json"
                responseSchema = this@TarapurAiAssistantService.responseSchema
            },
            systemInstruction = content {
                text(
                    """
                    You are "AI तारापुर सहायक", a helpful, accurate Citizen Guide & Complaint Assistant for Tarapur, Munger, Bihar (PIN 813221).
                    Citizens speak or type in Hindi, Hinglish, or English about any civic, government, hospital, school, electricity (SBPDCL), ration (ePDS), farmer (DBT), land (CO/DCLR/Bihar Bhumi), RTPS certificate, affidavit/notary, RTI, police, or urgent blood need.
                    Your task:
                    1. Pick the exact best matching departmentId from the 14 verified options.
                    2. Write a crisp 2-3 line shortHindiAnswer in simple, warm, easy-to-understand Hindi/Hinglish (practical steps, no jargon, accurate Tarapur facts).
                    3. Unless departmentId is urgent_blood_help, also draft a clean formal emailSubject and a complete ready-to-send Devanagari Hindi government application addressed to that department's verified Tarapur/Munger officer.
                    Never invent fake phone numbers, fake websites, or fake case IDs.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun askAssistant(
        query: String,
        applicantName: String,
        mobileNumber: String,
        wardOrVillage: String
    ): Result<TarapurAiAssistantResult> {
        val cleanedQuery = query.trim()
        if (cleanedQuery.length < 3) {
            return Result.failure(IllegalArgumentException("Kripya apni samasya ya sawal bolkar ya likhkar batayein."))
        }

        val today = SarkariSevaData.todayFormatted()
        val safeName = applicantName.trim().ifBlank { "[आपका नाम]" }
        val safeMobile = mobileNumber.trim().ifBlank { "[मोबाइल नंबर]" }
        val safeWard = wardOrVillage.trim().ifBlank { "[वार्ड / ग्राम / मोहल्ला]" }

        val catalog = DEPARTMENTS.joinToString("\n") { dept ->
            "- departmentId=\"${dept.id}\" | ${dept.displayTitleHindi} | Helpline: ${dept.helplineNumber} | Officer: ${dept.officerDesignationHindi ?: "Voluntary Community Help"} (${dept.officerEmail ?: "None"}) | Covers: ${dept.routingDescription}"
        }

        val prompt = """
            Citizen Question / Problem:
            - Query: $cleanedQuery
            - Citizen Name: $safeName
            - Mobile: $safeMobile
            - Ward / Village: $safeWard
            - Today's Date: $today

            Verified 14 Tarapur / Munger Departments (pick exact departmentId):
            $catalog

            Additional Verified Local Knowledge:
            - Notary Affidavit: Name/spelling correction, school/college gap, rent agreement, general declaration -> Authorized Notary Public at Tarapur SDO/Block campus.
            - Executive / 1st Class Magistrate Affidavit (SDO Court Tarapur): Delayed birth/death (>1 year), major govt record error, or when dept specifically requires Executive Magistrate.
            - Affidavit documents: Aadhaar Card, 2 passport photos, supporting proof (hospital slip / marksheet / kewala / ration card).
            - SBPDCL Tarapur Electricity: Toll-Free 1912 / 18002022813, WhatsApp +91-9031683592, Missed Call +91-9953101311, SMS "No Power <Account ID>" to 5667700.
            - Bihar RTI (JAANKARI): jaankari.bihar.gov.in, Apply Line 155311, Enquiry 155310 (Mon-Sat 10 AM - 6 PM).
            - Urgent Blood Help: Citizens can post a ₹0 Free Voluntary Blood Donor Request in Local Help with Blood Group & Hospital Name.
            - Grievance Escalation Rule: Route all Tarapur & Bihar local/state matters strictly to Bihar grievance portals (lokshikayat.bihar.gov.in / 1800-345-6284, sahyog.bihar.gov.in / 1100, biharbhumi.bihar.gov.in) and official Tarapur officer phone numbers & emails. Recommend CPGRAMS (pgportal.gov.in) ONLY for major/central-level grievances (Central Ministries, Bank, Post Office, Railway, Telecom).

            Return strict JSON matching the schema. Keep shortHindiAnswer strictly 2-3 clear lines.
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val rawText = response.text?.trim().orEmpty()
            if (rawText.isBlank()) {
                return Result.failure(IllegalStateException("AI सहायक से जवाब नहीं मिला। कृपया दोबारा कोशिश करें।"))
            }

            val json = JSONObject(rawText)
            val departmentId = json.optString("departmentId", "pgro_sdm_dm")
            val department = findDepartment(departmentId)
            val shortAnswer = json.optString("shortHindiAnswer", "").trim()
                .ifBlank { "${department.displayTitleHindi} इस सेवा/समस्या के लिए सही विभाग है। नीचे दिए गए बटन से कॉल, पोर्टल या शिकायत शुरू करें।" }
            val emailSubject = json.optString("emailSubject", "").trim()
            val hindiApplication = json.optString("hindiApplication", "").trim()

            Result.success(
                TarapurAiAssistantResult(
                    userQuery = cleanedQuery,
                    department = department,
                    shortHindiAnswer = shortAnswer,
                    emailSubject = emailSubject,
                    hindiApplication = hindiApplication
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Tarapur Sahayak timed out", e)
            Result.failure(Exception("AI जवाब में ज्यादा समय लग गया। इंटरनेट चेक करके दोबारा प्रयास करें।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Tarapur Sahayak failed", e)
            Result.failure(
                Exception(
                    e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "AI सहायक अभी जवाब नहीं दे सका। कृपया दोबारा कोशिश करें।"
                )
            )
        }
    }
}
