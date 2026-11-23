package com.example.data

data class LocalGovtServiceEntry(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val category: String,
    val officeName: String,
    val officeAddress: String,
    val contactOfficer: String,
    val contactPhone: String?,
    val contactEmail: String?,
    val processingSummary: String,
    val requirements: List<String>,
    val officialFormLabel: String,
    val officialFormUrl: String,
    val secondaryFormLabel: String? = null,
    val secondaryFormUrl: String? = null,
    val searchKeywords: String,
    val shikayatSubject: String,
    val shikayatProblemHint: String
)

object SarkariServiceDirectoryData {

    val CATEGORIES = listOf(
        "All",
        "RTPS & Certs",
        "Land & Revenue",
        "Welfare & Ration",
        "Civic & Utilities",
        "Grievance & RTI"
    )

    val SERVICES: List<LocalGovtServiceEntry> = listOf(
        LocalGovtServiceEntry(
            id = "rtps_caste_income_res",
            titleHindi = "जाति, आय एवं निवास प्रमाण-पत्र",
            titleEnglish = "Caste, Income & Residence Certificate (RTPS)",
            category = "RTPS & Certs",
            officeName = "RTPS Counter / Block Office Tarapur",
            officeAddress = "प्रखंड कार्यालय, तारापुर, मुंगेर - 813221",
            contactOfficer = "BDO / CO Tarapur (प्रखंड विकास / अंचल कार्यालय)",
            contactPhone = "9031071641",
            contactEmail = "bdo.tar-mg-bih@nic.in",
            processingSummary = "10 कार्यदिवस • ऑनलाइन मुफ्त (RTPS)",
            requirements = listOf(
                "आधार कार्ड (मोबाइल नंबर से लिंक)",
                "पासपोर्ट साइज फोटो व स्व-घोषणा पत्र (Form-I)",
                "जाति सत्यापन हेतु खतियान / जमीन रसीद या परिवार प्रमाण",
                "सक्रिय मोबाइल नंबर व ईमेल (OTP एवं PDF डाउनलोड हेतु)"
            ),
            officialFormLabel = "Official RTPS Apply Form",
            officialFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            secondaryFormLabel = "CO Contact / Track",
            secondaryFormUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            searchKeywords = "jati jaati caste income aay niwas residential domicile praman patra certificate rtps serviceplus bdo co",
            shikayatSubject = "जाति / आय / निवास प्रमाण-पत्र आवेदन (RTPS) में देरी के संबंध में शिकायत",
            shikayatProblemHint = "मेरा RTPS जाति/आय/निवास प्रमाण-पत्र आवेदन निर्धारित समय-सीमा के बाद भी लंबित है। कृपया शीघ्र निर्गत करने की कृपा करें।"
        ),
        LocalGovtServiceEntry(
            id = "rtps_ncl_ews",
            titleHindi = "NCL (OBC) एवं EWS प्रमाण-पत्र",
            titleEnglish = "Non-Creamy Layer & EWS Asset Certificate",
            category = "RTPS & Certs",
            officeName = "Anchal & SDO Office Tarapur",
            officeAddress = "अंचल / अनुमंडल कार्यालय, तारापुर, मुंगेर - 813221",
            contactOfficer = "SDM / CO Tarapur",
            contactPhone = "9473191395",
            contactEmail = "sdotrp@gmail.com",
            processingSummary = "21 कार्यदिवस • छात्रवृत्ति व नौकरी हेतु",
            requirements = listOf(
                "पूर्व से निर्गत निवास, जाति व आय प्रमाण-पत्र की प्रति",
                "आधार कार्ड एवं स्व-घोषणा शपथ पत्र",
                "EWS हेतु परिवार की कुल वार्षिक आय ₹8 लाख से कम व जमीन विवरण",
                "MeriPehchaan / ServicePlus लॉगिन आईडी"
            ),
            officialFormLabel = "Apply NCL / EWS Form",
            officialFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "ncl non creamy layer obc ews income asset reservation scholarship job sdm co rtps",
            shikayatSubject = "NCL / EWS प्रमाण-पत्र सत्यापन एवं निर्गमन में देरी संबंधी आवेदन",
            shikayatProblemHint = "मेरा NCL / EWS प्रमाण-पत्र आवेदन अंचल एवं अनुमंडल स्तर पर लंबित है। परीक्षा/प्रवेश हेतु इसकी तत्काल आवश्यकता है।"
        ),
        LocalGovtServiceEntry(
            id = "rtps_character",
            titleHindi = "आचरण प्रमाण-पत्र (पुलिस सत्यापन)",
            titleEnglish = "Character Certificate (Home Department)",
            category = "RTPS & Certs",
            officeName = "SDPO Office & Tarapur Thana / RTPS",
            officeAddress = "अनुमंडल पुलिस कार्यालय / थाना तारापुर, मुंगेर - 813221",
            contactOfficer = "SDPO Tarapur (अनुमंडल पुलिस पदाधिकारी)",
            contactPhone = "9031828104",
            contactEmail = "sdpo.tarapur-mgr@gov.in",
            processingSummary = "14 कार्यदिवस • पुलिस वेरिफिकेशन सहित",
            requirements = listOf(
                "आधार कार्ड व पिछले 2 वर्षों का आवासीय विवरण",
                "पासपोर्ट साइज फोटो (हस्ताक्षरित)",
                "निवास प्रमाण-पत्र संख्या एवं चालू मोबाइल नंबर",
                "थाना सत्यापन के समय मूल पहचान पत्र साथ रखें"
            ),
            officialFormLabel = "Character Cert Online Form",
            officialFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "character acharan police verification conduct certificate home department sdpo thana job tender",
            shikayatSubject = "आचरण प्रमाण-पत्र के पुलिस सत्यापन में देरी के संबंध में निवेदन",
            shikayatProblemHint = "मेरा आचरण प्रमाण-पत्र आवेदन पुलिस सत्यापन हेतु लंबित है। कृपया शीघ्र सत्यापन रिपोर्ट अग्रेषित करने की कृपा करें।"
        ),
        LocalGovtServiceEntry(
            id = "birth_death_cert",
            titleHindi = "जन्म एवं मृत्यु प्रमाण-पत्र",
            titleEnglish = "Birth & Death Registration (CRS / RTPS)",
            category = "RTPS & Certs",
            officeName = "Block Office / Nagar Panchayat Tarapur",
            officeAddress = "प्रखंड कार्यालय / नगर पंचायत भवन, तारापुर - 813221",
            contactOfficer = "BDO / Executive Officer Tarapur",
            contactPhone = "9031071641",
            contactEmail = "bdo.tar-mg-bih@nic.in",
            processingSummary = "21 दिन के भीतर मुफ्त • >1 वर्ष पर SDO आदेश",
            requirements = listOf(
                "अस्पताल डिस्चार्ज स्लिप / जन्म-मृत्यु सूचना प्रपत्र",
                "माता-पिता या आवेदक/मृतक का आधार कार्ड",
                "आंगनवाड़ी सेविका / चौकीदार / वार्ड पार्षद सत्यापन",
                "21 दिन से अधिक देरी पर नोटरी/कार्यपालक दंडाधिकारी शपथ पत्र"
            ),
            officialFormLabel = "RTPS Birth/Death Form",
            officialFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "birth death janm janam mrityu registration crs hospital affidavit sdo nagar panchayat",
            shikayatSubject = "जन्म / मृत्यु प्रमाण-पत्र पंजीकरण एवं निर्गमन में देरी की शिकायत",
            shikayatProblemHint = "सभी दस्तावेजों सहित जन्म/मृत्यु प्रमाण-पत्र आवेदन जमा करने के बावजूद अभी तक प्रमाण-पत्र जारी नहीं हुआ है।"
        ),
        LocalGovtServiceEntry(
            id = "bhumi_mutation",
            titleHindi = "दाखिल-खारिज (जमीन म्यूटेशन)",
            titleEnglish = "Online Land Mutation & Appeal (Bihar Bhumi)",
            category = "Land & Revenue",
            officeName = "Anchal Office (CO) & DCLR Tarapur",
            officeAddress = "अंचल कार्यालय (ब्लॉक ऑफिस), तारापुर, मुंगेर - 813221",
            contactOfficer = "CO Tarapur (अंचलाधिकारी) / DCLR Tarapur",
            contactPhone = "9031671394",
            contactEmail = "cotarapur4@gmail.com",
            processingSummary = "35–75 कार्यदिवस • DCLR में अपील विकल्प",
            requirements = listOf(
                "पंजीकृत केवाला (Sale Deed) / बंटवारा / वंशावली PDF",
                "विक्रेता की पुरानी जमाबंदी व अद्यतन भू-लगान रसीद",
                "क्रेता व विक्रेता का आधार कार्ड व सक्रिय मोबाइल नंबर",
                "चौहद्दी (Boundary), खाता-खेसरा एवं सही रकबा विवरण"
            ),
            officialFormLabel = "Online Mutation Form",
            officialFormUrl = JameenDirectoryData.BIHAR_BHUMI_URL,
            secondaryFormLabel = "DCLR / Records (Bhu-Abhilekh)",
            secondaryFormUrl = JameenDirectoryData.BHU_ABHILEKH_URL,
            searchKeywords = "mutation dakhil kharij jameen land registry kewala co dclr anchal jamabandi bihar bhumi",
            shikayatSubject = "दाखिल-खारिज (Mutation) वाद के शीघ्र निष्पादन हेतु आवेदन",
            shikayatProblemHint = "मेरा दाखिल-खारिज वाद अंचल कार्यालय तारापुर में निर्धारित समय से अधिक समय से लंबित है। कृपया जांच कर स्वीकृत करें।"
        ),
        LocalGovtServiceEntry(
            id = "bhumi_parimarjan_lagan",
            titleHindi = "परिमार्जन प्लस व ऑनलाइन भू-लगान",
            titleEnglish = "Jamabandi Correction & Online Lagan Receipt",
            category = "Land & Revenue",
            officeName = "Anchal Office (Revenue Officer), Tarapur",
            officeAddress = "अंचल कार्यालय (ब्लॉक ऑफिस), तारापुर, मुंगेर - 813221",
            contactOfficer = "CO / RO Tarapur",
            contactPhone = "9031671394",
            contactEmail = "cotarapur4@gmail.com",
            processingSummary = "डिजिटल जमाबंदी सुधार व तत्काल रसीद",
            requirements = listOf(
                "ऑनलाइन जमाबंदी संख्या (भाग वर्तमान / पृष्ठ संख्या)",
                "मूल खतियान या केवाला व पुरानी लगान रसीद की स्कैन प्रति",
                "नाम/खाता/खेसरा/रकबा त्रुटि सुधार हेतु स्व-घोषणा व शपथ पत्र",
                "ऑनलाइन लगान भुगतान हेतु UPI / नेट बैंकिंग / कार्ड"
            ),
            officialFormLabel = "Parimarjan Plus Form",
            officialFormUrl = JameenDirectoryData.PARIMARJAN_PLUS_URL,
            secondaryFormLabel = "Pay Online Lagan",
            secondaryFormUrl = JameenDirectoryData.BHU_LAGAN_URL,
            searchKeywords = "parimarjan plus jamabandi sudhar correction lagan rasid receipt bhu lagan khata khesra rakba",
            shikayatSubject = "परिमार्जन प्लस / जमाबंदी एवं लगान रसीद सुधार के संबंध में आवेदन",
            shikayatProblemHint = "मेरी जमाबंदी में खाता/खेसरा/रकबा या नाम में त्रुटि है जिसके लिए परिमार्जन आवेदन किया गया है। कृपया शीघ्र सुधार करें।"
        ),
        LocalGovtServiceEntry(
            id = "bhumi_khatiyan_survey",
            titleHindi = "खतियान, भू-नक्शा व भूमि सर्वेक्षण (DLRS)",
            titleEnglish = "RoR Khatiyan, Bhu-Naksha & Bihar Land Survey",
            category = "Land & Revenue",
            officeName = "Tarapur Anchal & Special Survey Camp",
            officeAddress = "अंचल कार्यालय / विशेष सर्वेक्षण शिविर, तारापुर - 813221",
            contactOfficer = "CO / DCLR Tarapur",
            contactPhone = "9031671380",
            contactEmail = "dclrtrp@gmail.com",
            processingSummary = "Prapatra-2 / 3(1) स्व-घोषणा व नक्शा",
            requirements = listOf(
                "प्रपत्र-2 (रैयत द्वारा स्व-घोषणा) एवं प्रपत्र-3(1) वंशावली",
                "खतियान / केवाला / दानपत्र एवं अद्यतन लगान रसीद की छायाप्रति",
                "रैयत का आधार कार्ड, मोबाइल नंबर व मौजा-थाना संख्या",
                "अमीन मापी हेतु आवेदन व चौहद्दी विवरण"
            ),
            officialFormLabel = "Check RoR / Khatiyan",
            officialFormUrl = JameenDirectoryData.APNA_KHATA_ROR_URL,
            secondaryFormLabel = "DLRS Land Survey Form",
            secondaryFormUrl = JameenDirectoryData.DLRS_SURVEY_URL,
            searchKeywords = "khatiyan ror apna khata bhu naksha map survey dlrs prapatra 2 vanshavali amin mapi",
            shikayatSubject = "भूमि सर्वेक्षण / खतियान एवं मापी कार्य में सहयोग एवं सुधार हेतु आवेदन",
            shikayatProblemHint = "हमारे मौजा में खतियान/नक्शा या विशेष भूमि सर्वेक्षण (Prapatra-2) से संबंधित रिकॉर्ड के सत्यापन में सहायता की आवश्यकता है।"
        ),
        LocalGovtServiceEntry(
            id = "ration_epds",
            titleHindi = "नया राशन कार्ड व नाम जोड़ना/हटाना",
            titleEnglish = "Ration Card Application & Dealer Monitoring (ePDS)",
            category = "Welfare & Ration",
            officeName = "RTPS / Block Supply & SDO Office Tarapur",
            officeAddress = "अनुमंडल कार्यालय (SDO) / प्रखंड कार्यालय, तारापुर - 813221",
            contactOfficer = "SDM Tarapur / Ration Helpline 1967",
            contactPhone = "1967",
            contactEmail = "sdotrp@gmail.com",
            processingSummary = "ई-KYC अनिवार्य • डीलर शिकायत 1967 / SDM",
            requirements = listOf(
                "परिवार के सभी सदस्यों का आधार कार्ड व ई-KYC",
                "परिवार की महिला मुखिया की बैंक पासबुक व निवास प्रमाण-पत्र",
                "आय प्रमाण-पत्र व पूरे परिवार की एक साथ रंगीन फोटो",
                "नाम हटाने/सुधार हेतु मृत्यु/विवाह प्रमाण-पत्र (यदि लागू हो)"
            ),
            officialFormLabel = "ePDS Bihar Portal",
            officialFormUrl = "https://epds.bihar.gov.in/",
            secondaryFormLabel = "Apply via RTPS",
            secondaryFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "ration card epds aepds dealer kotedar anaj food consumer sdm 1967 member add delete ekyc",
            shikayatSubject = "राशन कार्ड आवेदन / डीलर द्वारा राशन वितरण में अनियमितता की शिकायत",
            shikayatProblemHint = "राशन कार्ड आवेदन लंबे समय से लंबित है अथवा पीडीएस डीलर द्वारा निर्धारित मात्रा से कम राशन दिया जा रहा है।"
        ),
        LocalGovtServiceEntry(
            id = "social_pension",
            titleHindi = "सामाजिक सुरक्षा पेंशन (वृद्धा/विधवा/दिव्यांग)",
            titleEnglish = "Old Age, Widow & Disability Pension Scheme",
            category = "Welfare & Ration",
            officeName = "Block Office (Social Security Cell), Tarapur",
            officeAddress = "प्रखंड कार्यालय, तारापुर, मुंगेर - 813221",
            contactOfficer = "BDO Tarapur (प्रखंड विकास पदाधिकारी)",
            contactPhone = "9031071641",
            contactEmail = "bdo.tar-mg-bih@nic.in",
            processingSummary = "₹400–₹500/माह DBT • ई-लाभार्थी KYC",
            requirements = listOf(
                "आधार कार्ड (वृद्धावस्था हेतु आयु 60+ वर्ष) व वोटर आईडी",
                "DBT / NPCI आधार सीडेड बैंक खाता पासबुक",
                "विधवा पेंशन हेतु पति का मृत्यु प्रमाण-पत्र",
                "दिव्यांग पेंशन हेतु कम से कम 40% दिव्यांगता प्रमाण-पत्र (UDID)"
            ),
            officialFormLabel = "Apply / RTPS Pension",
            officialFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "pension vriddha old age vidhwa widow divyang disability social security elabharthi bdo dbt npci",
            shikayatSubject = "सामाजिक सुरक्षा पेंशन (वृद्धा/विधवा/दिव्यांग) भुगतान एवं स्वीकृति संबंधी शिकायत",
            shikayatProblemHint = "मेरी सामाजिक सुरक्षा पेंशन स्वीकृति / किस्त भुगतान कई महीनों से रुका हुआ है। कृपया सत्यापन कर पेंशन चालू कराएं।"
        ),
        LocalGovtServiceEntry(
            id = "kisan_dbt",
            titleHindi = "किसान पंजीकरण, PM-KISAN व कृषि अनुदान",
            titleEnglish = "Farmer Registration, Seed/Diesel Subsidy (DBT)",
            category = "Welfare & Ration",
            officeName = "Block Agriculture Office & DBT Bihar",
            officeAddress = "प्रखंड कृषि कार्यालय (ब्लॉक परिसर), तारापुर - 813221",
            contactOfficer = "Kisan Call Center / BDO Tarapur",
            contactPhone = "18001801551",
            contactEmail = "bdo.tar-mg-bih@nic.in",
            processingSummary = "किसान ID • बीज/डीजल व फसल सहायता",
            requirements = listOf(
                "आधार कार्ड (मोबाइल लिंक अनिवार्य) व फार्मर रजिस्ट्रेशन ID",
                "अद्यतन भू-लगान रसीद / LPC / वंशावली या बटाईदार स्व-घोषणा",
                "NPCI लिंक बैंक पासबुक (DBT भुगतान हेतु)",
                "योजना अनुसार खसरा/रकबा एवं बोई गई फसल विवरण"
            ),
            officialFormLabel = "DBT Agriculture Form",
            officialFormUrl = "https://dbtagriculture.bihar.gov.in/",
            searchKeywords = "kisan farmer dbt agriculture pm kisan subsidy diesel seed pacs dhaan bdo krishi",
            shikayatSubject = "किसान अनुदान / कृषि पंजीकरण सत्यापन के संबंध में आवेदन",
            shikayatProblemHint = "मेरा किसान पंजीकरण / कृषि अनुदान (बीज/डीजल/इनपुट सब्सिडी) का आवेदन सत्यापन हेतु लंबित है। कृपया शीघ्र निस्तारण करें।"
        ),
        LocalGovtServiceEntry(
            id = "pm_awas_mnrega",
            titleHindi = "PM आवास योजना (ग्रामीण) व मनरेगा जॉब कार्ड",
            titleEnglish = "Housing Assistance, MNREGA Job Card & Panchayat",
            category = "Welfare & Ration",
            officeName = "Block & Gram Panchayat Office, Tarapur",
            officeAddress = "प्रखंड विकास / पंचायत समिति कार्यालय, तारापुर - 813221",
            contactOfficer = "BDO / BPRO Tarapur",
            contactPhone = "9031071641",
            contactEmail = "bdo.tar-mg-bih@nic.in",
            processingSummary = "ग्राम सभा / पंचायत सचिव सत्यापन आधारित",
            requirements = listOf(
                "आधार कार्ड, जॉब कार्ड संख्या (मनरेगा) व परिवार विवरण",
                "NPCI लिंक बैंक पासबुक व पासपोर्ट फोटो",
                "कच्चे मकान / भूमिहीन होने की स्थिति में निवास प्रमाण व जियो-टैग फोटो",
                "ग्राम सभा प्राथमिकता सूची / आवास प्लस सर्वे विवरण"
            ),
            officialFormLabel = "File Grievance (Lok Shikayat)",
            officialFormUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            secondaryFormLabel = "Bihar Sahyog Portal",
            secondaryFormUrl = SarkariSevaData.SAHYOG_PORTAL_URL,
            searchKeywords = "pm awas house housing mnrega job card majdoori gram panchayat bdo bpro mukhiya sachiv",
            shikayatSubject = "प्रधानमंत्री आवास योजना / मनरेगा मजदूरी एवं जॉब कार्ड संबंधी शिकायत",
            shikayatProblemHint = "हमारे पंचायत में PM आवास योजना किस्त / मनरेगा मजदूरी भुगतान या जॉब कार्ड कार्य में समस्या आ रही है।"
        ),
        LocalGovtServiceEntry(
            id = "tarapur_np_civic",
            titleHindi = "तारापुर नगर पंचायत — होल्डिंग टैक्स व वार्ड शिकायत",
            titleEnglish = "Tarapur Nagar Panchayat (17 Wards Civic & Tax)",
            category = "Civic & Utilities",
            officeName = "Nagar Panchayat Bhawan, Tarapur",
            officeAddress = "नगर पंचायत भवन, मुख्य मार्ग, तारापुर, मुंगेर - 813221",
            contactOfficer = "Executive Officer (कार्यपालक पदाधिकारी)",
            contactPhone = "+919401674074",
            contactEmail = "contact@np-tarapur.org.in",
            processingSummary = "Mon–Sat 10 AM – 5 PM • Call & WhatsApp",
            requirements = listOf(
                "वार्ड संख्या (1 से 17), मोहल्ला एवं नजदीकी लैंडमार्क",
                "होल्डिंग / प्रॉपर्टी टैक्स हेतु पुराना रसीद या मालिक का आधार व केवाला",
                "नाला, स्ट्रीट लाइट, कचरा या नल-जल शिकायत हेतु लोकेशन फोटो (यदि उपलब्ध हो)",
                "शिकायत ट्रैकिंग हेतु मोबाइल नंबर / शिकायत संख्या"
            ),
            officialFormLabel = "NP Online Grievance Form",
            officialFormUrl = "https://www.tarapurnagarpanchayat.in/grievance",
            secondaryFormLabel = "Holding Tax / Ward Search",
            secondaryFormUrl = "https://www.tarapurnagarpanchayat.in/property/search",
            searchKeywords = "nagar panchayat tarapur 17 ward holding tax property water nal jal drain naala street light kachra",
            shikayatSubject = "तारापुर नगर पंचायत वार्ड नागरिक समस्या के समाधान हेतु शिकायत",
            shikayatProblemHint = "तारापुर नगर पंचायत के हमारे वार्ड में पानी/नाला/सफाई/स्ट्रीट लाइट की समस्या है। कृपया शीघ्र समाधान कराएं।"
        ),
        LocalGovtServiceEntry(
            id = "sbpdcl_bijli",
            titleHindi = "बिजली नया कनेक्शन, स्मार्ट मीटर व फॉल्ट शिकायत",
            titleEnglish = "SBPDCL Electricity Connection, Bill & Power Outage",
            category = "Civic & Utilities",
            officeName = "SBPDCL Supply Sub-Division, Tarapur",
            officeAddress = "विद्युत आपूर्ति अवर प्रमंडल, तारापुर, मुंगेर",
            contactOfficer = "SBPDCL Helpline 1912 / PGRO Escalation",
            contactPhone = "1912",
            contactEmail = "pgrotarapur01@gmail.com",
            processingSummary = "24x7 फॉल्ट हेल्पलाइन 1912 • 1800-202-2813",
            requirements = listOf(
                "उपभोक्ता संख्या (Consumer ID / CA Number) या स्मार्ट मीटर नंबर",
                "नए कनेक्शन हेतु आधार कार्ड, फोटो एवं स्वामित्व प्रमाण (रसीद/किरायानामा)",
                "गलत बिल या मीटर खराबी हेतु पिछले बिल की प्रति व मीटर रीडिंग फोटो",
                "पावर कट SMS हेतु पंजीकृत मोबाइल नंबर"
            ),
            officialFormLabel = "SBPDCL Online Complaint",
            officialFormUrl = "https://www.sbpdcl.co.in/ComplaintFormLatest.aspx",
            secondaryFormLabel = "Suvidha / Smart Meter Portal",
            secondaryFormUrl = "https://suvidha.bihar.gov.in/",
            searchKeywords = "bijli electricity sbpdcl smart meter recharge bill connection transformer power cut 1912 suvidha",
            shikayatSubject = "बिजली आपूर्ति / स्मार्ट मीटर / ट्रांसफॉर्मर खराबी संबंधी शिकायत",
            shikayatProblemHint = "तारापुर क्षेत्र में बिजली आपूर्ति बाधित होने / गलत बिल या जले हुए ट्रांसफॉर्मर की समस्या का शीघ्र समाधान किया जाए।"
        ),
        LocalGovtServiceEntry(
            id = "hospital_health",
            titleHindi = "तारापुर अनुमंडल अस्पताल व स्वास्थ्य सेवा (102/104)",
            titleEnglish = "Sub-Divisional Hospital, Ambulance & Ayushman Card",
            category = "Civic & Utilities",
            officeName = "Sub-Divisional Hospital, Tarapur",
            officeAddress = "अनुमंडल अस्पताल परिसर, तारापुर, मुंगेर - 813221",
            contactOfficer = "Health Helpline 104 / SDM Tarapur",
            contactPhone = "104",
            contactEmail = "sdotrp@gmail.com",
            processingSummary = "एम्बुलेंस 102 • स्वास्थ्य परामर्श व शिकायत 104",
            requirements = listOf(
                "OPD पर्ची / इलाज हेतु आधार कार्ड व मोबाइल नंबर",
                "आयुष्मान भारत कार्ड हेतु राशन कार्ड व आधार e-KYC",
                "जननी बाल सुरक्षा / प्रसव सहायता हेतु ममता/आशा कार्ड व बैंक पासबुक",
                "शिकायत की स्थिति में डॉक्टर/विभाग व दिनांक का स्पष्ट विवरण"
            ),
            officialFormLabel = "State Health Society Bihar",
            officialFormUrl = TarapurEssentialsData.SHS_BIHAR_URL,
            secondaryFormLabel = "Ayushman / RTPS Services",
            secondaryFormUrl = SarkariSevaData.RTPS_PORTAL_URL,
            searchKeywords = "hospital health aspatal doctor medicine ambulance 102 104 ayushman card sdm anummandal",
            shikayatSubject = "तारापुर अनुमंडल अस्पताल की स्वास्थ्य सेवाओं के संबंध में शिकायत",
            shikayatProblemHint = "तारापुर अनुमंडल अस्पताल में डॉक्टर/दवाई/जांच या एम्बुलेंस सेवा में आ रही समस्या पर कृपया आवश्यक कार्यवाही करें।"
        ),
        LocalGovtServiceEntry(
            id = "lok_shikayat_rti",
            titleHindi = "लोक शिकायत निवारण (60 दिन) व बिहार RTI (JAANKARI)",
            titleEnglish = "Bihar Lok Shikayat (BPGR) & Online RTI Application",
            category = "Grievance & RTI",
            officeName = "Sub-Divisional Lok Shikayat & PIO Office, Tarapur",
            officeAddress = "अनुमंडल / प्रखंड मुख्यालय परिसर, तारापुर, मुंगेर - 813221",
            contactOfficer = "PGRO Tarapur / Bihar Helpline 1800-345-6284",
            contactPhone = "18003456284",
            contactEmail = "pgrotarapur01@gmail.com",
            processingSummary = "60 कार्यदिवस में कानूनी सुनवाई • RTI शुल्क ₹10",
            requirements = listOf(
                "मोबाइल नंबर (OTP सत्यापन) व पहचान पत्र (आधार/वोटर ID)",
                "संबंधित विभाग में पहले दिए गए आवेदन या रसीद संख्या का विवरण",
                "समस्या का स्पष्ट सारांश, दिनांक और संबंधित कार्यालय का नाम",
                "ऑनलाइन RTI (JAANKARI) हेतु प्रश्न बिंदु व BPL प्रमाण (शुल्क छूट हेतु)"
            ),
            officialFormLabel = "File Lok Shikayat Online",
            officialFormUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            secondaryFormLabel = "Bihar RTI (JAANKARI)",
            secondaryFormUrl = "https://jaankari.bihar.gov.in/",
            searchKeywords = "lok shikayat pgro bpgr 60 days appeal janta darbar sahyog 1100 rti jaankari 155311 complaint",
            shikayatSubject = "लंबित सरकारी कार्य के 60-दिवसीय लोक शिकायत निवारण हेतु परिवाद",
            shikayatProblemHint = "संबंधित कार्यालय में आवेदन लंबित रहने के कारण बिहार लोक शिकायत निवारण अधिकार अधिनियम के तहत सुनवाई हेतु निवेदन है।"
        )
    )

    fun filterServices(query: String, category: String): List<LocalGovtServiceEntry> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        return SERVICES.filter { entry ->
            val matchesCategory = category == "All" || entry.category.equals(category, ignoreCase = true)
            if (!matchesCategory) return@filter false
            if (tokens.isEmpty()) return@filter true

            val searchableBlob = buildString {
                append(entry.titleHindi).append(' ')
                append(entry.titleEnglish).append(' ')
                append(entry.category).append(' ')
                append(entry.officeName).append(' ')
                append(entry.officeAddress).append(' ')
                append(entry.contactOfficer).append(' ')
                append(entry.contactPhone.orEmpty()).append(' ')
                append(entry.contactEmail.orEmpty()).append(' ')
                append(entry.requirements.joinToString(" ")).append(' ')
                append(entry.officialFormLabel).append(' ')
                append(entry.searchKeywords)
            }.lowercase()

            tokens.all { token -> searchableBlob.contains(token) }
        }
    }

    fun buildShikayatTarget(service: LocalGovtServiceEntry): ShikayatTarget {
        val email = service.contactEmail?.takeIf { it.isNotBlank() } ?: "pgrotarapur01@gmail.com"
        return ShikayatTarget(
            departmentName = service.officeName,
            officerDesignationHindi = service.contactOfficer,
            officeAddressHindi = service.officeAddress,
            issueTitle = service.titleHindi,
            hindiSubject = service.shikayatSubject,
            defaultProblemDetails = service.shikayatProblemHint,
            officerEmail = email,
            portalUrl = service.officialFormUrl,
            portalLabel = service.officialFormLabel
        )
    }
}
