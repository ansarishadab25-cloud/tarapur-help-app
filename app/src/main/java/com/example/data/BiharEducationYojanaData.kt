package com.example.data

enum class EducationYojanaFilter(val label: String) {
    ALL("All"),
    BHARTI("Bihar Bharti"),
    MUNGER_UNIV("Munger University"),
    WELFARE_SCHOLARSHIP("Welfare & Scholarships")
}

data class OfficialPortalEntry(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val badge: String,
    val url: String
)

data class DirectStatusLink(
    val id: String,
    val label: String,
    val url: String
)

data class PrintableLetterShortcut(
    val id: String,
    val label: String,
    val templateId: String,
    val subTypeIndex: Int = 0
)

object BiharEducationYojanaData {

    val BHARTI_PORTALS: List<OfficialPortalEntry> = listOf(
        OfficialPortalEntry(
            id = "bpsc",
            titleHindi = "BPSC — बिहार लोक सेवा आयोग",
            subtitle = "CCE, TRE शिक्षक भर्ती, विज्ञापन, रिजल्ट व परीक्षा कैलेंडर",
            badge = "bpsc.bihar.gov.in",
            url = "https://bpsc.bihar.gov.in/"
        ),
        OfficialPortalEntry(
            id = "bssc",
            titleHindi = "BSSC — बिहार कर्मचारी चयन आयोग",
            subtitle = "इंटर स्तरीय, स्नातक स्तरीय (CGL) व लिपिक भर्ती",
            badge = "bssc.bihar.gov.in",
            url = "https://bssc.bihar.gov.in/"
        ),
        OfficialPortalEntry(
            id = "csbc",
            titleHindi = "CSBC — बिहार पुलिस सिपाही भर्ती (Bihar Police)",
            subtitle = "बिहार पुलिस कांस्टेबल, मद्य निषेध व अग्निशामक भर्ती",
            badge = "csbc.bihar.gov.in",
            url = "https://csbc.bihar.gov.in/"
        )
    )

    val BHARTI_STATUS_LINKS: List<DirectStatusLink> = listOf(
        DirectStatusLink(
            id = "status_bpsc_login",
            label = "BPSC Application / Admit Card Status",
            url = "https://onlinebpsc.bihar.gov.in/"
        ),
        DirectStatusLink(
            id = "status_bssc_notice",
            label = "BSSC Notice & Result Status",
            url = "https://bssc.bihar.gov.in/NoticeBoard.htm"
        ),
        DirectStatusLink(
            id = "status_csbc_police",
            label = "Bihar Police (CSBC) Status & Result",
            url = "https://csbc.bihar.gov.in/"
        )
    )

    val BHARTI_DOCUMENT_CHECKLIST: List<String> = listOf(
        "आधार कार्ड व सक्रिय मोबाइल नंबर + ईमेल आईडी",
        "10वीं, 12वीं व स्नातक अंक-पत्र व मूल प्रमाण-पत्र (PDF स्कैन)",
        "अद्यतन RTPS जाति / आय / निवास प्रमाण-पत्र (तारापुर अंचल)",
        "BC / EBC के लिए क्रीमीलेयर रहित (NCL) या सामान्य वर्ग हेतु EWS सर्टिफिकेट",
        "दिव्यांग / स्वतंत्रता सेनानी आश्रित प्रमाण-पत्र (यदि लागू हो)",
        "हल्के बैकग्राउंड वाला पासपोर्ट फोटो + हिंदी व अंग्रेजी हस्ताक्षर"
    )

    val MUNGER_UNIVERSITY_PORTALS: List<OfficialPortalEntry> = listOf(
        OfficialPortalEntry(
            id = "mu_umis",
            titleHindi = "UMIS Exam Form & Student Portal",
            subtitle = "एडमिशन, रजिस्ट्रेशन, एग्जाम फॉर्म, एडमिट कार्ड व फी पेमेंट",
            badge = "UMIS Portal",
            url = "https://umismuslc.mungeruniversity.ac.in/"
        ),
        OfficialPortalEntry(
            id = "mu_results",
            titleHindi = "Munger University Results (रिजल्ट देखें)",
            subtitle = "UG / PG सेमेस्टर व पार्ट वाइज परीक्षा परिणाम एवं TR लिस्ट",
            badge = "Results",
            url = "https://mungeruniversity.ac.in/page/Result"
        ),
        OfficialPortalEntry(
            id = "mu_notices",
            titleHindi = "Examination Notices (परीक्षा सूचनाएँ)",
            subtitle = "परीक्षा कार्यक्रम (Routine), फॉर्म तिथि व महत्वपूर्ण नोटिस",
            badge = "Exam Notices",
            url = "https://mungeruniversity.ac.in/page/examination-notice"
        ),
        OfficialPortalEntry(
            id = "mu_docsewa",
            titleHindi = "Online Certificate / CLC / Migration (DocSewa)",
            subtitle = "डिग्री, प्रोविजनल, माइग्रेशन व सर्टिफिकेट ऑनलाइन आवेदन",
            badge = "DocSewa",
            url = "https://docsewa.mungeruniversity.ac.in/"
        )
    )

    val MU_STATUS_LINKS: List<DirectStatusLink> = listOf(
        DirectStatusLink(
            id = "status_mu_result",
            label = "Check MU Result Status",
            url = "https://mungeruniversity.ac.in/page/Result"
        ),
        DirectStatusLink(
            id = "status_mu_docsewa",
            label = "Track CLC / Degree (DocSewa)",
            url = "https://docsewa.mungeruniversity.ac.in/"
        ),
        DirectStatusLink(
            id = "status_mu_umis",
            label = "UMIS Student Dashboard",
            url = "https://umismuslc.mungeruniversity.ac.in/"
        )
    )

    val MU_DOCUMENT_CHECKLIST: List<String> = listOf(
        "Munger University Registration Slip (पंजीयन पत्र) व MUID / Roll Number",
        "पिछले सेमेस्टर / पार्ट का एडमिट कार्ड व मार्कशीट की स्व-अभिप्रमाणित प्रति",
        "कॉलेज प्रवेश / परीक्षा शुल्क रसीद (Fee Receipt) व No-Dues क्लियरेंस",
        "आधार कार्ड, 2 पासपोर्ट साइज फोटो व सक्रिय मोबाइल नंबर",
        "CLC / Migration हेतु संबंधित कॉलेज से फॉरवर्डिंग आवेदन पत्र"
    )

    val MU_PRINTABLE_LETTERS: List<PrintableLetterShortcut> = listOf(
        PrintableLetterShortcut(
            id = "mu_print_clc",
            label = "CLC / TC आवेदन प्रिंट करें",
            templateId = TarapurFormTemplatesData.TEMPLATE_COLLEGE_MU,
            subTypeIndex = 0
        ),
        PrintableLetterShortcut(
            id = "mu_print_migration",
            label = "Migration / Provisional पत्र",
            templateId = TarapurFormTemplatesData.TEMPLATE_COLLEGE_MU,
            subTypeIndex = 1
        ),
        PrintableLetterShortcut(
            id = "mu_print_result",
            label = "Result सुधार आवेदन (A4)",
            templateId = TarapurFormTemplatesData.TEMPLATE_COLLEGE_MU,
            subTypeIndex = 2
        )
    )

    val YOJANA_PORTALS: List<OfficialPortalEntry> = listOf(
        OfficialPortalEntry(
            id = "seven_nishchay",
            titleHindi = "7 निश्चय — स्टूडेंट क्रेडिट कार्ड / KYP / SHA भत्ता",
            subtitle = "₹4 लाख शिक्षा ऋण, कुशल युवा कार्यक्रम व स्वयं सहायता भत्ता",
            badge = "7nishchay-yuvaupmission",
            url = "https://www.7nishchay-yuvaupmission.bihar.gov.in/"
        ),
        OfficialPortalEntry(
            id = "udyami",
            titleHindi = "मुख्यमंत्री उद्यमी योजना (₹10 लाख तक सहायता)",
            subtitle = "SC/ST, EBC, महिला व युवा स्वरोजगार व उद्योग सहायता",
            badge = "udyami.bihar.gov.in",
            url = "https://udyami.bihar.gov.in/"
        ),
        OfficialPortalEntry(
            id = "bihar_state_portal",
            titleHindi = "बिहार सरकार आधिकारिक पोर्टल (State Portal)",
            subtitle = "सभी सरकारी कल्याणकारी योजनाएँ, सूचनाएँ व विभागीय सेवाएँ",
            badge = "state.bihar.gov.in",
            url = "https://state.bihar.gov.in/"
        )
    )

    val YOJANA_STATUS_LINKS: List<DirectStatusLink> = listOf(
        DirectStatusLink(
            id = "status_7nishchay",
            label = "7 Nischay Application Status",
            url = "https://www.7nishchay-yuvaupmission.bihar.gov.in/"
        ),
        DirectStatusLink(
            id = "status_udyami",
            label = "Udyami Yojana Status / Login",
            url = "https://udyami.bihar.gov.in/"
        )
    )

    val YOJANA_DOCUMENT_CHECKLIST: List<String> = listOf(
        "आधार कार्ड, PAN कार्ड (उद्यमी योजना हेतु) व सक्रिय मोबाइल नंबर + ईमेल",
        "बिहार स्थायी निवास (RTPS), जाति प्रमाण-पत्र व अद्यतन आय प्रमाण-पत्र",
        "शैक्षणिक योग्यता: 10वीं / 12वीं मार्कशीट, कॉलेज बोनाफाइड व फी स्ट्रक्चर (7 निश्चय हेतु)",
        "DBT/NPCI सीडेड बचत/चालू बैंक खाता पासबुक (पिछले 6 माह का स्टेटमेंट यदि लागू हो)"
    )

    val SCHOLARSHIP_PORTALS: List<OfficialPortalEntry> = listOf(
        OfficialPortalEntry(
            id = "pms_bihar",
            titleHindi = "Bihar Post Matric Scholarship (PMS Online)",
            subtitle = "SC / ST / BC / EBC छात्रों की इंटर, स्नातक व तकनीकी छात्रवृत्ति",
            badge = "pmsonline.bihar.gov.in",
            url = "https://pmsonline.bihar.gov.in/"
        ),
        OfficialPortalEntry(
            id = "medhasoft",
            titleHindi = "MedhaSoft — प्रोत्साहन / साइकिल / पोशाक योजना",
            subtitle = "मैट्रिक/इंटर प्रथम श्रेणी प्रोत्साहन, कन्या उत्थान, साइकिल व पोशाक राशि",
            badge = "medhasoft.bihar.gov.in",
            url = "https://medhasoft.bihar.gov.in/"
        )
    )

    val SCHOLARSHIP_STATUS_LINKS: List<DirectStatusLink> = listOf(
        DirectStatusLink(
            id = "status_pms",
            label = "PMS Application & Payment Status",
            url = "https://pmsonline.bihar.gov.in/"
        ),
        DirectStatusLink(
            id = "status_medhasoft",
            label = "MedhaSoft Beneficiary Status",
            url = "https://medhasoft.bihar.gov.in/"
        )
    )

    val DBT_SEEDING_CHECKLIST: List<String> = listOf(
        "छात्र के अपने नाम से बैंक खाता हो (Joint Account से बचें)",
        "बैंक शाखा जाकर Aadhaar Seeding + NPCI DBT Mapper सक्रिय करवाएं (केवल KYC काफी नहीं)",
        "आधार कार्ड, बैंक खाता और 10वीं मार्कशीट में नाम व जन्मतिथि बिल्कुल एक समान हो",
        "अद्यतन RTPS आय, जाति व निवास प्रमाण-पत्र (1 वर्ष के भीतर बना हो)",
        "कॉलेज/स्कूल से मोहर लगा Bonafide Certificate एवं Fee Structure Receipt तैयार रखें"
    )
}
