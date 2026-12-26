package com.example.data

enum class LatestUpdatesFilter(val label: String) {
    ALL("All"),
    TARAPUR_MUNGER("Tarapur & Munger"),
    LAND_BHUMI("Jameen / Bhumi"),
    SCHOLARSHIP("Scholarship"),
    MUNGER_UNIV("Munger Univ"),
    BHARTI("Sarkari Bharti"),
    YOJANA("Sarkari Yojana")
}

data class OfficialUpdatePortalCard(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val badge: String,
    val officialDomain: String,
    val url: String,
    val deadlinePill: String? = null,
    val urgent: Boolean = false,
    val reminderNote: String? = null,
    val ctaLabel: String = "Open Official Portal"
)

object LatestBiharUpdatesData {

    // 0A. Tarapur Nagar Panchayat & Munger District Official Portals
    val TARAPUR_MUNGER_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "tarapur_np_official_portal",
            titleHindi = "Tarapur Nagar Panchayat — Official Notices & Wards (01–17)",
            subtitle = "तारापुर नगर पंचायत के ताज़ा नोटिस, Holding Tax, वार्ड विकास योजनाएँ, टेंडर व ऑनलाइन शिकायत सेवा।",
            badge = "Tarapur NP",
            officialDomain = "tarapurnagarpanchayat.in",
            url = "https://www.tarapurnagarpanchayat.in/",
            ctaLabel = "Open Tarapur NP Portal"
        ),
        OfficialUpdatePortalCard(
            id = "munger_nic_official_portal",
            titleHindi = "Munger District Official Portal (DM / SDO / Officers & Notices)",
            subtitle = "मुंगेर जिला प्रशासन के ताज़ा आदेश, Recruitment/Tenders, अधिकारी संपर्क (Who's Who) व जनहित सूचनाएँ।",
            badge = "Munger NIC",
            officialDomain = "munger.nic.in",
            url = "https://munger.nic.in/",
            ctaLabel = "Open Munger NIC Portal"
        )
    )

    // 0B. Bihar Bhumi, Bhu-Abhilekh & Companion Official Land Portals
    val LAND_BHUMI_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "bihar_bhumi_main_portal",
            titleHindi = "Bihar Bhumi — Dakhil-Kharij, Jamabandi, LPC & e-Mapi",
            subtitle = "ऑनलाइन दाखिल-खारिज (Mutation) आवेदन व स्टेटस, जमाबंदी पंजी, LPC एवं ऑनलाइन जमीन मापी (e-Mapi) नोटिस।",
            badge = "Bihar Bhumi",
            officialDomain = "biharbhumi.bihar.gov.in",
            url = "https://biharbhumi.bihar.gov.in/",
            ctaLabel = "Open Bihar Bhumi"
        ),
        OfficialUpdatePortalCard(
            id = "bihar_bhu_abhilekh_portal",
            titleHindi = "Bihar Bhu-Abhilekh — Khatiyan, Survey & Digital Land Records",
            subtitle = "डिजिटल खतियान (Khatiyan), रिवीजनल व कैडेस्ट्रल सर्वे अभिलेख एवं डिजिटल हस्ताक्षरित नकल प्राप्त करें।",
            badge = "Bhu-Abhilekh",
            officialDomain = "bhuabhilekh.bihar.gov.in",
            url = "https://bhuabhilekh.bihar.gov.in/bhu-lekh/",
            ctaLabel = "Open Bhu-Abhilekh"
        ),
        OfficialUpdatePortalCard(
            id = "apna_khata_ror_2025",
            titleHindi = "Apna Khata RoR 2025 (अपना खाता — खतियान देखें)",
            subtitle = "मुंगेर जिला / तारापुर अंचल के मौजा अनुसार खाता संख्या व खेसरा संख्या से अपना खाता (RoR) ऑनलाइन देखें।",
            badge = "RoR 2025",
            officialDomain = "land.bihar.gov.in",
            url = "https://land.bihar.gov.in/Ror2025/RoR.aspx",
            ctaLabel = "Open Apna Khata RoR"
        ),
        OfficialUpdatePortalCard(
            id = "bihar_bhunaksha_portal",
            titleHindi = "Bihar Bhu-Naksha (जमीन का डिजिटल नक्शा)",
            subtitle = "तारापुर अंचल के मौजा व प्लॉट संख्या के आधार पर अपनी जमीन का आधिकारिक भू-नक्शा (Map) देखें और डाउनलोड करें।",
            badge = "Bhu-Naksha",
            officialDomain = "bhunaksha.bihar.gov.in",
            url = "https://bhunaksha.bihar.gov.in/",
            ctaLabel = "Open Bhu-Naksha"
        ),
        OfficialUpdatePortalCard(
            id = "bihar_bhulagan_portal",
            titleHindi = "Bihar Bhu-Lagan (ऑनलाइन लगान व रसीद)",
            subtitle = "जमीन का ऑनलाइन मालगुजारी / लगान जमा करें, बकाया देखें एवं डिजिटल लगान रसीद तुरंत डाउनलोड करें।",
            badge = "Bhu-Lagan",
            officialDomain = "bhulagan.bihar.gov.in",
            url = "https://bhulagan.bihar.gov.in/",
            ctaLabel = "Open Bhu-Lagan"
        ),
        OfficialUpdatePortalCard(
            id = "parimarjan_plus_portal",
            titleHindi = "Parimarjan Plus (परिमार्जन प्लस — जमाबंदी सुधार)",
            subtitle = "ऑनलाइन जमाबंदी में नाम, खाता, खेसरा, रकबा या छूटी हुई जमाबंदी को ऑनलाइन सुधारने हेतु आधिकारिक पोर्टल।",
            badge = "Parimarjan Plus",
            officialDomain = "parimarjanplus.bihar.gov.in",
            url = "https://parimarjanplus.bihar.gov.in/",
            ctaLabel = "Open Parimarjan Plus"
        ),
        OfficialUpdatePortalCard(
            id = "dlrs_special_land_survey",
            titleHindi = "DLRS Bihar — Special Land Survey (विशेष भूमि सर्वेक्षण)",
            subtitle = "बिहार विशेष भूमि सर्वेक्षण (Prapatra-2 / 3(1) स्वघोषणा, वंशावली, सर्वे स्थिति व अमीन सूचनाएँ)।",
            badge = "DLRS Survey",
            officialDomain = "dlrs.bihar.gov.in",
            url = "https://dlrs.bihar.gov.in/services",
            ctaLabel = "Open DLRS Survey Portal"
        )
    )

    // 1. Bihar Scholarship (छात्रवृत्ति — Urgent Deadlines)
    val SCHOLARSHIP_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "azim_premji_scholarship_2026_27",
            titleHindi = "Azim Premji Scholarship 2026–27 (Round 2) — छात्राओं के लिए ₹30,000/वर्ष",
            subtitle = "सरकारी स्कूल से 10वीं व 12वीं पास छात्राओं (बिहार सहित) को 1st Year UG/Diploma कोर्स में ₹30,000/साल (2 किश्त × ₹15,000, कुल ₹1.5 लाख तक)। मेरिट, जाति या आय की कोई शर्त नहीं। आवेदन नि:शुल्क।",
            badge = "₹30,000 / YEAR",
            officialDomain = "azimpremjifoundation.org",
            url = "https://azimpremjifoundation.org/what-we-do/education/azim-premji-scholarship/applications/",
            deadlinePill = "Round 2: 10–31 Jan 2027",
            urgent = true,
            reminderNote = "2024/2025 कोहोर्ट रिन्यूअल की अंतिम तिथि 31 Dec 2026। WhatsApp सहायता: 9019960536 (Mon–Fri, 9 AM–5 PM)। (नोट: shikshamarg.in उपलब्ध न होने पर जानकारी आधिकारिक azimpremjifoundation.org से ली गई है।)",
            ctaLabel = "Open Azim Premji Portal"
        ),
        OfficialUpdatePortalCard(
            id = "bseb_intermediate_portal_2026",
            titleHindi = "BSEB Intermediate (12th व BBOSE) — Admit Card, Registration व Result",
            subtitle = "बिहार विद्यालय परीक्षा समिति (BSEB) का आधिकारिक इंटर पोर्टल: 12th BBOSE Dec 2026 Admit Card, सत्र 2025–27 व 2026–28 रजिस्ट्रेशन/परीक्षा, BBOSE 12th June 2026 Result व Scrutiny आवेदन।",
            badge = "BIHAR BOARD 12th",
            officialDomain = "intermediate.biharboardonline.com",
            url = "https://intermediate.biharboardonline.com/",
            deadlinePill = "BBOSE Admit Card Live",
            urgent = false,
            reminderNote = "सिर्फ आधिकारिक BSEB लिंक से ही एडमिट कार्ड, रिजल्ट व रजिस्ट्रेशन जांचें।",
            ctaLabel = "Open BSEB Inter Portal"
        ),
        OfficialUpdatePortalCard(
            id = "pms_bc_ebc_2026_27",
            titleHindi = "Bihar Post Matric Scholarship (BC / EBC 2026–27)",
            subtitle = "ऑनलाइन रजिस्ट्रेशन एवं फाइनल सबमिशन (Finalization) चालू है। समय रहते आवेदन व डॉक्यूमेंट अपलोड पूरा करें।",
            badge = "URGENT DEADLINE",
            officialDomain = "pmsonline.bihar.gov.in",
            url = "https://pmsonline.bihar.gov.in/",
            deadlinePill = "12 Nov – 30 Nov 2026",
            urgent = true,
            reminderNote = "जरूरी निर्देश: केवल बैंक KYC काफी नहीं है — अपने बैंक खाते में Aadhaar-Bank NPCI DBT Seeding सक्रिय होना अनिवार्य है, वरना छात्रवृत्ति राशि अटक सकती है।",
            ctaLabel = "Apply / Finalize on PMS Online"
        ),
        OfficialUpdatePortalCard(
            id = "medhasoft_bihar_2026",
            titleHindi = "MedhaSoft Bihar (2026) — 10वीं प्रोत्साहन व DBT स्टेटस",
            subtitle = "10th Pass Protsahan Yojana 2026 रजिस्ट्रेशन एवं कक्षा 9–12 साइकिल, पोशाक व छात्रवृत्ति DBT भुगतान स्थिति जांचें।",
            badge = "DBT & PROTSAHAN 2026",
            officialDomain = "medhasoft.bihar.gov.in",
            url = "https://medhasoft.bihar.gov.in/",
            deadlinePill = "2026 Registration & DBT Check",
            urgent = false,
            reminderNote = "खाता छात्र के नाम से हो और आधार-बैंक NPCI मैपर से सीडेड हो।",
            ctaLabel = "Open MedhaSoft Portal"
        )
    )

    // 2. Munger University (मुंगेर विश्वविद्यालय — Live Notices)
    val MUNGER_UNIVERSITY_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "mu_live_umis",
            titleHindi = "UMIS Exam Form & Admission Portal",
            subtitle = "UG / PG एडमिशन, रजिस्ट्रेशन, परीक्षा फॉर्म (Exam Form), एडमिट कार्ड एवं ऑनलाइन शुल्क जमा करें।",
            badge = "UMIS Portal",
            officialDomain = "umismuslc.mungeruniversity.ac.in",
            url = "https://umismuslc.mungeruniversity.ac.in/",
            ctaLabel = "Open UMIS Portal"
        ),
        OfficialUpdatePortalCard(
            id = "mu_live_all_notifications",
            titleHindi = "Munger University — All Official Notifications",
            subtitle = "विश्वविद्यालय की सभी ताज़ा सूचनाएँ, परीक्षा कार्यक्रम (Routine), फॉर्म तिथि व कॉलेज नोटिस देखें।",
            badge = "Live Notices",
            officialDomain = "mungeruniversity.ac.in",
            url = "https://mungeruniversity.ac.in/AllNotification",
            ctaLabel = "View All Notifications"
        ),
        OfficialUpdatePortalCard(
            id = "mu_live_results",
            titleHindi = "Munger University Results (परीक्षा परिणाम)",
            subtitle = "सेमेस्टर व पार्ट वाइज आधिकारिक रिजल्ट, मार्कशीट एवं TR लिस्ट सीधे डाउनलोड करें।",
            badge = "Results",
            officialDomain = "mungeruniversity.ac.in",
            url = "https://mungeruniversity.ac.in/page/Result",
            ctaLabel = "Check Results"
        ),
        OfficialUpdatePortalCard(
            id = "mu_live_docsewa",
            titleHindi = "Online Certificates / CLC / Migration (DocSewa)",
            subtitle = "डिग्री सर्टिफिकेट, प्रोविजनल, माइग्रेशन व CLC हेतु ऑनलाइन आवेदन और स्टेटस ट्रैकिंग।",
            badge = "DocSewa",
            officialDomain = "docsewa.mungeruniversity.ac.in",
            url = "https://docsewa.mungeruniversity.ac.in/",
            ctaLabel = "Open DocSewa"
        )
    )

    // 3. Bihar & All-India Sarkari Bharti (सरकारी भर्ती)
    val SARKARI_BHARTI_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "uiic_assistant_2026",
            titleHindi = "UIIC Assistant Recruitment 2026 — 400 स्थायी पद (Bihar: 1 UR)",
            subtitle = "United India Insurance Co. Ltd. (Advt HO:HRM:REC:ASST:1:2026): कुल 400 पद (27 राज्य/UT; TN 83, Kerala 58, Rajasthan 51, Bihar 1 UR)। योग्यता: किसी विषय में Graduation (30.11.2026 तक) + क्षेत्रीय भाषा। आयु: 21–30 वर्ष। शुल्क: Gen ₹1,000+GST / SC-ST-PwBD ₹250+GST। वेतन: लगभग ₹50,000/माह (मेट्रो)। चयन: Prelims (संभावित 20 Feb 2027), Mains, Language Test।",
            badge = "APPLY OPEN • 400 POSTS",
            officialDomain = "uiic.co.in",
            url = "https://uiic.co.in/",
            deadlinePill = "26 Dec 2026 – 14 Jan 2027",
            urgent = true,
            reminderNote = "आवेदन केवल एक State/UT के लिए कर सकते हैं। (Ref: biharhelp.in • आवेदन आधिकारिक uiic.co.in / IBPS लिंक से करें।)",
            ctaLabel = "Open UIIC Official Site"
        ),
        OfficialUpdatePortalCard(
            id = "sebi_grade_a_2026_27",
            titleHindi = "SEBI Grade A (Assistant Manager) 2026–27 — 184 पद (7 Streams)",
            subtitle = "Securities & Exchange Board of India (Advance Notice 23 Dec 2026): कुल 184 पद — General (125), Legal (26), IT (10), Research (10), Official Language (5), Electrical (4), Civil (4)। अधिकतम आयु: 30 वर्ष (31 Dec 2026 को)। शुल्क: UR/OBC/EWS ₹1,000+टैक्स, SC/ST/PwBD ₹100+टैक्स। बेसिक सैलरी ₹62,500 (ग्रॉस ~₹1.93L मुंबई बिना आवास)। चयन: Phase I, II व Interview।",
            badge = "ADVANCE NOTICE • 184",
            officialDomain = "sebi.gov.in",
            url = "https://www.sebi.gov.in/",
            deadlinePill = "Apply Scheduled: 29 Jan 2027",
            urgent = false,
            reminderNote = "विस्तृत नोटिफिकेशन व अंतिम तिथि 29 Jan 2027 को आधिकारिक sebi.gov.in पर आएगी। (Ref: biharhelp.in)",
            ctaLabel = "Open SEBI Careers Portal"
        ),
        OfficialUpdatePortalCard(
            id = "btsc_latest_updates",
            titleHindi = "BTSC — ताज़ा अपडेट्स (Latest Updates)",
            subtitle = "बिहार तकनीकी सेवा आयोग की नवीनतम सूचनाएँ, काउंसलिंग लिस्ट, एडमिट कार्ड व आवश्यक नोटिस।",
            badge = "BTSC Updates",
            officialDomain = "btsc.bihar.gov.in",
            url = "https://btsc.bihar.gov.in/latest-update",
            ctaLabel = "Open BTSC Latest Updates"
        ),
        OfficialUpdatePortalCard(
            id = "btsc_recruitments",
            titleHindi = "BTSC — सक्रिय भर्तियाँ (Recruitments)",
            subtitle = "बिहार तकनीकी सेवा आयोग के सभी आधिकारिक भर्ती विज्ञापन व ऑनलाइन आवेदन लिंक।",
            badge = "BTSC Bharti",
            officialDomain = "btsc.bihar.gov.in",
            url = "https://btsc.bihar.gov.in/recruitment",
            ctaLabel = "Open BTSC Recruitments"
        ),
        OfficialUpdatePortalCard(
            id = "bpsc_official_updates",
            titleHindi = "BPSC — बिहार लोक सेवा आयोग",
            subtitle = "संयुक्त प्रतियोगी परीक्षा (CCE), शिक्षक भर्ती (TRE), परीक्षा कैलेंडर, विज्ञापन व रिजल्ट।",
            badge = "BPSC Official",
            officialDomain = "bpsc.bihar.gov.in",
            url = "https://bpsc.bihar.gov.in/",
            ctaLabel = "Open BPSC Portal"
        ),
        OfficialUpdatePortalCard(
            id = "bssc_official_updates",
            titleHindi = "BSSC — बिहार कर्मचारी चयन आयोग",
            subtitle = "इंटर स्तरीय, स्नातक स्तरीय (CGL), लिपिक व विभिन्न विभागीय भर्ती नोटिस व परिणाम।",
            badge = "BSSC Official",
            officialDomain = "bssc.bihar.gov.in",
            url = "https://bssc.bihar.gov.in/",
            ctaLabel = "Open BSSC Portal"
        ),
        OfficialUpdatePortalCard(
            id = "csbc_bihar_police_updates",
            titleHindi = "CSBC — बिहार पुलिस सिपाही भर्ती नोटिस",
            subtitle = "केंद्रीय चयन पर्षद (सिपाही भर्ती) के ताज़ा विज्ञापन, PET तिथि, एडमिट कार्ड व रिजल्ट।",
            badge = "Bihar Police",
            officialDomain = "csbc.bihar.gov.in",
            url = "https://csbc.bihar.gov.in/NewsGroup.htm",
            ctaLabel = "Open CSBC Notices"
        )
    )

    // 4. Bihar & Central Sarkari Yojana (सरकारी योजनाएं व आधिकारिक अपडेट)
    val SARKARI_YOJANA_UPDATES: List<OfficialUpdatePortalCard> = listOf(
        OfficialUpdatePortalCard(
            id = "fooddeptgoi_official_x_post",
            titleHindi = "खाद्य एवं सार्वजनिक वितरण विभाग (@fooddeptgoi) — आधिकारिक पोस्ट",
            subtitle = "भारत सरकार के उपभोक्ता मामले, खाद्य एवं सार्वजनिक वितरण विभाग (DFPD / NFSA) का आधिकारिक X पोस्ट। (नोट: X लॉगिन-वॉल के कारण पोस्ट का टेक्स्ट ऑटो-प्रीव्यू नहीं हो पाया — पूरा अपडेट देखने के लिए नीचे खोलें।)",
            badge = "GOVT X POST",
            officialDomain = "x.com/fooddeptgoi",
            url = "https://x.com/fooddeptgoi/status/2136823300928180653?Ob=qXqMWjPvX1Gpx45BRr0&s=19",
            reminderNote = "आधिकारिक राशन/DFPD वेबसाइट: dfpd.gov.in व nfsa.gov.in",
            ctaLabel = "Open Official @fooddeptgoi Post"
        ),
        OfficialUpdatePortalCard(
            id = "udyami_yojana_official",
            titleHindi = "मुख्यमंत्री उद्यमी योजना (Mukhyamantri Udyami Yojana)",
            subtitle = "बिहार के युवा, महिला, SC/ST एवं EBC उद्यमियों को स्वरोजगार व उद्योग स्थापित करने हेतु ₹10 लाख तक सहायता व प्रशिक्षण।",
            badge = "₹10 लाख सहायता",
            officialDomain = "udyami.bihar.gov.in",
            url = "https://udyami.bihar.gov.in/",
            ctaLabel = "Open Udyami Portal"
        ),
        OfficialUpdatePortalCard(
            id = "seven_nischay_yuva_mission",
            titleHindi = "7 निश्चय युवा मिशन — Student Credit Card / KYP / SHA",
            subtitle = "बिहार स्टूडेंट क्रेडिट कार्ड (₹4 लाख शिक्षा ऋण), कुशल युवा कार्यक्रम (KYP) एवं मुख्यमंत्री निश्चय स्वयं सहायता भत्ता (SHA)।",
            badge = "7 Nischay Yuva",
            officialDomain = "7nishchay-yuvaupmission.bihar.gov.in",
            url = "https://www.7nishchay-yuvaupmission.bihar.gov.in/",
            ctaLabel = "Open 7 Nischay Portal"
        )
    )
}
