package com.example.data

data class FavoriteGovPortal(
    val id: String,
    val title: String,
    val hindiSubtitle: String,
    val category: String,
    val url: String,
    val domain: String
)

object FavoritePortalCatalog {

    val CATEGORIES = listOf(
        "All",
        "Land & RTPS",
        "Tarapur Local",
        "Ration & Welfare",
        "Education",
        "ID & Utility"
    )

    val ALL_PORTALS: List<FavoriteGovPortal> = listOf(
        FavoriteGovPortal(
            id = "rtps_bihar",
            title = "RTPS Bihar (Service Plus)",
            hindiSubtitle = "जाति, आय, निवास, NCL, EWS व राशन कार्ड",
            category = "Land & RTPS",
            url = "https://serviceonline.bihar.gov.in/",
            domain = "serviceonline.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "bihar_bhumi",
            title = "Bihar Bhumi Portal",
            hindiSubtitle = "दाखिल-खारिज (Mutation), जमाबंदी, परिमार्जन प्लस",
            category = "Land & RTPS",
            url = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
            domain = "biharbhumi.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "bhu_abhilekh",
            title = "Bhu-Abhilekh Bihar",
            hindiSubtitle = "खतियान, नक्शा और रजिस्टर-2 की प्रमाणित प्रति",
            category = "Land & RTPS",
            url = "https://bhuabhilekh.bihar.gov.in/",
            domain = "bhuabhilekh.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "bhu_lagan",
            title = "Bhu-Lagan Online Tax",
            hindiSubtitle = "ऑनलाइन जमीन की रसीद (लगान) कटवाएं",
            category = "Land & RTPS",
            url = "https://www.bhulagan.bihar.gov.in/",
            domain = "bhulagan.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "tarapur_np",
            title = "Tarapur Nagar Panchayat",
            hindiSubtitle = "17 वार्ड होल्डिंग टैक्स, नल-जल व नगर शिकायत",
            category = "Tarapur Local",
            url = "https://tarapurnagarpanchayat.in/",
            domain = "tarapurnagarpanchayat.in"
        ),
        FavoriteGovPortal(
            id = "munger_nic",
            title = "Munger District (NIC)",
            hindiSubtitle = "मुंगेर व तारापुर अधिकारी सूची और ताज़ा नोटिस",
            category = "Tarapur Local",
            url = "https://munger.nic.in/",
            domain = "munger.nic.in"
        ),
        FavoriteGovPortal(
            id = "lok_shikayat",
            title = "Bihar Lok Shikayat",
            hindiSubtitle = "PGRO तारापुर / मुंगेर 60 दिन में सुनवाई अधिकार",
            category = "Tarapur Local",
            url = "https://lokshikayat.bihar.gov.in/",
            domain = "lokshikayat.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "bihar_sahyog",
            title = "Bihar Sahyog (CM Helpline)",
            hindiSubtitle = "मुख्यमंत्री जनता दरबार एवं जन शिकायत पोर्टल",
            category = "Tarapur Local",
            url = "https://sahyog.bihar.gov.in/",
            domain = "sahyog.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "epds_ration",
            title = "EPDS Bihar Ration Card",
            hindiSubtitle = "राशन कार्ड सूची, डीलर और राशन विवरण देखें",
            category = "Ration & Welfare",
            url = "https://epds.bihar.gov.in/",
            domain = "epds.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "sspmis_pension",
            title = "SSPMIS & e-Labharthi Pension",
            hindiSubtitle = "वृद्धा, विधवा व दिव्यांग पेंशन स्टेटस और KYC",
            category = "Ration & Welfare",
            url = "https://sspmis.bihar.gov.in/",
            domain = "sspmis.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "pm_kisan",
            title = "PM Kisan Samman Nidhi",
            hindiSubtitle = "किसान सम्मान निधि किस्त, स्टेटस और e-KYC",
            category = "Ration & Welfare",
            url = "https://pmkisan.gov.in/",
            domain = "pmkisan.gov.in"
        ),
        FavoriteGovPortal(
            id = "dbt_agriculture",
            title = "Bihar Krishi DBT",
            hindiSubtitle = "किसान पंजीकरण, बीज व डीजल अनुदान",
            category = "Ration & Welfare",
            url = "https://dbtagriculture.bihar.gov.in/",
            domain = "dbtagriculture.bihar.gov.in"
        ),
        FavoriteGovPortal(
            id = "munger_univ",
            title = "Munger University Portal",
            hindiSubtitle = "UMIS लॉगिन, परीक्षा परिणाम, एडमिट कार्ड व नोटिस",
            category = "Education",
            url = "https://www.mungeruniversity.ac.in/",
            domain = "mungeruniversity.ac.in"
        ),
        FavoriteGovPortal(
            id = "pms_scholarship",
            title = "Bihar PMS Scholarship",
            hindiSubtitle = "पोस्ट मैट्रिक छात्रवृत्ति (BC/EBC/SC/ST)",
            category = "Education",
            url = "https://pmsonline.bih.nic.in/",
            domain = "pmsonline.bih.nic.in"
        ),
        FavoriteGovPortal(
            id = "medhasoft_bihar",
            title = "MedhaSoft Bihar",
            hindiSubtitle = "कन्या उत्थान, मैट्रिक/इंटर प्रोत्साहन राशि",
            category = "Education",
            url = "https://medhasoft.bih.nic.in/",
            domain = "medhasoft.bih.nic.in"
        ),
        FavoriteGovPortal(
            id = "sbpdcl_bijli",
            title = "SBPDCL Bijli Bill Pay",
            hindiSubtitle = "स्मार्ट मीटर रिचार्ज व बिजली बिल भुगतान",
            category = "ID & Utility",
            url = "https://www.sbpdcl.co.in/",
            domain = "sbpdcl.co.in"
        ),
        FavoriteGovPortal(
            id = "uidai_aadhaar",
            title = "myAadhaar (UIDAI)",
            hindiSubtitle = "ई-आधार डाउनलोड, पता अपडेट व DBT लिंकिंग",
            category = "ID & Utility",
            url = "https://myaadhaar.uidai.gov.in/",
            domain = "myaadhaar.uidai.gov.in"
        ),
        FavoriteGovPortal(
            id = "voters_eci",
            title = "Voter Services (ECI)",
            hindiSubtitle = "नया वोटर कार्ड (Form 6), सुधार व e-EPIC",
            category = "ID & Utility",
            url = "https://voters.eci.gov.in/",
            domain = "voters.eci.gov.in"
        ),
        FavoriteGovPortal(
            id = "parivahan_seva",
            title = "Parivahan (DL / RC / Challan)",
            hindiSubtitle = "ड्राइविंग लाइसेंस, वाहन RC और ई-चालान",
            category = "ID & Utility",
            url = "https://parivahan.gov.in/",
            domain = "parivahan.gov.in"
        ),
        FavoriteGovPortal(
            id = "digilocker",
            title = "DigiLocker India",
            hindiSubtitle = "डिजिटल प्रमाण-पत्र सुरक्षित रखें और वेरिफाई करें",
            category = "ID & Utility",
            url = "https://www.digilocker.gov.in/",
            domain = "digilocker.gov.in"
        )
    )

    val DEFAULT_SUGGESTED_IDS = listOf("rtps_bihar", "bihar_bhumi", "tarapur_np", "lok_shikayat")

    private val byId: Map<String, FavoriteGovPortal> = ALL_PORTALS.associateBy { it.id }

    fun findById(id: String): FavoriteGovPortal? = byId[id]

    fun resolvePortals(ids: List<String>): List<FavoriteGovPortal> {
        return ids.mapNotNull { byId[it] }.distinctBy { it.id }
    }
}

data class SevaScoreBreakdown(
    val completedHelpsCount: Int = 0,
    val activeAcceptedHelpsCount: Int = 0,
    val helperOffersCount: Int = 0,
    val postedTasksCount: Int = 0,
    val forumHelpsCount: Int = 0,
    val civicShikayateinCount: Int = 0,
    val kycBonusPoints: Int = 0,
    val volunteerBonusPoints: Int = 0,
    val favoritePortalsBonusPoints: Int = 0
)

data class SevaScoreSummary(
    val totalScore: Int = 0,
    val tierTitle: String = "Tarapur Naya Sathi",
    val tierHindiSubtitle: String = "तारापुर सेवा शुरुआत",
    val nextTierTitle: String? = "Tarapur Sahayak",
    val nextTierTarget: Int = 50,
    val progressFraction: Float = 0f,
    val breakdown: SevaScoreBreakdown = SevaScoreBreakdown()
)

object SevaScoreCalculator {

    fun calculate(
        profile: UserProfile?,
        myApplications: List<HelperApplication>,
        myPostedTasks: List<HelpTask>,
        myComplaints: List<CivicComplaint>,
        myForumReplies: List<ForumReply>,
        myForumPosts: List<ForumPost>
    ): SevaScoreSummary {
        val completedHelps = myApplications.count { it.status == TarapurConstants.APP_STATUS_COMPLETED }
        val acceptedHelps = myApplications.count { it.status == TarapurConstants.APP_STATUS_ACCEPTED }
        val appliedHelps = myApplications.count { it.status == TarapurConstants.APP_STATUS_APPLIED }

        val bloodTasksPosted = myPostedTasks.count { it.category == TarapurConstants.CATEGORY_URGENT_BLOOD }
        val regularTasksPosted = myPostedTasks.size - bloodTasksPosted
        val completedPostedTasks = myPostedTasks.count { it.status == TarapurConstants.TASK_STATUS_COMPLETED }

        val forumHelpReplies = myForumReplies.size
        val forumCompletedOrAcceptedReplies = myForumReplies.count {
            it.status == ForumConstants.REPLY_ACCEPTED || it.status == ForumConstants.REPLY_COMPLETED
        }
        val forumPostsCount = myForumPosts.size

        val kycBonus = when (profile?.kycStatus) {
            "VERIFIED" -> 40
            "SUBMITTED" -> 15
            else -> 0
        }
        val volunteerBonus = if (profile?.availableVolunteer == true) 15 else 0
        val portalBonus = if (!profile?.favoritePortalIds.isNullOrEmpty()) 5 else 0

        val total = (completedHelps * 50) +
            (acceptedHelps * 25) +
            (appliedHelps * 10) +
            (regularTasksPosted * 15) +
            (bloodTasksPosted * 25) +
            (completedPostedTasks * 10) +
            (forumHelpReplies * 20) +
            (forumCompletedOrAcceptedReplies * 15) +
            (forumPostsCount * 10) +
            (myComplaints.size * 15) +
            kycBonus +
            volunteerBonus +
            portalBonus

        val (tierTitle, tierHindi, currentFloor, nextTitle, nextTarget) = when {
            total >= 600 -> TierMeta("Tarapur Gaurav", "तारापुर गौरव सम्मान", 600, null, 600)
            total >= 300 -> TierMeta("Tarapur Seva Ratna", "तारापुर सेवा रत्न", 300, "Tarapur Gaurav", 600)
            total >= 150 -> TierMeta("Tarapur Seva Mitra", "तारापुर सेवा मित्र", 150, "Tarapur Seva Ratna", 300)
            total >= 50 -> TierMeta("Tarapur Sahayak", "तारापुर सहायक", 50, "Tarapur Seva Mitra", 150)
            else -> TierMeta("Tarapur Naya Sathi", "तारापुर नया साथी", 0, "Tarapur Sahayak", 50)
        }

        val progress = if (nextTitle == null) {
            1f
        } else {
            val span = (nextTarget - currentFloor).coerceAtLeast(1)
            ((total - currentFloor).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        return SevaScoreSummary(
            totalScore = total,
            tierTitle = tierTitle,
            tierHindiSubtitle = tierHindi,
            nextTierTitle = nextTitle,
            nextTierTarget = nextTarget,
            progressFraction = progress,
            breakdown = SevaScoreBreakdown(
                completedHelpsCount = completedHelps,
                activeAcceptedHelpsCount = acceptedHelps,
                helperOffersCount = myApplications.size,
                postedTasksCount = myPostedTasks.size,
                forumHelpsCount = forumHelpReplies + forumPostsCount,
                civicShikayateinCount = myComplaints.size,
                kycBonusPoints = kycBonus,
                volunteerBonusPoints = volunteerBonus,
                favoritePortalsBonusPoints = portalBonus
            )
        )
    }

    private data class TierMeta(
        val title: String,
        val hindi: String,
        val floor: Int,
        val nextTitle: String?,
        val nextTarget: Int
    )
}
