package com.example.data

data class BlockDirectoryOfficer(
    val id: String,
    val code: String,
    val hindiDesignation: String,
    val officeLocation: String,
    val email: String,
    val phone: String,
    val workHindi: String,
    val complaintsHindi: String,
    val hindiOfficeAddress: String,
    val defaultHindiSubject: String,
    val defaultProblemHint: String,
    val portalUrl: String,
    val portalLabel: String
)

data class DocumentChecklistGroup(
    val id: String,
    val title: String,
    val subtitle: String,
    val documents: List<String>
)

data class PortalActionLink(
    val id: String,
    val label: String,
    val url: String
)

data class SahyogHighlightItem(
    val label: String,
    val prefix: String = "",
    val boldText: String = "",
    val suffix: String = ""
)

object BlockAndEscalationData {

    const val PERMANENT_DESIGNATION_NOTE =
        "स्थायी पद-आधारित संपर्क नोट: ये सभी पद-आधारित (Designation-based) सरकारी ईमेल व फोन नंबर हैं — अधिकारी के ट्रांसफर होने के बाद भी यही ईमेल और मोबाइल नंबर स्थायी रहते हैं।"

    // --- MODULE 1A: TARAPUR BLOCK 6-OFFICER DIRECTORY ---
    val TARAPUR_SIX_OFFICERS = listOf(
        BlockDirectoryOfficer(
            id = "bdo_tarapur_dir",
            code = "BDO",
            hindiDesignation = "प्रखंड विकास पदाधिकारी",
            officeLocation = "ब्लॉक ऑफिस तारापुर",
            email = "bdo.tar-mg-bih@nic.in",
            phone = "9031071641",
            workHindi = "विकास कार्य (सड़क, नली-गली, आवास, मनरेगा), सामाजिक सुरक्षा पेंशन, राशन कार्ड निगरानी।",
            complaintsHindi = "आवास योजना पैसा/नाम कटना, पंचायत भ्रष्टाचार, नल-जल बंद, मनरेगा मजदूरी, पेंशन रुकना।",
            hindiOfficeAddress = "प्रखंड कार्यालय (ब्लॉक ऑफिस), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "प्रखंड स्तरीय विकास कार्य / आवास / पेंशन / नल-जल संबंधी शिकायत",
            defaultProblemHint = "हमारे वार्ड/पंचायत में आवास, पेंशन, नल-जल या मनरेगा से संबंधित कार्य लंबित है। कृपया जांच कर शीघ्र समाधान करने की कृपा करें।",
            portalUrl = SarkariSevaData.RTPS_PORTAL_URL,
            portalLabel = "Open Service Online (RTPS)"
        ),
        BlockDirectoryOfficer(
            id = "co_tarapur_dir",
            code = "CO",
            hindiDesignation = "अंचलाधिकारी",
            officeLocation = "ब्लॉक ऑफिस तारापुर",
            email = "cotarapur4@gmail.com",
            phone = "9031671394",
            workHindi = "दाखिल-खारिज (Mutation), परिमार्जन, अमीन मापी, भू-लगान, आपदा राहत (बाढ़/आगलगी मुआवजा), जाति/आय/निवास।",
            complaintsHindi = "म्यूटेशन देरी/रिजेक्ट, खाता-खेसरा/रकबा गलती, अवैध कब्जा (अतिक्रमण), प्रमाण पत्र में देरी।",
            hindiOfficeAddress = "अंचल कार्यालय (ब्लॉक ऑफिस), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "दाखिल-खारिज / परिमार्जन / अतिक्रमण / राजस्व कार्य के संबंध में शिकायत",
            defaultProblemHint = "मेरा दाखिल-खारिज / परिमार्जन / खाता-खेसरा सुधार या अतिक्रमण से संबंधित मामला अंचल कार्यालय तारापुर में लंबित है। कृपया शीघ्र कार्यवाही करें।",
            portalUrl = JameenDirectoryData.BIHAR_BHUMI_URL,
            portalLabel = "Open Bihar Bhumi"
        ),
        BlockDirectoryOfficer(
            id = "sdm_tarapur_dir",
            code = "SDM",
            hindiDesignation = "अनुमंडल पदाधिकारी",
            officeLocation = "SDO ऑफिस तारापुर",
            email = "sdotrp@gmail.com",
            phone = "9473191395",
            workHindi = "कानून-व्यवस्था, राशन डीलर (PDS) निगरानी, अनुमंडल स्तर NCL/EWS, धारा 144/107।",
            complaintsHindi = "राशन डीलर कम अनाज/कालाबाजारी, शांति भंग विवाद, ब्लॉक अधिकारियों द्वारा काम न करना।",
            hindiOfficeAddress = "अनुमंडल कार्यालय (SDO ऑफिस), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "राशन कालाबाजारी / कानून-व्यवस्था / अनुमंडल स्तरीय जन-शिकायत",
            defaultProblemHint = "राशन वितरण (PDS) में अनियमितता / शांति भंग या प्रखंड स्तर पर लंबित कार्य के समाधान हेतु आपसे विनम्र अनुरोध है कि आवश्यक कार्यवाही करें।",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Open Bihar Lok Shikayat"
        ),
        BlockDirectoryOfficer(
            id = "dclr_tarapur_dir",
            code = "DCLR",
            hindiDesignation = "भूमि सुधार उप समाहर्ता",
            officeLocation = "SDO ऑफिस तारापुर",
            email = "dclrtrp@gmail.com",
            phone = "9031671380",
            workHindi = "जमीन विवाद राजस्व न्यायालय, CO के आदेशों के खिलाफ अपील, सरकारी जमीन रक्षा।",
            complaintsHindi = "CO के गलत म्यूटेशन आदेश के खिलाफ अपील, बंटवारा विवाद, मालिकाना हक मामले।",
            hindiOfficeAddress = "भूमि सुधार उप समाहर्ता कार्यालय (SDO ऑफिस), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "गलत म्यूटेशन अपील / भूमि बंटवारा विवाद के संबंध में आवेदन",
            defaultProblemHint = "अंचल स्तर के गलत म्यूटेशन आदेश के विरुद्ध अपील / भूमि बंटवारा एवं मालिकाना हक के विवाद के निराकरण हेतु विनम्र आवेदन प्रस्तुत है।",
            portalUrl = JameenDirectoryData.BIHAR_BHUMI_URL,
            portalLabel = "Open Bihar Bhumi"
        ),
        BlockDirectoryOfficer(
            id = "sdpo_tarapur_dir",
            code = "SDPO",
            hindiDesignation = "अनुमंडल पुलिस पदाधिकारी",
            officeLocation = "SDPO ऑफिस तारापुर",
            email = "sdpo.tarapur-mgr@gov.in",
            phone = "9031828104",
            workHindi = "अनुमंडल थानों की पुलिसिंग, अपराध नियंत्रण, गंभीर मामलों का Supervision।",
            complaintsHindi = "थाने में FIR दर्ज न होना, पुलिस जांच में लापरवाही या पक्षपात, आपराधिक गतिविधि।",
            hindiOfficeAddress = "अनुमंडल पुलिस पदाधिकारी कार्यालय (SDPO ऑफिस), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "FIR दर्ज कराने / पुलिस जांच में निष्पक्ष पर्यवेक्षण (Supervision) हेतु आवेदन",
            defaultProblemHint = "स्थानीय थाना स्तर पर मेरी शिकायत/FIR दर्ज नहीं की जा रही है अथवा जांच में देरी/लापरवाही हो रही है। कृपया निष्पक्ष पर्यवेक्षण कर उचित कानूनी कार्यवाही करें।",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Open Bihar Lok Shikayat"
        ),
        BlockDirectoryOfficer(
            id = "pgro_tarapur_dir",
            code = "PGRO",
            hindiDesignation = "लोक शिकायत निवारण पदाधिकारी",
            officeLocation = "ब्लॉक मुख्यालय तारापुर",
            email = "pgrotarapur01@gmail.com",
            phone = "8544423685",
            workHindi = "बिहार लोक शिकायत निवारण अधिनियम के तहत 60 कार्यदिवसों में शिकायतों का समाधान।",
            complaintsHindi = "BDO, CO, बिजली, स्वास्थ्य या किसी सरकारी कार्यालय में काम अटकने पर कानूनी शिकायत।",
            hindiOfficeAddress = "अनुमंडलीय लोक शिकायत निवारण कार्यालय, ब्लॉक मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "बिहार लोक शिकायत निवारण अधिकार (60 कार्यदिवस) के अंतर्गत परिवाद",
            defaultProblemHint = "संबंधित सरकारी कार्यालय में मेरा कार्य अनावश्यक रूप से अटका हुआ है। कृपया बिहार लोक शिकायत निवारण अधिकार के तहत 60 कार्यदिवसों में सुनवाई कर समाधान करें।",
            portalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            portalLabel = "Open Bihar Lok Shikayat"
        )
    )

    fun buildTargetForBlockOfficer(officer: BlockDirectoryOfficer): ShikayatTarget {
        return ShikayatTarget(
            departmentName = "${officer.code} (${officer.hindiDesignation})",
            officerDesignationHindi = "${officer.hindiDesignation} (${officer.code})",
            officeAddressHindi = officer.hindiOfficeAddress,
            issueTitle = "${officer.code} तारापुर — शिकायत आवेदन",
            hindiSubject = officer.defaultHindiSubject,
            defaultProblemDetails = officer.defaultProblemHint,
            officerEmail = officer.email,
            portalUrl = officer.portalUrl,
            portalLabel = officer.portalLabel
        )
    }

    // --- MODULE 1B: INTERACTIVE DOCUMENT CHECKLIST ---
    val BLOCK_DOCUMENT_CHECKLIST = listOf(
        DocumentChecklistGroup(
            id = "rtps_jati_aay_niwas",
            title = "जाति, आय व आवासीय प्रमाण पत्र (RTPS / ServicePlus)",
            subtitle = "Caste, Income & Residential Certificate",
            documents = listOf(
                "आधार कार्ड (मोबाइल लिंक)",
                "पासपोर्ट फोटो",
                "जमीन की रसीद/खतियान",
                "स्व-घोषणा पत्र"
            )
        ),
        DocumentChecklistGroup(
            id = "bhumi_mutation_parimarjan",
            title = "दाखिल-खारिज व परिमार्जन (अंचल / Bihar Bhumi)",
            subtitle = "Mutation & Jamabandi Sudhar",
            documents = listOf(
                "केवाला (Sale Deed) या वंशावली",
                "पुरानी लगान रसीद/खतियान",
                "आधार व मोबाइल",
                "शपथ पत्र (सुधार हेतु)"
            )
        ),
        DocumentChecklistGroup(
            id = "ration_card_epds",
            title = "नया राशन कार्ड / नाम जोड़ना-हटाना (RTPS / EPDS)",
            subtitle = "New Ration Card / Member Addition & Deletion",
            documents = listOf(
                "सभी सदस्यों का आधार",
                "मुखिया की बैंक पासबुक व आवासीय प्रमाण पत्र",
                "पूरे परिवार की एक साथ फोटो",
                "आय प्रमाण पत्र"
            )
        ),
        DocumentChecklistGroup(
            id = "social_security_pension",
            title = "सामाजिक सुरक्षा पेंशन — वृद्धावस्था/विधवा/दिव्यांग (RTPS / ब्लॉक)",
            subtitle = "Old Age, Widow & Disability Pension",
            documents = listOf(
                "आधार व वोटर आईडी",
                "NPCI लिंक बैंक पासबुक",
                "पति का मृत्यु प्रमाण पत्र (विधवा हेतु)",
                "दिव्यांगता प्रमाण पत्र (दिव्यांग हेतु)"
            )
        ),
        DocumentChecklistGroup(
            id = "birth_death_cert",
            title = "जन्म और मृत्यु प्रमाण पत्र (RTPS / पंचायत सचिव / नगर पंचायत)",
            subtitle = "Birth & Death Registration",
            documents = listOf(
                "अस्पताल डिस्चार्ज पेपर या आंगनवाड़ी/चौकीदार रिपोर्ट",
                "माता-पिता/मृतक का आधार",
                "शपथ पत्र (21 दिन से अधिक देरी होने पर)"
            )
        )
    )

    // --- MODULE 2: बिहार लोक शिकायत निवारण, जनता दरबार व सेवा समाधान ---
    const val LOK_SHIKAYAT_HOME_URL = "https://lokshikayat.bihar.gov.in/"
    const val LOK_SHIKAYAT_APPEAL_URL = "https://lokshikayat.bihar.gov.in/Appealonlinegrivance.aspx"
    const val LOK_SHIKAYAT_WEBCOPY_URL = "https://lokshikayat.bihar.gov.in/Download_webcopy.aspx"
    const val LOK_SHIKAYAT_HELPLINE_DISPLAY = "1800-345-6284"
    const val LOK_SHIKAYAT_HELPLINE_DIAL = "18003456284"
    const val LOK_SHIKAYAT_EMAIL = "info-lokshikayat-bih@gov.in"

    const val JANTA_DARBAR_URL = "https://jkdmm.bihar.gov.in/"
    const val BIHAR_BHUMI_SHIKAYAT_URL = JameenDirectoryData.BIHAR_BHUMI_URL
    const val SEVA_SAMADHAN_HELPLINE = "14403"

    val LOK_SHIKAYAT_LINKS = listOf(
        PortalActionLink(
            id = "lok_main",
            label = "मुख्य पोर्टल (lokshikayat.bihar.gov.in)",
            url = LOK_SHIKAYAT_HOME_URL
        ),
        PortalActionLink(
            id = "lok_appeal",
            label = "प्रथम / द्वितीय अपील दर्ज करें",
            url = LOK_SHIKAYAT_APPEAL_URL
        ),
        PortalActionLink(
            id = "lok_webcopy",
            label = "अंतिम विनिश्चय की Webcopy डाउनलोड करें",
            url = LOK_SHIKAYAT_WEBCOPY_URL
        )
    )

    val LOK_SHIKAYAT_STEPS = listOf(
        HindiGuideStep(
            number = 1,
            title = "पोर्टल खोलें → ऑनलाइन परिवाद दर्ज करें",
            detail = "lokshikayat.bihar.gov.in खोलें और \"ऑनलाइन परिवाद दर्ज करें\" चुनें।"
        ),
        HindiGuideStep(
            number = 2,
            title = "मोबाइल नंबर व OTP वेरिफिकेशन",
            detail = "अपना मोबाइल नंबर डालकर OTP से वेरिफाई करें।"
        ),
        HindiGuideStep(
            number = 3,
            title = "नाम, पता (मुंगेर / तारापुर), विभाग व समस्या भरें",
            detail = "नाम, पता (जिला: मुंगेर, अनुमंडल/प्रखंड: तारापुर), विभाग और समस्या की जानकारी भरें।"
        ),
        HindiGuideStep(
            number = 4,
            title = "कागजात अपलोड कर Submit व Registration No. सेव करें",
            detail = "जरूरी कागजात अपलोड कर Submit करें और Unique Registration Number सेव करें (सुनवाई की तारीख व स्टेटस देखने के लिए)।"
        )
    )

    fun buildLokShikayatTarget(): ShikayatTarget {
        return ShikayatTarget(
            departmentName = "बिहार लोक शिकायत निवारण (BPGR)",
            officerDesignationHindi = "लोक शिकायत निवारण कोषांग (Bihar Lok Shikayat)",
            officeAddressHindi = "बिहार लोक शिकायत निवारण अधिकार पोर्टल, पटना / मुंगेर",
            issueTitle = "बिहार लोक शिकायत — 60 कार्यदिवस समाधान",
            hindiSubject = "बिहार लोक शिकायत निवारण अधिकार के अंतर्गत ऑनलाइन शिकायत",
            defaultProblemDetails = "संबंधित विभाग में मेरी समस्या का समाधान निर्धारित समय-सीमा में नहीं हो रहा है। कृपया परिवाद दर्ज कर 60 कार्यदिवसों में उचित कार्यवाही करने की कृपा करें।",
            officerEmail = LOK_SHIKAYAT_EMAIL,
            portalUrl = LOK_SHIKAYAT_HOME_URL,
            portalLabel = "Open Bihar Lok Shikayat"
        )
    }

    // --- MODULE 3: बिहार सहयोग पोर्टल (Sahyog RTMS) व सहयोग शिविर ---
    const val SAHYOG_HOME_URL = "https://sahyog.bihar.gov.in/Sahyog/Default.aspx"
    const val SAHYOG_NEW_COMPLAINT_URL = "https://sahyog.bihar.gov.in/Sahyog/ComplaintRegistration.aspx"
    const val SAHYOG_HELPLINE = "1100"
    const val SAHYOG_HELPLINE_TIMING = "प्रतिदिन सुबह 8:00 से रात 8:00 बजे तक"

    val SAHYOG_HIGHLIGHTS = listOf(
        SahyogHighlightItem(
            label = "सहयोग शिविर का समय: ",
            prefix = "प्रत्येक माह के ",
            boldText = "पहले और तीसरे मंगलवार",
            suffix = " को पंचायत स्तर पर सुनवाई व शिविर।"
        ),
        SahyogHighlightItem(
            label = "समाधान की समय-सीमा: ",
            prefix = "",
            boldText = "30 दिनों",
            suffix = " के भीतर निष्पादन कर आवेदक को सूचना।"
        ),
        SahyogHighlightItem(
            label = "प्रमुख विषय: ",
            prefix = "पेंशन, जमीन, राशन कार्ड, बिजली, सड़क, पानी और स्थानीय बुनियादी ढांचा।"
        )
    )

    val SAHYOG_STEPS = listOf(
        HindiGuideStep(
            number = 1,
            title = "नागरिक सेवाएं → नई शिकायत",
            detail = "पोर्टल पर \"नागरिक सेवाएं\" में जाकर \"नई शिकायत\" विकल्प चुनें।"
        ),
        HindiGuideStep(
            number = 2,
            title = "नाम, लिंग व मोबाइल OTP सत्यापन",
            detail = "नाम, लिंग और मोबाइल नंबर दर्ज कर OTP से सत्यापित करें।"
        ),
        HindiGuideStep(
            number = 3,
            title = "पता (मुंगेर / तारापुर / 813221), विभाग व विवरण",
            detail = "पता (जिला: मुंगेर, प्रखंड: तारापुर, पंचायत, पिन कोड: 813221), संबंधित विभाग और शिकायत विवरण भरें (जरूरत हो तो 1 MB तक PDF जोड़ें)।"
        ),
        HindiGuideStep(
            number = 4,
            title = "कैप्चा, सबमिट व स्टेटस ट्रैक",
            detail = "कैप्चा भरकर सबमिट करें और प्राप्त रेफरेंस नंबर से स्टेटस ट्रैक करें।"
        )
    )

    // --- MODULE 4: CPGRAMS (भारत सरकार — pgportal.gov.in) ---
    const val CPGRAMS_LODGE_URL = "https://pgportal.gov.in/"
    const val CPGRAMS_REGISTER_URL = "https://pgportal.gov.in/Registration"
    const val CPGRAMS_STATUS_URL = "https://pgportal.gov.in/status"

    val CPGRAMS_LINKS = listOf(
        PortalActionLink(
            id = "cpgrams_lodge",
            label = "शिकायत दर्ज करें (Lodge Grievance)",
            url = CPGRAMS_LODGE_URL
        ),
        PortalActionLink(
            id = "cpgrams_register",
            label = "नया रजिस्ट्रेशन (Register)",
            url = CPGRAMS_REGISTER_URL
        ),
        PortalActionLink(
            id = "cpgrams_status",
            label = "स्टेटस ट्रैक करें (Track Status)",
            url = CPGRAMS_STATUS_URL
        )
    )

    const val CPGRAMS_ROUTING_RULE_MAJOR =
        "CPGRAMS सिर्फ मुख्य व बड़ी शिकायतों के लिए है (जैसे केंद्र सरकार के मंत्रालय, बैंक, पोस्ट ऑफिस, रेलवे, टेलीकॉम या बड़े अनसुलझे गंभीर मामले)।"

    const val CPGRAMS_ROUTING_RULE_BIHAR =
        "बाकी सभी बिहार व तारापुर के मामले बिहार के शिकायत पोर्टल (लोक शिकायत 1800-345-6284, सहयोग पोर्टल 1100, बिहार भूमि जन शिकायत) और तारापुर अधिकारियों के आधिकारिक नंबर व ईमेल (BDO, CO, SDM, DCLR, SDPO, PGRO, DM मुंगेर) पर दर्ज करें।"

    val CPGRAMS_HIGHLIGHTS = listOf(
        "सिर्फ मुख्य व बड़ी शिकायतों हेतु (24×7 DARPG, भारत सरकार) — केंद्र सरकार के मंत्रालय, बैंक, पोस्ट ऑफिस, रेलवे और टेलीकॉम मामलों के लिए।",
        "बाकी स्थानीय व राज्य स्तर के सभी मामले पहले बिहार लोक शिकायत, बिहार सहयोग पोर्टल, टोल-फ्री नंबर (1800-345-6284 / 1100) व अधिकारी ईमेल पर दर्ज करें।",
        "21 Din ki Samay-Seema (Time-Bound Redressal) aur Unique Registration ID se live tracking.",
        "\"Samadhan Didi\" AI Voice Chatbot (Hindi sahit 22 bhashaon me madad) + UMANG App par bhi uplabdh.",
        "Feedback & Appeal: Agar samadhan pasand na aaye to \"Poor\" rating dekar seedha higher authority ko Appeal darj kar sakte hain."
    )

    val CPGRAMS_EXCLUSIONS = listOf(
        "रोज़मर्रा के स्थानीय / ब्लॉक / वार्ड मामले — इन्हें पहले बिहार शिकायत पोर्टल, हेल्पलाइन नंबर या तारापुर अधिकारी ईमेल पर भेजें",
        "कोर्ट में चल रहे मामले (Subjudice / Court Cases)",
        "RTI (सूचना का अधिकार) से जुड़े मामले",
        "निजी या पारिवारिक झगड़े (Personal / Family Disputes)",
        "धार्मिक मामले (Religious Matters)",
        "सरकारी कर्मचारियों के आंतरिक सर्विस मामले (जब तक विभागीय माध्यम पूरा न हो)"
    )
}
