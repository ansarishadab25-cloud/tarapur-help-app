package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object TarapurConstants {
    const val ADMIN_EMAIL = "ansarishadab25@gmail.com"
    const val LOCATION_TITLE = "Tarapur, Munger, Bihar, 813221"
    const val PIN_CODE = "813221"
    const val NAGAR_PANCHAYAT_POPULATION = "25,715"

    const val TASK_STATUS_PENDING = "pending"
    const val TASK_STATUS_APPROVED = "approved"
    const val TASK_STATUS_COMPLETED = "completed"

    const val APP_STATUS_APPLIED = "APPLIED"
    const val APP_STATUS_ACCEPTED = "ACCEPTED"
    const val APP_STATUS_COMPLETED = "COMPLETED"

    const val TARAPUR_DEFAULT_LAT = 25.1615
    const val TARAPUR_DEFAULT_LNG = 86.6522

    const val CATEGORY_QUICK_HELP = "Quick Help"
    const val CATEGORY_PICKUP_DELIVERY = "Pickup & Delivery"
    const val CATEGORY_REPAIR_TECH = "Repair & Tech"
    const val CATEGORY_URGENT_BLOOD = "Urgent Blood Needed"

    val CATEGORIES = listOf(
        CATEGORY_QUICK_HELP,
        CATEGORY_PICKUP_DELIVERY,
        CATEGORY_REPAIR_TECH,
        CATEGORY_URGENT_BLOOD
    )

    val BLOOD_GROUPS = listOf(
        "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"
    )

    val AREAS = listOf(
        "Ward 01: Ibrahimpur Uttari Tola, Ghazipur (इब्राहिमपुर उत्तरी टोला, गाजीपुर)",
        "Ward 02: Ibrahimpur Dakshini Tola, Ghazipur (इब्राहिमपुर दक्षिणी टोला, गाजीपुर)",
        "Ward 03: Bichla Mohalla, Ghazipur (बिचला मोहल्ला, गाजीपुर)",
        "Ward 04: Camp Mohalla, Ghazipur (कैम्प मोहल्ला, गाजीपुर)",
        "Ward 05: Vanshipur Fazliganj (वंशीपुर फजलीगंज)",
        "Ward 06: Purani Bazaar Dhobi Tola (पुरानी बाजार धोबी टोला)",
        "Ward 07: Urdupar (उर्दूपार)",
        "Ward 08: Sondiha (सोनडिहा)",
        "Ward 09: Kushwaha Colony Rajguru & Sondiha (कुशवाहा कॉलोनी राजगुरु एवं सोनडिहा)",
        "Ward 10: Rajguru, Ghazipur (राजगुरू, गाजीपुर)",
        "Ward 11: Keshri & Teli Tola, Purani Bazaar (केशरी व तेली टोला, पुरानी बाजार)",
        "Ward 12: Gogachak (गोगाचक)",
        "Ward 13: Das Tola & Gurilam Tola, Purani Bazaar (दास टोला व गुरिलम टोला, पुरानी बाजार)",
        "Ward 14: Gandhinagar & Kumhar Tola, Tarapur (गाँधीनगर व कुम्हार टोला, तारापुर)",
        "Ward 15: Dhauni (धौनी)",
        "Ward 16: Loharsari & Gohanganj Bhagat Tola (लोहरसारी व गोहनगंज भगत टोला)",
        "Ward 17: Mohanganj Parwana Tola (मोहनगंज पारवाना टोला)",
        "Rural / Gram Panchayat (Tarapur Block Villages)"
    )

    fun shortAreaLabel(fullArea: String): String {
        return when {
            fullArea.startsWith("Ward ") -> fullArea.substringBefore(":").trim()
            fullArea.startsWith("Rural") -> "Rural / GP"
            else -> fullArea.substringBefore("(").trim()
        }
    }

    fun compactAreaTitle(fullArea: String): String {
        return fullArea.substringBefore(" (").trim()
    }

    val QUICK_BUDGETS = listOf(250, 500, 750, 1000)

    val KYC_ID_TYPES = listOf(
        "Aadhaar Card",
        "Voter ID",
        "PAN Card"
    )

    val KYC_VERIFICATION_METHODS = listOf(
        "Manual ID",
        "DigiLocker",
        "Aadhaar eSign",
        "DigiLocker + Aadhaar eSign"
    )

    const val DIGILOCKER_PORTAL_URL = "https://www.digilocker.gov.in/"
    const val UIDAI_MYAADHAAR_URL = "https://myaadhaar.uidai.gov.in/"
    const val AADHAAR_ESIGN_PORTAL_URL = "https://esign.cdac.in/"

    const val VERIFY_NOT_STARTED = "NOT_STARTED"
    const val VERIFY_INITIATED = "INITIATED"
    const val VERIFY_SUBMITTED = "SUBMITTED"
    const val VERIFY_VERIFIED = "VERIFIED"

    val VERIFICATION_STEP_STATUSES = listOf(
        VERIFY_NOT_STARTED,
        VERIFY_INITIATED,
        VERIFY_SUBMITTED,
        VERIFY_VERIFIED
    )

    fun verificationStatusLabel(status: String?): String = when (status) {
        VERIFY_VERIFIED -> "सत्यापित ✓"
        VERIFY_SUBMITTED -> "जाँच में"
        VERIFY_INITIATED -> "शुरू हुआ"
        else -> "बाकी है"
    }

    /**
     * Safely strips an Indian "91" country code prefix ONLY when the value has
     * more than 10 digits (e.g., "919876543210" -> "9876543210"), preserving valid
     * 10-digit mobile numbers that start with "91" (e.g., "9123456789").
     */
    fun stripCountryCode91(raw: String?): String {
        val digits = raw.orEmpty().filter { it.isDigit() }
        return if (digits.length > 10 && digits.startsWith("91")) {
            digits.removePrefix("91").take(10)
        } else {
            digits.take(12)
        }
    }

    fun maskPanForPoster(pan: String?): String {
        val clean = pan?.trim()?.uppercase().orEmpty()
        return if (clean.length == 10) {
            "${clean.take(3)}••••${clean.takeLast(2)}"
        } else {
            ""
        }
    }

    fun maskVoterIdForPoster(voterId: String?): String {
        val clean = voterId?.trim()?.uppercase().orEmpty()
        return if (clean.length >= 6) {
            "••••${clean.takeLast(4)}"
        } else {
            ""
        }
    }

    fun buildMaskedKycSummary(profile: UserProfile?): String {
        if (profile == null) return ""
        val parts = mutableListOf<String>()
        val aadhaar4 = profile.kycAadhaarLast4?.takeIf { it.length == 4 }
            ?: if (profile.kycIdType == "Aadhaar Card" && profile.kycIdLast4?.length == 4) profile.kycIdLast4 else null
        if (!aadhaar4.isNullOrBlank()) {
            parts.add("Aadhaar ••••$aadhaar4")
        }
        val maskedPan = maskPanForPoster(profile.kycPanNumber)
        if (maskedPan.isNotBlank()) {
            parts.add("PAN $maskedPan")
        } else if (profile.kycIdType == "PAN Card" && !profile.kycIdLast4.isNullOrBlank()) {
            parts.add("PAN ••••${profile.kycIdLast4}")
        }
        val maskedVoter = maskVoterIdForPoster(profile.kycVoterIdNumber)
        if (maskedVoter.isNotBlank()) {
            parts.add("Voter ID $maskedVoter")
        } else if (profile.kycIdType == "Voter ID" && !profile.kycIdLast4.isNullOrBlank()) {
            parts.add("Voter ID ••••${profile.kycIdLast4}")
        }
        if (parts.isEmpty() && !profile.kycIdType.isNullOrBlank() && !profile.kycIdLast4.isNullOrBlank()) {
            parts.add("${profile.kycIdType} ••••${profile.kycIdLast4}")
        }
        return parts.joinToString(" • ").take(240)
    }

    val SARKARI_DEPARTMENTS = listOf(
        "Tarapur Nagar Panchayat (17 Wards)",
        "Block Office (BDO) Tarapur",
        "Circle Office (CO) Tarapur",
        "SDO / SDM Office Tarapur",
        "Electricity Supply (NBPDCL)",
        "Water Supply & Sanitation",
        "Health Centre / Referral Hospital"
    )

    val SAFETY_TIPS = listOf(
        "Always check helper profile & KYC badge before confirming.",
        "Prefer meeting at public landmarks like Shahid Chowk or Purani Bazaar.",
        "Confirm final budget and timeline clearly on WhatsApp before work begins.",
        "Never share UPI PIN, OTP, or sensitive bank details with anyone."
    )

    // Pre-seeded realistic Tarapur demo opportunities using official Tarapur Nagar Panchayat wards
    val DEMO_TARAPUR_TASKS = listOf(
        HelpTask(
            id = "demo_tarapur_blood_1",
            userId = "demo_resident_blood",
            posterName = "Vikash Kumar Jha",
            title = "Urgent O+ Blood Donor Needed (1 Unit)",
            description = "Patient admitted in emergency maternity ward at Anumandal Hospital Tarapur needs 1 unit O+ blood urgently. Free voluntary help — please call or WhatsApp immediately.",
            category = CATEGORY_URGENT_BLOOD,
            budgetInr = 0L,
            whatsappNumber = "919800007788",
            endDate = "Urgent • Today",
            area = AREAS[13], // Ward 14: Gandhinagar & Kumhar Tola, Tarapur
            status = TASK_STATUS_APPROVED,
            bloodGroup = "O+",
            hospitalName = "Anumandal Hospital Tarapur",
            demoItem = true
        ),
        HelpTask(
            id = "demo_tarapur_1",
            userId = "demo_resident_1",
            posterName = "Rajeshwar Prasad",
            title = "Urgent Medicine Pickup from Purani Bazaar",
            description = "Need someone to pick up prescription medicines from Maa Durga Medical near Purani Bazaar and deliver to Camp Mohalla, Ghazipur (Ward 04).",
            category = CATEGORY_PICKUP_DELIVERY,
            budgetInr = 250L,
            whatsappNumber = "919800001122",
            endDate = "Today, 7:00 PM",
            area = AREAS[5], // Ward 06: Purani Bazaar Dhobi Tola
            status = TASK_STATUS_APPROVED,
            demoItem = true
        ),
        HelpTask(
            id = "demo_tarapur_2",
            userId = "demo_resident_2",
            posterName = "Sunita Devi",
            title = "Inverter & Ceiling Fan Wiring Check",
            description = "Inverter backup line is tripping in one room near Gandhinagar & Kumhar Tola. Need a reliable local electrician for quick inspection and fix.",
            category = CATEGORY_REPAIR_TECH,
            budgetInr = 500L,
            whatsappNumber = "919800002233",
            endDate = "Tomorrow",
            area = AREAS[13], // Ward 14: Gandhinagar & Kumhar Tola, Tarapur
            status = TASK_STATUS_APPROVED,
            demoItem = true
        ),
        HelpTask(
            id = "demo_tarapur_3",
            userId = "demo_resident_3",
            posterName = "Amit Kumar Mandal",
            title = "Help Shifting 2 Gas Cylinders & Grocery Sacks",
            description = "Need 1 helper for 45 minutes to help load and move household groceries and 2 LPG cylinders to first floor in Tarapur Block village.",
            category = CATEGORY_QUICK_HELP,
            budgetInr = 350L,
            whatsappNumber = "919800003344",
            endDate = "Within 2 Days",
            area = AREAS[17], // Rural / Gram Panchayat (Tarapur Block Villages)
            status = TASK_STATUS_APPROVED,
            demoItem = true
        ),
        HelpTask(
            id = "demo_tarapur_4",
            userId = "demo_resident_4",
            posterName = "Farhan Alam",
            title = "Wi-Fi Router & Printer Setup for Shop",
            description = "Need tech help configuring a broadband router and connecting a thermal receipt printer at my shop near Urdupar (Ward 07).",
            category = CATEGORY_REPAIR_TECH,
            budgetInr = 750L,
            whatsappNumber = "919800004455",
            endDate = "Tomorrow",
            area = AREAS[6], // Ward 07: Urdupar
            status = TASK_STATUS_APPROVED,
            demoItem = true
        ),
        HelpTask(
            id = "demo_tarapur_5",
            userId = "demo_resident_5",
            posterName = "Priya Kumari",
            title = "Document Photocopy & Submission Assist",
            description = "Need someone with a bike to collect attested photocopies from Gogachak (Ward 12) and drop them near Ghazipur.",
            category = CATEGORY_PICKUP_DELIVERY,
            budgetInr = 300L,
            whatsappNumber = "919800005566",
            endDate = "Within 3 Days",
            area = AREAS[11], // Ward 12: Gogachak
            status = TASK_STATUS_APPROVED,
            demoItem = true
        )
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val preferredArea: String = TarapurConstants.AREAS.first(),
    val whatsappNumber: String = "",
    val kycStatus: String = "UNVERIFIED",
    val kycFullName: String? = null,
    val kycIdType: String? = null,
    val kycIdLast4: String? = null,
    val kycAadhaarLast4: String? = null,
    val kycPanNumber: String? = null,
    val kycVoterIdNumber: String? = null,
    val kycVerificationMethod: String? = null,
    val kycDigiLockerRef: String? = null,
    val kycAadhaarEsignRef: String? = null,
    val kycFullAddress: String? = null,
    val kycPrimarySkill: String? = null,
    val kycArea: String? = null,
    val kycDocAttached: Boolean = false,
    val panDocUploaded: Boolean = false,
    val aadhaarDocUploaded: Boolean = false,
    val voterIdDocUploaded: Boolean = false,
    val digiLockerStatus: String = TarapurConstants.VERIFY_NOT_STARTED,
    val aadhaarEsignStatus: String = TarapurConstants.VERIFY_NOT_STARTED,
    val blocked: Boolean = false,
    val availableVolunteer: Boolean = false,
    val favoritePortalIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HelpTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val posterName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = TarapurConstants.CATEGORY_QUICK_HELP,
    val budgetInr: Long = 250L,
    val whatsappNumber: String = "",
    val endDate: String = "",
    val area: String = TarapurConstants.AREAS.first(),
    val status: String = TarapurConstants.TASK_STATUS_PENDING,
    val bloodGroup: String = "",
    val hospitalName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @get:Exclude val demoItem: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class HelperApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val helperName: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val taskCategory: String = TarapurConstants.CATEGORY_QUICK_HELP,
    val taskArea: String = TarapurConstants.AREAS.first(),
    val budgetInr: Long = 250L,
    val posterUserId: String = "",
    val posterName: String = "",
    val posterWhatsapp: String = "",
    val helperMessage: String = "",
    val helperPhone: String = "",
    val helperKycStatus: String = "UNVERIFIED",
    val helperArea: String = "",
    val helperKycSummary: String = "",
    val helperVerificationMethod: String = "",
    val helperDigiLockerStatus: String = TarapurConstants.VERIFY_NOT_STARTED,
    val helperAadhaarEsignStatus: String = TarapurConstants.VERIFY_NOT_STARTED,
    val helperSkill: String = "",
    val status: String = TarapurConstants.APP_STATUS_APPLIED,
    val helperLat: Double? = null,
    val helperLng: Double? = null,
    val creatorLat: Double? = null,
    val creatorLng: Double? = null,
    @ServerTimestamp val locationUpdatedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CivicComplaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val citizenName: String = "",
    val citizenMobile: String = "",
    val title: String = "",
    val department: String = "",
    val area: String = TarapurConstants.AREAS.first(),
    val details: String = "",
    val officerEmail: String? = null,
    val portalUrl: String? = null,
    val status: String = "DRAFT",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportUpiSettings(
    val enabled: Boolean = true,
    val deepLinkUpiId: String = DEFAULT_DEEP_LINK_UPI_ID,
    val copyUpiId: String = DEFAULT_COPY_UPI_ID,
    val receiverName: String = DEFAULT_RECEIVER_NAME,
    val customQrBase64: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_DEEP_LINK_UPI_ID = "BHARATPE.0104652875@indus"
        const val DEFAULT_COPY_UPI_ID = "9768886886@ptyes"
        const val DEFAULT_RECEIVER_NAME = "MOHAMMAD SHADAB AFTAB ANSARI"
        const val SUPPORT_VOLUNTARY_NOTE =
            "Yeh app Tarapur ke logon ke liye bilkul free hai. Agar aapko isse madad mili ho, to aap apni marzi se server aur seva chalane me chhota sa sahyog kar sakte hain."
    }
}

object BiharNoticeCategory {
    const val SCHOLARSHIP = "Scholarship"
    const val MUNGER_UNIVERSITY = "Munger University"
    const val SARKARI_BHARTI = "Sarkari Bharti"
    const val SARKARI_YOJANA = "Sarkari Yojana"
    const val TARAPUR_LOCAL = "Tarapur Local"

    val ALL_CATEGORIES = listOf(
        SCHOLARSHIP,
        MUNGER_UNIVERSITY,
        SARKARI_BHARTI,
        SARKARI_YOJANA,
        TARAPUR_LOCAL
    )

    val OFFICIAL_URL_REGEX = Regex("^https://[a-zA-Z0-9.-]+\\.(gov\\.in|ac\\.in|nic\\.in)(/.*)?$")
}

@Keep
@IgnoreExtraProperties
data class BiharNoticeAlert(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val category: String = BiharNoticeCategory.SCHOLARSHIP,
    val deadlineText: String = "",
    val officialUrl: String = "",
    val urgent: Boolean = false,
    val pinned: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object ForumConstants {
    const val CATEGORY_MEDICAL = "Medical"
    const val CATEGORY_ERRANDS = "Errands"
    const val CATEGORY_LOST_FOUND = "Lost & Found"
    const val CATEGORY_ELDERLY_CARE = "Elderly Care"
    const val CATEGORY_DOCUMENTS = "Documents"
    const val CATEGORY_GENERAL_HELP = "General Help"

    // Legacy category aliases kept for backward-compatibility with existing Firestore docs
    const val CATEGORY_MEDICINE = CATEGORY_MEDICAL
    const val CATEGORY_DOC_PICKUP = CATEGORY_DOCUMENTS

    val CATEGORIES = listOf(
        CATEGORY_MEDICAL,
        CATEGORY_ERRANDS,
        CATEGORY_LOST_FOUND,
        CATEGORY_ELDERLY_CARE,
        CATEGORY_DOCUMENTS,
        CATEGORY_GENERAL_HELP
    )

    val ALLOWED_CATEGORIES = CATEGORIES + listOf("Medicine Delivery", "Document & Pickup")

    const val STATUS_PENDING = "Pending"
    const val STATUS_IN_PROGRESS = "In Progress"
    const val STATUS_COMPLETED = "Completed"

    // Legacy status aliases
    const val STATUS_OPEN = "OPEN"
    const val STATUS_RESOLVED = "RESOLVED"

    val POST_STATUSES = listOf(
        STATUS_PENDING,
        STATUS_IN_PROGRESS,
        STATUS_COMPLETED
    )

    fun isTerminalPostStatus(status: String): Boolean {
        return status == STATUS_COMPLETED || status == STATUS_RESOLVED
    }

    fun normalizedPostStatus(status: String): String = when (status) {
        STATUS_OPEN, STATUS_PENDING -> STATUS_PENDING
        "IN_PROGRESS", STATUS_IN_PROGRESS -> STATUS_IN_PROGRESS
        STATUS_RESOLVED, STATUS_COMPLETED -> STATUS_COMPLETED
        else -> STATUS_PENDING
    }

    fun normalizedCategory(category: String): String = when (category) {
        "Medicine Delivery" -> CATEGORY_MEDICAL
        "Document & Pickup" -> CATEGORY_DOCUMENTS
        else -> category
    }

    const val VISIBILITY_VERIFIED_RESIDENTS = "VERIFIED_RESIDENTS"

    const val REPLY_PENDING = "PENDING"
    const val REPLY_ACCEPTED = "ACCEPTED"
    const val REPLY_DECLINED = "DECLINED"
    const val REPLY_COMPLETED = "COMPLETED"
}

@Keep
@IgnoreExtraProperties
data class ForumPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorKycStatus: String = "UNVERIFIED",
    val title: String = "",
    val description: String = "",
    val category: String = ForumConstants.CATEGORY_MEDICAL,
    val area: String = TarapurConstants.AREAS.first(),
    val urgent: Boolean = false,
    val status: String = ForumConstants.STATUS_PENDING,
    val visibility: String = ForumConstants.VISIBILITY_VERIFIED_RESIDENTS,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumReply(
    @DocumentId val id: String = "",
    val postId: String = "",
    val postTitle: String = "",
    val postAuthorId: String = "",
    val volunteerId: String = "",
    val volunteerName: String = "",
    val volunteerArea: String = "",
    val volunteerKycStatus: String = "UNVERIFIED",
    val message: String = "",
    val privateContactNote: String = "",
    val authorResponse: String = "",
    val status: String = ForumConstants.REPLY_PENDING,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val postAuthorId: String = "",
    val volunteerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumVolunteer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val area: String = TarapurConstants.AREAS.first(),
    val kycStatus: String = "UNVERIFIED",
    val available: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)



