package com.example.data

data class EmergencyHelplineItem(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val displayNumber: String,
    val dialNumber: String,
    val isHighUrgency: Boolean = false
)

data class EssentialsQuickComplaint(
    val id: String,
    val hindiLabel: String,
    val shortHint: String,
    val hindiSubject: String,
    val defaultProblemDetails: String
)

data class EssentialsTargetOfficer(
    val id: String,
    val shortTitle: String,
    val fullName: String,
    val email: String,
    val hindiDesignation: String,
    val hindiOfficeAddress: String,
    val portalUrl: String,
    val portalLabel: String
)

data class EssentialsPortalLink(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)

data class AffidavitTypeInfo(
    val id: String,
    val hindiTitle: String,
    val englishSubtitle: String,
    val whereToMake: String,
    val useCases: List<String>
)

object TarapurEssentialsData {

    // 1. 1-Tap Emergency Helplines Bar (Quick Call Cards)
    val EMERGENCY_HELPLINES: List<EmergencyHelplineItem> = listOf(
        EmergencyHelplineItem(
            id = "dial_112",
            titleHindi = "पुलिस / फायर / इमरजेंसी",
            subtitle = "Emergency 112",
            displayNumber = "112",
            dialNumber = "112",
            isHighUrgency = true
        ),
        EmergencyHelplineItem(
            id = "ambulance_102",
            titleHindi = "फ्री एम्बुलेंस",
            subtitle = "Ambulance",
            displayNumber = "102",
            dialNumber = "102",
            isHighUrgency = true
        ),
        EmergencyHelplineItem(
            id = "health_104",
            titleHindi = "स्वास्थ्य / अस्पताल",
            subtitle = "Health Helpline",
            displayNumber = "104",
            dialNumber = "104",
            isHighUrgency = true
        ),
        EmergencyHelplineItem(
            id = "bijli_1912",
            titleHindi = "बिजली शिकायत",
            subtitle = "SBPDCL Bijli",
            displayNumber = "1912",
            dialNumber = "1912"
        ),
        EmergencyHelplineItem(
            id = "ration_1967",
            titleHindi = "राशन हेल्पलाइन",
            subtitle = "PDS / Ration",
            displayNumber = "1967",
            dialNumber = "1967"
        ),
        EmergencyHelplineItem(
            id = "cyber_1930",
            titleHindi = "साइबर फ्रॉड",
            subtitle = "Cyber Crime",
            displayNumber = "1930",
            dialNumber = "1930",
            isHighUrgency = true
        ),
        EmergencyHelplineItem(
            id = "women_181",
            titleHindi = "महिला हेल्पलाइन",
            subtitle = "Women Helpline",
            displayNumber = "181",
            dialNumber = "181",
            isHighUrgency = true
        ),
        EmergencyHelplineItem(
            id = "child_1098",
            titleHindi = "चाइल्डलाइन",
            subtitle = "Child Helpline",
            displayNumber = "1098",
            dialNumber = "1098"
        ),
        EmergencyHelplineItem(
            id = "sahyog_1100",
            titleHindi = "बिहार सहयोग",
            subtitle = "CM Sahyog",
            displayNumber = "1100",
            dialNumber = "1100"
        ),
        EmergencyHelplineItem(
            id = "lok_shikayat_tollfree",
            titleHindi = "लोक शिकायत",
            subtitle = "Bihar BPGR",
            displayNumber = "1800-345-6284",
            dialNumber = "18003456284"
        )
    )

    // 2. Sub-Divisional Hospital, Tarapur
    const val SHS_BIHAR_URL = "https://shs.bihar.gov.in/"

    val HOSPITAL_OFFICERS: List<EssentialsTargetOfficer> = listOf(
        EssentialsTargetOfficer(
            id = "sdm_tarapur",
            shortTitle = "SDM Tarapur",
            fullName = "SDM / SDO Tarapur",
            email = "sdotrp@gmail.com",
            hindiDesignation = "अनुमंडल पदाधिकारी (SDM / SDO)",
            hindiOfficeAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat"
        ),
        EssentialsTargetOfficer(
            id = "pgro_tarapur",
            shortTitle = "PGRO Tarapur",
            fullName = "PGRO Tarapur (Lok Shikayat)",
            email = "pgrotarapur01@gmail.com",
            hindiDesignation = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
            hindiOfficeAddress = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat"
        ),
        EssentialsTargetOfficer(
            id = "dm_munger",
            shortTitle = "DM Munger",
            fullName = "DM Munger (Collectorate)",
            email = "dm-munger.bih@nic.in",
            hindiDesignation = "जिला पदाधिकारी (District Magistrate)",
            hindiOfficeAddress = "समाहरणालय मुंगेर, बिहार",
            portalUrl = SarkariSevaData.SAHYOG_PORTAL_URL,
            portalLabel = "Bihar Sahyog Portal"
        )
    )

    val HOSPITAL_COMPLAINTS: List<EssentialsQuickComplaint> = listOf(
        EssentialsQuickComplaint(
            id = "hosp_doctor_absent",
            hindiLabel = "डॉक्टर / स्टाफ अनुपस्थित",
            shortHint = "OPD ya emergency me doctor / nurse duty par nahi hain",
            hindiSubject = "तारापुर अनुमंडल अस्पताल में डॉक्टर एवं स्वास्थ्य कर्मी की अनुपस्थिति के संबंध में शिकायत",
            defaultProblemDetails = "तारापुर अनुमंडल अस्पताल में ओपीडी/इमरजेंसी ड्यूटी के समय डॉक्टर एवं संबंधित स्वास्थ्य कर्मी अनुपस्थित हैं, जिससे मरीजों के इलाज में भारी कठिनाई हो रही है।"
        ),
        EssentialsQuickComplaint(
            id = "hosp_medicine",
            hindiLabel = "मुफ्त दवाई / जांच नहीं मिल रही",
            shortHint = "Hospital counter par zaroori dawai ya lab test nahi mil raha",
            hindiSubject = "तारापुर अनुमंडल अस्पताल में मुफ्त दवाई एवं पैथोलॉजी जांच न मिलने की शिकायत",
            defaultProblemDetails = "तारापुर अनुमंडल अस्पताल में सरकारी सूची की मुफ्त दवाइयाँ और आवश्यक जांच उपलब्ध नहीं कराई जा रही हैं तथा मरीजों को बाहर से खरीदने के लिए कहा जा रहा है।"
        ),
        EssentialsQuickComplaint(
            id = "hosp_ambulance",
            hindiLabel = "एम्बुलेंस / रेफरल समस्या",
            shortHint = "102 ambulance deri ya bina uchit ilaj ke referral",
            hindiSubject = "तारापुर अनुमंडल अस्पताल में एम्बुलेंस सेवा एवं रेफरल व्यवस्था में लापरवाही की शिकायत",
            defaultProblemDetails = "तारापुर अनुमंडल अस्पताल में गंभीर मरीज के लिए समय पर 102 एम्बुलेंस उपलब्ध नहीं हो पाई तथा रेफरल प्रक्रिया में अनावश्यक देरी एवं परेशानी हुई।"
        ),
        EssentialsQuickComplaint(
            id = "hosp_cleanliness",
            hindiLabel = "साफ-सफाई या बेड की समस्या",
            shortHint = "Ward me gandagi, bedsheet, paani ya shauchalay ki samasya",
            hindiSubject = "तारापुर अनुमंडल अस्पताल में साफ-सफाई, बेड एवं बुनियादी सुविधाओं की कमी की शिकायत",
            defaultProblemDetails = "तारापुर अनुमंडल अस्पताल के वार्ड एवं शौचालय में समुचित साफ-सफाई नहीं है और मरीजों के लिए बेड एवं स्वच्छ पेयजल की व्यवस्था खराब है।"
        )
    )

    // 3. Government Schools & Education Complaints
    val SCHOOL_OFFICERS: List<EssentialsTargetOfficer> = listOf(
        EssentialsTargetOfficer(
            id = "bdo_tarapur",
            shortTitle = "BDO Tarapur",
            fullName = "BDO Tarapur (Block Office)",
            email = "bdo.tar-mg-bih@nic.in",
            hindiDesignation = "प्रखंड विकास पदाधिकारी (BDO)",
            hindiOfficeAddress = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
            portalUrl = SarkariSevaData.SAHYOG_PORTAL_URL,
            portalLabel = "Bihar Sahyog Portal"
        ),
        EssentialsTargetOfficer(
            id = "sdm_tarapur",
            shortTitle = "SDM Tarapur",
            fullName = "SDM / SDO Tarapur",
            email = "sdotrp@gmail.com",
            hindiDesignation = "अनुमंडल पदाधिकारी (SDM / SDO)",
            hindiOfficeAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat"
        ),
        EssentialsTargetOfficer(
            id = "pgro_tarapur",
            shortTitle = "PGRO Tarapur",
            fullName = "PGRO Tarapur (Lok Shikayat)",
            email = "pgrotarapur01@gmail.com",
            hindiDesignation = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
            hindiOfficeAddress = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat"
        )
    )

    val SCHOOL_COMPLAINTS: List<EssentialsQuickComplaint> = listOf(
        EssentialsQuickComplaint(
            id = "school_teacher_absent",
            hindiLabel = "शिक्षक अनुपस्थित / पढ़ाई नहीं",
            shortHint = "Vidyalaya me regular class ya teacher samay par nahi aate",
            hindiSubject = "तारापुर क्षेत्र के सरकारी विद्यालय में शिक्षक की अनुपस्थिति एवं नियमित पढ़ाई न होने की शिकायत",
            defaultProblemDetails = "हमारे वार्ड/ग्राम के सरकारी विद्यालय में शिक्षक नियमित रूप से उपस्थित नहीं रहते हैं और कक्षाओं का संचालन ठीक से नहीं हो रहा है, जिससे बच्चों की पढ़ाई प्रभावित हो रही है।"
        ),
        EssentialsQuickComplaint(
            id = "school_mdm",
            hindiLabel = "मिड-डे मील (MDM) खराब / बंद",
            shortHint = "Madhyahn bhojan ki gunvatta kharab ya bhojan band hai",
            hindiSubject = "सरकारी विद्यालय में मिड-डे मील (MDM) की खराब गुणवत्ता / भोजन बंद होने की शिकायत",
            defaultProblemDetails = "हमारे क्षेत्र के सरकारी विद्यालय में बच्चों को मिलने वाला मध्याह्न भोजन (Mid-Day Meal) मेन्यू के अनुसार नहीं दिया जा रहा है / गुणवत्ता खराब है अथवा कई दिनों से बंद है।"
        ),
        EssentialsQuickComplaint(
            id = "school_scholarship",
            hindiLabel = "छात्रवृत्ति / साइकिल / पोशाक पैसा नहीं आया",
            shortHint = "DBT / Medhasoft yojana ka paisa atka hua hai",
            hindiSubject = "सरकारी विद्यालय की छात्रवृत्ति, साइकिल एवं पोशाक योजना की राशि लंबित होने की शिकायत",
            defaultProblemDetails = "सरकारी विद्यालय में नामांकित छात्र/छात्रा की 75% उपस्थिति और विवरण जमा होने के बावजूद छात्रवृत्ति, साइकिल एवं पोशाक योजना की राशि खाते में प्राप्त नहीं हुई है।"
        ),
        EssentialsQuickComplaint(
            id = "school_infra",
            hindiLabel = "स्कूल शौचालय / पानी / भवन जर्जर",
            shortHint = "School toilet, handpump/paani ya chhat/diwar kharab hai",
            hindiSubject = "सरकारी विद्यालय में शौचालय, पेयजल एवं जर्जर भवन की मरम्मत के संबंध में शिकायत",
            defaultProblemDetails = "हमारे क्षेत्र के सरकारी विद्यालय में शौचालय अनुपयोगी है, स्वच्छ पेयजल की व्यवस्था नहीं है तथा विद्यालय भवन की स्थिति जर्जर है, जिससे बच्चों की सुरक्षा पर खतरा बना हुआ है।"
        )
    )

    // 4. Affidavit & Notary Guide (SDO Court / Block Tarapur)
    val AFFIDAVIT_TYPES: List<AffidavitTypeInfo> = listOf(
        AffidavitTypeInfo(
            id = "notary_affidavit",
            hindiTitle = "नोटरी शपथ पत्र (Notary Affidavit)",
            englishSubtitle = "अधिकृत Notary Public — तारापुर अनुमंडल / ब्लॉक परिसर",
            whereToMake = "तारापुर अनुमंडल / ब्लॉक परिसर के अधिकृत Notary Public से स्टाम्प पेपर पर सत्यापित कराएं।",
            useCases = listOf(
                "नाम या स्पेलिंग सुधार (Name / Spelling Correction)",
                "स्कूल / कॉलेज गैप सर्टिफिकेट (Gap Year Affidavit)",
                "किरायानामा (Rent Agreement) और सामान्य घोषणा पत्र",
                "आपसी सहमति पत्र व सामान्य परिमार्जन घोषणा"
            )
        ),
        AffidavitTypeInfo(
            id = "executive_magistrate_affidavit",
            hindiTitle = "कार्यपालक दंडाधिकारी शपथ पत्र",
            englishSubtitle = "Executive / 1st Class Magistrate Affidavit — SDO Court Tarapur",
            whereToMake = "अनुमंडल न्यायालय (SDO Court Tarapur) में कार्यपालक दंडाधिकारी (Executive Magistrate) के समक्ष बनवाएं।",
            useCases = listOf(
                "1 साल से अधिक देरी वाले जन्म / मृत्यु प्रमाण पत्र (Delayed Birth / Death)",
                "बड़ी सरकारी रिकॉर्ड त्रुटि सुधार (जन्म तिथि / माता-पिता का नाम)",
                "जहाँ विभाग खासतौर पर \"First Class / Executive Magistrate\" शपथ पत्र मांगे"
            )
        )
    )

    val AFFIDAVIT_REQUIRED_DOCS: List<String> = listOf(
        "आधार कार्ड (स्व-अभिप्रमाणित कॉपी एवं मूल प्रति)",
        "2 पासपोर्ट साइज फोटो",
        "संबंधित प्रमाण (हॉस्पिटल स्लिप / स्कूल मार्कशीट / केवाला / राशन कार्ड / पैन कार्ड)"
    )

    // 5. SBPDCL Electricity Services (South Bihar Power)
    val SBPDCL_PORTALS: List<EssentialsPortalLink> = listOf(
        EssentialsPortalLink(
            id = "sbpdcl_home",
            title = "SBPDCL आधिकारिक पोर्टल",
            subtitle = "नया कनेक्शन, लोड बदलाव व उपभोक्ता सेवाएं",
            url = "https://www.sbpdcl.co.in/"
        ),
        EssentialsPortalLink(
            id = "sbpdcl_complaint",
            title = "ऑनलाइन बिजली शिकायत (Complaint)",
            subtitle = "बिजली कटौती, ट्रांसफार्मर, तार या मीटर शिकायत दर्ज करें",
            url = "https://www.sbpdcl.co.in/ComplaintFormLatest.aspx"
        ),
        EssentialsPortalLink(
            id = "sbpdcl_bill_recharge",
            title = "Quick Bill Pay / Smart Meter Recharge",
            subtitle = "CA Number से तुरंत बिजली बिल भुगतान या स्मार्ट मीटर रिचार्ज",
            url = "https://sbpdcl.co.in/frmquickbillpaymentall.aspx"
        ),
        EssentialsPortalLink(
            id = "sbpdcl_ccrs",
            title = "CCRS शिकायत पोर्टल (BSPHCL)",
            subtitle = "Centralized Consumer Redressal System — स्टेटस ट्रैक करें",
            url = "https://ccrs.bsphcl.co.in/"
        )
    )

    const val SBPDCL_TOLL_FREE_1 = "1912"
    const val SBPDCL_TOLL_FREE_2 = "18002022813"
    const val SBPDCL_WHATSAPP = "919031683592"
    const val SBPDCL_MISSED_CALL = "+919953101311"
    const val SBPDCL_SMS_NUMBER = "5667700"
    const val SBPDCL_SMS_TEMPLATE = "No Power <Account ID>"

    // 6. Kisan & Agriculture Services (DBT Agriculture Bihar)
    val KISAN_PORTALS: List<EssentialsPortalLink> = listOf(
        EssentialsPortalLink(
            id = "dbt_agri_home",
            title = "DBT Agriculture Bihar पोर्टल",
            subtitle = "कृषि अनुदान, सब्सिडी और सभी किसान योजनाएं",
            url = "https://dbtagriculture.bihar.gov.in/"
        ),
        EssentialsPortalLink(
            id = "dbt_kisan_reg",
            title = "किसान पंजीकरण (Kisan Registration)",
            subtitle = "नया किसान रजिस्ट्रेशन व पंजीकरण संख्या खोजें",
            url = "https://dbtagriculture.bihar.gov.in/regfarmer/"
        )
    )

    const val KISAN_HELPLINE_DISPLAY = "1800-180-1551"
    const val KISAN_HELPLINE_DIAL = "18001801551"
    const val KISAN_HELPLINE_TIMING = "सोम-शनि, सुबह 9:00 से शाम 5:00 बजे तक (टोल-फ्री)"

    val KISAN_SERVICES_HINDI: List<String> = listOf(
        "किसान पंजीकरण (Kisan Registration)",
        "कृषि इनपुट अनुदान (फसल क्षति मुआवजा)",
        "डीजल सब्सिडी योजना",
        "बीज अनुदान (Seed Subsidy)",
        "कृषि यांत्रिकरण (मशीन व उपकरण सब्सिडी)",
        "धान / दलहन अधिप्राप्ति (पैक्स बिक्री)",
        "PM-KISAN सम्मान निधि सहायता"
    )

    // 7. Ration Card & Dealer Complaints (ePDS / AePDS Bihar)
    val RATION_PORTALS: List<EssentialsPortalLink> = listOf(
        EssentialsPortalLink(
            id = "epds_bihar",
            title = "ePDS Bihar (राशन कार्ड पोर्टल)",
            subtitle = "राशन कार्ड सूची (RCMS), नाम जांचें व ऑनलाइन सेवाएं",
            url = "https://epds.bihar.gov.in/"
        ),
        EssentialsPortalLink(
            id = "aepds_bihar",
            title = "AePDS लाभार्थी विवरण (ePOS)",
            subtitle = "मासिक अनाज उठाव, डीलर स्टॉक और ट्रांजैक्शन रसीद देखें",
            url = "https://epos.bihar.gov.in/"
        )
    )

    const val RATION_HELPLINE_1 = "1967"
    const val RATION_HELPLINE_2_DISPLAY = "1800-3456-194"
    const val RATION_HELPLINE_2_DIAL = "18003456194"

    fun buildRationDealerComplaintTarget(): ShikayatTarget {
        return ShikayatTarget(
            departmentName = "SDM Tarapur (PDS / Ration Dealer Shikayat)",
            officerDesignationHindi = "अनुमंडल पदाधिकारी (SDM / SDO)",
            officeAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
            issueTitle = "राशन डीलर कम अनाज / कालाबाजारी शिकायत",
            hindiSubject = "पीडीएस राशन डीलर द्वारा कम अनाज देने एवं कालाबाजारी के संबंध में शिकायत",
            defaultProblemDetails = "हमारे क्षेत्र के जन वितरण प्रणाली (PDS) राशन डीलर द्वारा लाभार्थियों को निर्धारित मात्रा से कम अनाज दिया जा रहा है / अधिक पैसा वसूला जा रहा है तथा अनाज की कालाबाजारी की जा रही है। कृपया जांच कर सख्त कार्यवाही करने की कृपा करें।",
            officerEmail = "sdotrp@gmail.com",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat"
        )
    }

    // 8. Bihar RTI Portal (JAANKARI)
    val RTI_PORTALS: List<EssentialsPortalLink> = listOf(
        EssentialsPortalLink(
            id = "rti_jaankari",
            title = "बिहार RTI पोर्टल (JAANKARI)",
            subtitle = "ऑनलाइन सूचना का अधिकार (RTI) आवेदन दर्ज करें",
            url = "https://jaankari.bihar.gov.in/"
        ),
        EssentialsPortalLink(
            id = "rti_track",
            title = "Track RTI / प्रथम अपील",
            subtitle = "अपने RTI आवेदन की स्थिति और अपील ऑनलाइन ट्रैक करें",
            url = "https://jaankari.bihar.gov.in/track/application"
        )
    )

    const val RTI_APPLY_LINE = "155311"
    const val RTI_ENQUIRY_LINE = "155310"
    const val RTI_TIMING = "सोम-शनि, सुबह 10:00 AM से शाम 6:00 PM तक"

    fun buildEssentialsComplaintTarget(
        officer: EssentialsTargetOfficer,
        complaint: EssentialsQuickComplaint
    ): ShikayatTarget {
        return ShikayatTarget(
            departmentName = officer.fullName,
            officerDesignationHindi = officer.hindiDesignation,
            officeAddressHindi = officer.hindiOfficeAddress,
            issueTitle = complaint.hindiLabel,
            hindiSubject = complaint.hindiSubject,
            defaultProblemDetails = complaint.defaultProblemDetails,
            officerEmail = officer.email,
            portalUrl = officer.portalUrl,
            portalLabel = officer.portalLabel
        )
    }
}
