package com.example.data

enum class FormTemplateCategory(val label: String) {
    ALL("सभी"),
    RTPS("RTPS"),
    JAMEEN("जमीन (Jameen)"),
    NAGAR_PANCHAYAT("नगर पंचायत"),
    UTILITY_RATION("बिजली / राशन"),
    SHIKAYAT_AFFIDAVIT("शपथ / शिकायत"),
    COLLEGE_SCHOLARSHIP("कॉलेज / छात्रवृत्ति"),
    SADAK_SHIKAYAT("सड़क शिकायत"),
    BANK_POST("बैंक / पोस्ट / वाहन")
}

data class TarapurFormTemplate(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val category: FormTemplateCategory,
    val subTypeOptions: List<String>,
    val extraFieldLabel: String,
    val extraFieldHint: String,
    val officialPortalUrl: String,
    val officialPortalLabel: String,
    val builder: (
        applicantName: String,
        fatherOrGuardianName: String,
        wardOrVillage: String,
        mobile: String,
        selectedSubType: String,
        extraDetails: String,
        todayDate: String
    ) -> String
)

object TarapurFormTemplatesData {

    const val TEMPLATE_RTPS = "rtps_jati_aay_niwas"
    const val TEMPLATE_BIRTH_DEATH = "rtps_birth_death"
    const val TEMPLATE_JAMEEN_MUTATION = "jameen_dakhil_kharij"
    const val TEMPLATE_VANSHAVALI = "jameen_vanshavali"
    const val TEMPLATE_NAGAR_PANCHAYAT = "nagar_panchayat_civic"
    const val TEMPLATE_RATION_KISAN = "ration_kisan_dbt"
    const val TEMPLATE_SBPDCL_BIJLI = "sbpdcl_bijli"
    const val TEMPLATE_AFFIDAVIT = "samanya_shapath_patra"
    const val TEMPLATE_OFFICER_THANA = "officer_thana_shikayat"
    const val TEMPLATE_COLLEGE_MU = "munger_university_letter"
    const val TEMPLATE_SCHOLARSHIP_BONAFIDE = "scholarship_bonafide"
    const val TEMPLATE_SADAK_SHIKAYAT = "sadak_seva_shikayat"
    const val TEMPLATE_BANK_NPCI_SEEDING = "bank_npci_aadhaar_seeding"
    const val TEMPLATE_VAHAN_PARIVAHAN = "vahan_parivahan_application"

    val TEMPLATES: List<TarapurFormTemplate> = listOf(
        TarapurFormTemplate(
            id = TEMPLATE_RTPS,
            titleHindi = "RTPS प्रमाण-पत्र आवेदन (जाति / आय / निवास)",
            titleEnglish = "RTPS Caste, Income, Residence, NCL & EWS",
            category = FormTemplateCategory.RTPS,
            subTypeOptions = listOf("जाति प्रमाण-पत्र", "आय प्रमाण-पत्र", "निवास प्रमाण-पत्र", "NCL / EWS प्रमाण-पत्र"),
            extraFieldLabel = "आवेदन संख्या / उद्देश्य (वैकल्पिक)",
            extraFieldHint = "जैसे: BRCCO/2026/... या छात्रवृत्ति / नौकरी आवेदन हेतु",
            officialPortalUrl = SarkariSevaData.RTPS_PORTAL_URL,
            officialPortalLabel = "Service Online (RTPS)",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val detailLine = extra.ifBlank { "शैक्षणिक / सरकारी कार्य हेतु शीघ्र आवश्यकता है।" }
                """
सेवा में,
अंचलाधिकारी / राजस्व अधिकारी महोदय,
अंचल कार्यालय (RTPS काउंटर), तारापुर,
जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: $subType निर्गत करने / शीघ्र सत्यापन के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/अभिभावक - $father, स्थायी निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर, बिहार (पिन - 813221) का/की निवासी हूँ।

मुझे $subType की आवश्यकता है। विवरण / आवेदन संदर्भ: $detailLine

मेरे द्वारा सभी आवश्यक दस्तावेज (आधार कार्ड, स्व-अभिप्रमाणित घोषणा पत्र एवं सहायक कागजात) आवेदन के साथ संलग्न किए गए हैं।

अतः श्रीमान से विनम्र अनुरोध है कि उपरोक्त $subType शीघ्र निर्गत / सत्यापित करने की कृपा की जाए। इसके लिए मैं आपका सदैव आभारी रहूँगा/रहूँगी।

भवदीय / भवदीया,
नाम: $name
पिता/अभिभावक: $father
वार्ड / ग्राम: $ward
प्रखंड व जिला: तारापुर, मुंगेर, बिहार (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_BIRTH_DEATH,
            titleHindi = "जन्म / मृत्यु प्रमाण-पत्र आवेदन (तारापुर)",
            titleEnglish = "Birth / Death Certificate Registration",
            category = FormTemplateCategory.RTPS,
            subTypeOptions = listOf("जन्म प्रमाण-पत्र", "मृत्यु प्रमाण-पत्र", "विलंबित पंजीकरण (1 वर्ष से अधिक)"),
            extraFieldLabel = "घटना तिथि, अस्पताल/स्थान व व्यक्ति का नाम",
            extraFieldHint = "जैसे: जन्म तिथि 12/05/2025, अनुमंडल अस्पताल तारापुर",
            officialPortalUrl = SarkariSevaData.RTPS_PORTAL_URL,
            officialPortalLabel = "Service Online (RTPS)",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val eventInfo = extra.ifBlank { "[यहाँ जन्म/मृत्यु तिथि, स्थान एवं व्यक्ति का नाम लिखें]" }
                """
सेवा में,
रजिस्ट्रार (जन्म एवं मृत्यु) / कार्यपालक पदाधिकारी / प्रखंड विकास पदाधिकारी महोदय,
तारापुर, जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: $subType पंजीकरण एवं निर्गत करने के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/अभिभावक - $father, निवासी - $ward, तारापुर, मुंगेर, बिहार (813221) का/की निवासी हूँ।

मैं अपने परिवार के सदस्य का $subType पंजीकरण करवाना चाहता/चाहती हूँ। आवश्यक विवरण इस प्रकार है:
विवरण: $eventInfo

इस आवेदन के साथ आधार कार्ड, अस्पताल डिस्चार्ज पर्ची / वार्ड-मुखिया अनुशंसा एवं आवश्यक शपथ पत्र (यदि लागू हो) की छायाप्रति संलग्न है।

अतः निवेदन है कि कृपया जांचोपरांत $subType निर्गत करने की कृपा करें।

भवदीय / भवदीया,
नाम: $name
पिता/अभिभावक: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_JAMEEN_MUTATION,
            titleHindi = "जमीन दाखिल-खारिज / परिमार्जन आवेदन (CO तारापुर)",
            titleEnglish = "Mutation (Dakhil-Kharij) & Parimarjan Plus",
            category = FormTemplateCategory.JAMEEN,
            subTypeOptions = listOf("दाखिल-खारिज (Mutation)", "परिमार्जन प्लस (जमाबंदी सुधार)", "ऑनलाइन लगान रसीद / LPC"),
            extraFieldLabel = "मौजा, खाता, खेसरा, जमाबंदी / केस नंबर",
            extraFieldHint = "जैसे: मौजा तारापुर, खाता 124, खेसरा 450, जमाबंदी 88",
            officialPortalUrl = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
            officialPortalLabel = "Bihar Bhumi Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val landDetail = extra.ifBlank { "मौजा: [मौजा], खाता नं.: [___], खेसरा नं.: [___], रकवा: [___], जमाबंदी/केस नं.: [___]" }
                """
सेवा में,
अंचलाधिकारी महोदय (Circle Officer),
अंचल कार्यालय, तारापुर,
जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: भूमि के $subType के शीघ्र निष्पादन के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/पति - $father, निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर (813221) का/की रैयत हूँ।

मेरी भूमि जिसका विवरण नीचे अंकित है, के संबंध में $subType का कार्य लंबित / सुधार अपेक्षित है:
भूमि विवरण: $landDetail

संलग्न दस्तावेज: केवाला / खतियान की छायाप्रति, अद्यतन लगान रसीद, स्व-घोषणा पत्र एवं आधार कार्ड।

अतः श्रीमान से विनम्र निवेदन है कि राजस्व कर्मचारी से जांच करवाकर उपरोक्त $subType का शीघ्र निष्पादन करने की कृपा की जाए।

भवदीय / भवदीया,
नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_VANSHAVALI,
            titleHindi = "वंशावली स्व-घोषणा पत्र (Vanshavali — तारापुर)",
            titleEnglish = "Family Tree / Vanshavali Format for Land Survey",
            category = FormTemplateCategory.JAMEEN,
            subTypeOptions = listOf("भूमि सर्वेक्षण हेतु वंशावली", "बंटवारा / दाखिल-खारिज वंशावली"),
            extraFieldLabel = "खतियानी रैयत व उत्तराधिकारियों के नाम",
            extraFieldHint = "जैसे: स्व. दादाजी -> पुत्र 1, पुत्र 2 -> वर्तमान वारिस",
            officialPortalUrl = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
            officialPortalLabel = "Bihar Bhumi Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val treeDetails = extra.ifBlank {
                    "1. खतियानी रैयत (दादा/परदादा): [नाम लिखें]\n2. पुत्र/पुत्री: [नाम लिखें]\n3. वर्तमान उत्तराधिकारी: $name (पिता: $father) एवं अन्य वारिस: [नाम लिखें]"
                }
                """
पारिवारिक वंशावली (स्व-घोषणा पत्र)
($subType — प्रपत्र-3(1) के संदर्भ हेतु)

दिनांक: $date
मौजा / वार्ड / ग्राम: $ward, प्रखंड - तारापुर, जिला - मुंगेर, बिहार - 813221

मैं, $name, पिता/पति - $father, निवासी - $ward, तारापुर, मुंगेर, एतद् द्वारा सत्यनिष्ठा से घोषणा करता/करती हूँ कि हमारे पूर्वज एवं वर्तमान उत्तराधिकारियों की पारिवारिक वंशावली निम्नलिखित है:

$treeDetails

मैं घोषणा करता/करती हूँ कि उपरोक्त वंशावली मेरी जानकारी एवं विश्वास के अनुसार पूर्णतः सत्य है। यदि इसमें कोई त्रुटि या तथ्य छिपाने की बात पाई जाती है, तो इसकी संपूर्ण कानूनी जिम्मेदारी मेरी होगी।

घोषणाकर्ता के हस्ताक्षर: ___________________
नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile

गवाह 1 (नाम व हस्ताक्षर): ___________________
गवाह 2 (नाम व हस्ताक्षर): ___________________
वार्ड पार्षद / सरपंच / ग्राम कचहरी सत्यापन मोहर व हस्ताक्षर:
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_NAGAR_PANCHAYAT,
            titleHindi = "तारापुर नगर पंचायत आवेदन (सफाई / लाइट / पानी / टैक्स)",
            titleEnglish = "Nagar Panchayat Tarapur (17 Wards) Application",
            category = FormTemplateCategory.NAGAR_PANCHAYAT,
            subTypeOptions = listOf("स्ट्रीट लाइट मरम्मत", "नाला सफाई व कचरा उठाव", "पेयजल / नल-जल सप्लाई", "होल्डिंग / प्रॉपर्टी टैक्स सुधार"),
            extraFieldLabel = "गली / पोल नंबर / होल्डिंग नंबर व समस्या विवरण",
            extraFieldHint = "जैसे: मुख्य गली में 5 दिनों से स्ट्रीट लाइट बंद है / होल्डिंग नं. ...",
            officialPortalUrl = "https://www.tarapurnagarpanchayat.in/grievance",
            officialPortalLabel = "Tarapur NP Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val issueText = extra.ifBlank { "हमारे वार्ड क्षेत्र में $subType की समस्या के कारण मोहल्ले के नागरिकों को काफी कठिनाई हो रही है।" }
                """
सेवा में,
कार्यपालक पदाधिकारी महोदय (Executive Officer),
नगर पंचायत तारापुर (17 वार्ड),
मुख्य मार्ग, तारापुर, जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: $ward में $subType के संबंध में आवेदन।

महाशय,
सविनय निवेदन है कि मैं $name (पिता/अभिभावक - $father), $ward, नगर पंचायत तारापुर, जिला - मुंगेर (813221) का/की निवासी हूँ।

मैं आपका ध्यान निम्नलिखित स्थानीय नागरिक समस्या की ओर आकृष्ट करना चाहता/चाहती हूँ:
$issueText

अतः श्रीमान से विनम्र अनुरोध है कि संबंधित वार्ड सुपरवाइजर / सफाई-विद्युत कर्मी को निर्देशित कर उपरोक्त $subType का शीघ्र समाधान करवाने की कृपा करें।

भवदीय / भवदीया,
नाम: $name
वार्ड / मोहल्ला: $ward
तारापुर, मुंगेर, बिहार (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_RATION_KISAN,
            titleHindi = "राशन कार्ड / किसान DBT आवेदन (ePDS / कृषि)",
            titleEnglish = "Ration Card, PDS Dealer & Kisan DBT Agriculture",
            category = FormTemplateCategory.UTILITY_RATION,
            subTypeOptions = listOf("राशन कार्ड नाम जोड़ना/सुधार", "राशन डीलर कम अनाज शिकायत", "किसान DBT / फसल अनुदान / PM-KISAN"),
            extraFieldLabel = "राशन कार्ड नं. / किसान पंजीकरण नं. व विवरण",
            extraFieldHint = "जैसे: राशन कार्ड संख्या ... / किसान रजिस्ट्रेशन संख्या ...",
            officialPortalUrl = "https://epds.bihar.gov.in/",
            officialPortalLabel = "ePDS Bihar Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val details = extra.ifBlank { "राशन कार्ड / किसान पंजीकरण संख्या: [यहाँ लिखें] — कृपया आवश्यक कार्रवाई व लाभ सुनिश्चित किया जाए।" }
                """
सेवा में,
अनुमंडल पदाधिकारी (SDM) / प्रखंड आपूर्ति एवं कृषि पदाधिकारी महोदय,
तारापुर, जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: $subType के संबंध में आवेदन।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/पति - $father, निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर, बिहार (813221) का/की निवासी हूँ।

उपरोक्त विषय के संदर्भ में मेरा विवरण निम्नलिखित है:
$details

आवेदन के साथ आधार कार्ड, बैंक पासबुक (DBT/NPCI लिंक) एवं संबंधित कार्ड/पंजीकरण की छायाप्रति संलग्न है।

अतः श्रीमान से प्रार्थना है कि मेरे आवेदन पर सहानुभूतिपूर्वक विचार करते हुए शीघ्र उचित कार्रवाई करने की कृपा की जाए।

भवदीय / भवदीया,
नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_SBPDCL_BIJLI,
            titleHindi = "SBPDCL बिजली आवेदन (बिल / स्मार्ट मीटर / ट्रांसफार्मर)",
            titleEnglish = "South Bihar Power (SBPDCL) Tarapur Application",
            category = FormTemplateCategory.UTILITY_RATION,
            subTypeOptions = listOf("गलत बिजली बिल सुधार", "स्मार्ट मीटर / रिचार्ज समस्या", "ट्रांसफार्मर / जर्जर तार मरम्मत", "नया कनेक्शन / लोड परिवर्तन"),
            extraFieldLabel = "CA नंबर (Consumer ID) व समस्या विवरण",
            extraFieldHint = "जैसे: CA No. 2014..., स्मार्ट मीटर रिचार्ज के बाद बिजली चालू नहीं हुई",
            officialPortalUrl = "https://www.sbpdcl.co.in/ComplaintFormLatest.aspx",
            officialPortalLabel = "SBPDCL Complaint Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val details = extra.ifBlank { "CA नंबर: [अपना CA नंबर लिखें] — उपरोक्त $subType के कारण बिजली आपूर्ति में असुविधा हो रही है।" }
                """
सेवा में,
सहायक / कनीय विद्युत अभियंता महोदय (AEE / JEE),
साउथ बिहार पावर डिस्ट्रीब्यूशन कंपनी लिमिटेड (SBPDCL),
विद्युत आपूर्ति अवर प्रमंडल, तारापुर, जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: $subType के त्वरित समाधान के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/अभिभावक - $father, पता - $ward, तारापुर, मुंगेर (813221), SBPDCL का/की नियमित विद्युत उपभोक्ता हूँ।

मेरी समस्या का विवरण इस प्रकार है:
$details

अतः श्रीमान से विनम्र अनुरोध है कि तकनीकी जांच करवाकर उपरोक्त $subType का शीघ्र निवारण करने की कृपा करें।

भवदीय / भवदीया,
उपभोक्ता का नाम: $name
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_AFFIDAVIT,
            titleHindi = "सामान्य शपथ पत्र प्रारूप (Affidavit Draft)",
            titleEnglish = "Notary / Executive Magistrate Affidavit Draft",
            category = FormTemplateCategory.SHIKAYAT_AFFIDAVIT,
            subTypeOptions = listOf("नाम / स्पेलिंग सुधार शपथ पत्र", "गैप सर्टिफिकेट (शिक्षा अंतराल)", "विलंबित जन्म/निवास घोषणा", "सामान्य स्व-घोषणा शपथ पत्र"),
            extraFieldLabel = "घोषणा का मुख्य विवरण (पुराना व सही विवरण)",
            extraFieldHint = "जैसे: आधार में नाम ... व मार्कशीट में ... दोनों एक ही व्यक्ति के हैं",
            officialPortalUrl = SarkariSevaData.RTPS_PORTAL_URL,
            officialPortalLabel = "Service Online Bihar",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val clause = extra.ifBlank { "[यहाँ अपना मुख्य शपथ विवरण लिखें — जैसे सही नाम, जन्मतिथि, शैक्षणिक अंतराल या अन्य तथ्य]" }
                """
शपथ-पत्र (AFFIDAVIT DRAFT)
समक्ष: नोटरी पब्लिक / कार्यपालक दंडाधिकारी, तारापुर (मुंगेर, बिहार)
($subType — स्टाम्प पेपर पर प्रिंट/टाइप करवाकर प्रमाणित कराएं)

मैं, $name, पिता/पति - $father, उम्र लगभग [___] वर्ष, स्थायी निवासी - $ward, थाना व प्रखंड - तारापुर, जिला - मुंगेर, बिहार (पिन - 813221), मोबाइल नं. $mobile, एतद् द्वारा सत्यनिष्ठा पूर्वक शपथ लेता/लेती हूँ तथा बयान करता/करती हूँ कि:

1. यह कि मैं भारत का नागरिक हूँ तथा उपरोक्त पते का स्थायी निवासी हूँ।
2. यह कि मैं यह शपथ-पत्र $subType के प्रयोजनार्थ दे रहा/रही हूँ।
3. यह कि वास्तविक तथ्य इस प्रकार हैं:
   $clause
4. यह कि उपरोक्त सभी बातें मेरे व्यक्तिगत ज्ञान एवं विश्वास के अनुसार पूर्णतः सत्य एवं सही हैं और इसमें कुछ भी छिपाया नहीं गया है।

सत्यापन (Verification):
आज दिनांक $date को स्थान तारापुर (मुंगेर) में उपरोक्त कंडिका 1 से 4 तक के सभी कथन मेरी जानकारी में सत्य हैं, इसका मैं सत्यापन करता/करती हूँ।

शपथकर्ता के हस्ताक्षर: ___________________
नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
पहचानकर्ता / अधिवक्ता हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_OFFICER_THANA,
            titleHindi = "अधिकारी / थाना शिकायत पत्र (SDM / BDO / थानाध्यक्ष)",
            titleEnglish = "Officer, Police Station (Thana) & Lok Shikayat",
            category = FormTemplateCategory.SHIKAYAT_AFFIDAVIT,
            subTypeOptions = listOf("थानाध्यक्ष तारापुर (पुलिस शिकायत)", "अनुमंडल पदाधिकारी (SDM तारापुर)", "प्रखंड विकास पदाधिकारी (BDO तारापुर)", "लोक शिकायत निवारण (PGRO तारापुर)"),
            extraFieldLabel = "घटना / शिकायत का पूरा विवरण व दिनांक",
            extraFieldHint = "जैसे: मोबाइल गुम होने / विवाद / लंबित सरकारी कार्य की शिकायत",
            officialPortalUrl = SarkariSevaData.LOK_SHIKAYAT_URL,
            officialPortalLabel = "Bihar Lok Shikayat",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val complaintBody = extra.ifBlank { "[यहाँ अपनी शिकायत, घटना का समय, स्थान एवं संबंधित विवरण स्पष्ट रूप से लिखें]" }
                """
सेवा में,
$subType महोदय,
तारापुर, जिला - मुंगेर, बिहार - 813221

दिनांक: $date

विषय: आवश्यक जांच एवं न्यायसंगत कार्रवाई हेतु शिकायत आवेदन।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/पति - $father, स्थायी निवासी - $ward, प्रखंड व थाना - तारापुर, जिला - मुंगेर, बिहार (813221) का/की शांतिप्रिय नागरिक हूँ।

मैं निम्नलिखित गंभीर विषय / शिकायत को आपके संज्ञान में लाना चाहता/चाहती हूँ:
$complaintBody

अतः श्रीमान से विनम्र अनुरोध है कि उपरोक्त मामले की निष्पक्ष जांच करवाकर आवश्यक कानूनी / प्रशासनिक कार्रवाई करने की कृपा की जाए।

भवदीय / भवदीया,
प्रार्थी का नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_COLLEGE_MU,
            titleHindi = "मुंगेर विश्वविद्यालय / कॉलेज आवेदन (CLC / Migration / Result)",
            titleEnglish = "Munger University & College Printable Letters",
            category = FormTemplateCategory.COLLEGE_SCHOLARSHIP,
            subTypeOptions = listOf("CLC / TC एवं चरित्र प्रमाण-पत्र", "Migration / Provisional सर्टिफिकेट", "Result / Marksheet त्रुटि सुधार", "परीक्षा फॉर्म / रजिस्ट्रेशन सुधार"),
            extraFieldLabel = "कॉलेज नाम, सत्र, रोल नं. व रजिस्ट्रेशन नं.",
            extraFieldHint = "जैसे: R.S. College Tarapur, B.A. Part-3, Session 2022-25, Roll No. ...",
            officialPortalUrl = "https://docsewa.mungeruniversity.ac.in/",
            officialPortalLabel = "MU DocSewa Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val academicInfo = extra.ifBlank { "महाविद्यालय: R.S. College तारापुर / मुंगेर विश्वविद्यालय, पाठ्यक्रम/सत्र: [B.A./B.Sc./B.Com], रोल नं.: [___], रजिस्ट्रेशन नं.: [___]" }
                """
सेवा में,
प्राचार्य महोदय / परीक्षा नियंत्रक महोदय,
[महाविद्यालय का नाम — जैसे R.S. College, तारापुर] / मुंगेर विश्वविद्यालय, मुंगेर (बिहार)

दिनांक: $date

विषय: $subType निर्गत करने / सुधार के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता - $father, निवासी - $ward, तारापुर, मुंगेर (813221), आपके महाविद्यालय / मुंगेर विश्वविद्यालय का/की नियमित छात्र/छात्रा हूँ।

मेरा शैक्षणिक विवरण इस प्रकार है:
$academicInfo

मुझे आगे की पढ़ाई / दस्तावेज सत्यापन हेतु $subType की अत्यंत आवश्यकता है। आवेदन के साथ प्रवेश रसीद, पंजीयन पत्र (Registration Slip), एडमिट कार्ड एवं अंक-पत्र की छायाप्रति संलग्न है।

अतः श्रीमान से विनम्र अनुरोध है कि मुझे शीघ्र $subType प्रदान / सुधार करने की कृपा की जाए।

आपका आज्ञाकारी छात्र / छात्रा,
नाम: $name
पिता का नाम: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_SCHOLARSHIP_BONAFIDE,
            titleHindi = "छात्रवृत्ति एवं बोनाफाइड प्रमाण-पत्र आवेदन (PMS / MedhaSoft)",
            titleEnglish = "Bihar Post Matric Scholarship & Bonafide Request",
            category = FormTemplateCategory.COLLEGE_SCHOLARSHIP,
            subTypeOptions = listOf("बोनाफाइड व फी रसीद (Post Matric Scholarship)", "MedhaSoft प्रोत्साहन / साइकिल / पोशाक सत्यापन"),
            extraFieldLabel = "स्कूल/कॉलेज नाम, कक्षा, रोल नं. व आधार सीडेड बैंक विवरण",
            extraFieldHint = "जैसे: कक्षा 12वीं / B.A. Sem-2, Roll No. ..., सत्र 2025-26",
            officialPortalUrl = "https://pmsonline.bihar.gov.in/",
            officialPortalLabel = "Bihar PMS Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val studentInfo = extra.ifBlank { "संस्थान का नाम: [स्कूल / कॉलेज का नाम], कक्षा/पाठ्यक्रम: [___], सत्र: [2025-26], वर्ग क्रमांक (Roll No.): [___]" }
                """
सेवा में,
प्रधानाध्यापक / प्राचार्य महोदय,
[विद्यालय / महाविद्यालय का नाम], तारापुर, मुंगेर (बिहार)

दिनांक: $date

विषय: बिहार छात्रवृत्ति ऑनलाइन आवेदन हेतु $subType निर्गत करने के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता - $father, निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर (813221), आपके संस्थान का/की नियमित छात्र/छात्रा हूँ।

मेरा छात्र विवरण निम्नलिखित है:
$studentInfo

मुझे बिहार सरकार की पोस्ट मैट्रिक छात्रवृत्ति (PMS) / मेधासॉफ्ट (MedhaSoft) पोर्टल पर ऑनलाइन आवेदन करने के लिए संस्थान से प्रमाणित बोनाफाइड प्रमाण-पत्र (Bonafide Certificate) एवं शुल्क संरचना रसीद (Fee Structure Receipt) की आवश्यकता है। मेरा बैंक खाता आधार (NPCI/DBT) से सीडेड है।

अतः श्रीमान से सादर अनुरोध है कि कृपया मुझे बोनाफाइड प्रमाण-पत्र एवं फी रसीद निर्गत करने की कृपा करें।

आपका आज्ञाकारी छात्र / छात्रा,
नाम: $name
पिता का नाम: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_SADAK_SHIKAYAT,
            titleHindi = "सड़क मरम्मत एवं गली-नाली शिकायत पत्र (NH / SH / PMGSY / वार्ड)",
            titleEnglish = "Road Repair & Gali-Nali Complaint Letter (NHAI / RCD / RWD / NP)",
            category = FormTemplateCategory.SADAK_SHIKAYAT,
            subTypeOptions = listOf(
                "National Highway (NH / NHAI 1033)",
                "State Highway & Zila Sadak (RCD Bihar)",
                "Gramin Sadak (PMGSY / MMGSY — RWD)",
                "Gaon / Ward Gali-Nali Sadak (NP / BDO Tarapur)"
            ),
            extraFieldLabel = "सड़क का नाम, स्थान/किलोमीटर व समस्या विवरण",
            extraFieldHint = "जैसे: सुल्तानगंज-तारापुर रोड पर बड़े गड्ढे / वार्ड गली में जलजमाव व टूटी पीसीसी सड़क",
            officialPortalUrl = "https://lokshikayat.bihar.gov.in/",
            officialPortalLabel = "Bihar Lok Shikayat",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val officerBlock = when {
                    subType.startsWith("National Highway") ->
                        "परियोजना निदेशक (Project Director), NHAI\nराष्ट्रीय राजमार्ग प्राधिकरण (हेल्पलाइन 1033 / Rajmargyatra)\nबिहार क्षेत्र (मुंगेर / भागलपुर खंड)"
                    subType.startsWith("State Highway") ->
                        "सचिव, पथ निर्माण विभाग (RCD Bihar) / कार्यपालक अभियंता (पथ प्रमंडल मुंगेर)\nईमेल: secyrcd-bih@nic.in • बिहार लोक शिकायत (1800-345-6284)"
                    subType.startsWith("Gramin Sadak") ->
                        "मुख्य अभियंता-3 (भागलपुर प्रक्षेत्र, मो.: 9296792561) / कार्यपालक अभियंता,\nग्रामीण कार्य विभाग (RWD — PMGSY / MMGSY), कार्य प्रमंडल तारापुर-मुंगेर"
                    else ->
                        "कार्यपालक पदाधिकारी, नगर पंचायत तारापुर (वार्ड 1–17) / प्रखंड विकास पदाधिकारी (BDO),\nतारापुर, जिला - मुंगेर, बिहार - 813221 (ईमेल: bdo.tar-mg-bih@nic.in)"
                }
                val roadDetail = extra.ifBlank {
                    "तारापुर क्षेत्र ($ward के निकट) में सड़क अत्यंत जर्जर एवं गड्ढायुक्त हो गई है, जिससे स्कूली बच्चों, मरीजों एवं आम राहगीरों को भारी दुर्घटना व जलजमाव की समस्या का सामना करना पड़ रहा है।"
                }
                """
सेवा में,
$officerBlock

दिनांक: $date

विषय: $subType — जर्जर सड़क मरम्मत / गड्ढा भराई एवं सुगम आवागमन के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/अभिभावक - $father, निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर, बिहार (पिन - 813221) का/की स्थानीय नागरिक हूँ।

मैं आपका ध्यान $subType के अंतर्गत हमारे क्षेत्र की खराब सड़क स्थिति की ओर आकृष्ट कराना चाहता/चाहती हूँ:
सड़क एवं समस्या का विवरण: $roadDetail

सड़क की जर्जर स्थिति के कारण प्रतिदिन आवागमन बाधित हो रहा है और दुर्घटना की आशंका बनी रहती है।

अतः श्रीमान से विनम्र अनुरोध है कि कृपया स्थल निरीक्षण करवाकर संबंधित संवेदक / अभियंता के माध्यम से उपरोक्त सड़क की शीघ्र मरम्मत एवं जल निकासी की व्यवस्था सुनिश्चित करने की कृपा करें।

भवदीय / भवदीया,
नाम: $name
पिता/अभिभावक: $father
पता: $ward, तारापुर, मुंगेर, बिहार (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_BANK_NPCI_SEEDING,
            titleHindi = "बैंक आधार-NPCI सीडिंग / योजना / RBI शिकायत आवेदन",
            titleEnglish = "Bank NPCI DBT Seeding, Govt Scheme & RBI Ombudsman Complaint",
            category = FormTemplateCategory.BANK_POST,
            subTypeOptions = listOf(
                "Aadhaar-Bank NPCI DBT Seeding आवेदन",
                "PM Jan Dhan / Bima / Atal Pension / KCC आवेदन",
                "RBI Ombudsman / बैंक शाखा शिकायत पत्र"
            ),
            extraFieldLabel = "बैंक का नाम, खाता संख्या (अंतिम 4 अंक) व विवरण",
            extraFieldHint = "जैसे: UCO Bank / SBI Tarapur, A/C xxxx1234, छात्रवृत्ति / किसान सम्मान DBT हेतु",
            officialPortalUrl = "https://cms.rbi.org.in",
            officialPortalLabel = "RBI CMS Portal",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val accountInfo = extra.ifBlank { "बैंक / पोस्ट ऑफिस शाखा: [बैंक का नाम, तारापुर 813221], खाता संख्या: [____________]" }
                val recipient = if (subType.startsWith("RBI Ombudsman")) {
                    "शाखा प्रबंधक महोदय / बैंकिंग लोकपाल (RBI CMS — हेल्पलाइन 14448),\n[बैंक का नाम], तारापुर शाखा, जिला - मुंगेर, बिहार - 813221"
                } else {
                    "शाखा प्रबंधक / पोस्टमास्टर महोदय,\n[बैंक / Tarapur S.O. 813221], तारापुर, जिला - मुंगेर, बिहार - 813221"
                }
                val bodyPara = when {
                    subType.startsWith("Aadhaar-Bank") ->
                        "मेरा उपरोक्त बचत खाता आपकी शाखा में संचालित है। बिहार छात्रवृत्ति (PMS / MedhaSoft), पीएम किसान अथवा सरकारी DBT राशि प्राप्त करने हेतु मुझे अपने खाते में Aadhaar Seeding एवं NPCI DBT Mapper सक्रिय करवाना है।"
                    subType.startsWith("PM Jan Dhan") ->
                        "मैं आपकी शाखा में भारत सरकार की सामाजिक सुरक्षा / वित्तीय योजना ($subType) के अंतर्गत नामांकन करवाना चाहता/चाहती हूँ। कृपया आवश्यक फॉर्म एवं प्रक्रिया पूर्ण करने की कृपा करें।"
                    else ->
                        "मेरी बैंक शाखा से संबंधित सेवा / लेन-देन / पासबुक / DBT समस्या का समय पर समाधान नहीं हुआ है। यदि 30 दिनों में समाधान नहीं होता है, तो मैं RBI CMS (https://cms.rbi.org.in / 14448) पर शिकायत दर्ज करने हेतु बाध्य रहूँगा/रहूँगी।"
                }
                """
सेवा में,
$recipient

दिनांक: $date

विषय: $subType के संबंध में।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/पति - $father, निवासी - $ward, तारापुर, मुंगेर, बिहार (813221), आपकी शाखा का/की खाताधारक हूँ।

खाता एवं सेवा विवरण: $accountInfo

$bodyPara

इस आवेदन के साथ आधार कार्ड की स्व-अभिप्रमाणित छायाप्रति एवं बैंक पासबुक के प्रथम पृष्ठ की प्रति संलग्न है।

अतः श्रीमान से विनम्र अनुरोध है कि उपरोक्त कार्य शीघ्र निष्पादित करने की कृपा करें।

भवदीय / भवदीया,
नाम: $name
पिता/पति: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        ),
        TarapurFormTemplate(
            id = TEMPLATE_VAHAN_PARIVAHAN,
            titleHindi = "वाहन e-Challan / RC / DL सुधार आवेदन (DTO मुंगेर)",
            titleEnglish = "Parivahan e-Challan Dispute, RC & Driving License Application",
            category = FormTemplateCategory.BANK_POST,
            subTypeOptions = listOf(
                "e-Challan त्रुटि / निवारण आवेदन (DTO मुंगेर)",
                "वाहन RC / फिटनेस / टैक्स / DL विवरण सुधार"
            ),
            extraFieldLabel = "गाड़ी नंबर (BR-08...), चालान नं. / DL नंबर व विवरण",
            extraFieldHint = "जैसे: वाहन संख्या BR08..., चालान संख्या ..., गलत चालान सुधार हेतु",
            officialPortalUrl = "https://vahan.parivahan.gov.in/vahanservice/vahan/",
            officialPortalLabel = "Vahan Parivahan",
            builder = { name, father, ward, mobile, subType, extra, date ->
                val vehicleInfo = extra.ifBlank { "वाहन संख्या: [BR08 ______], चेसिस/इंजन अंतिम 5 अंक: [_____], चालान / DL संख्या: [___________]" }
                """
सेवा में,
जिला परिवहन पदाधिकारी महोदय (DTO),
जिला परिवहन कार्यालय, मुंगेर, बिहार

दिनांक: $date

विषय: $subType के संबंध में आवेदन।

महाशय,
सविनय निवेदन है कि मैं $name, पिता/अभिभावक - $father, निवासी - $ward, प्रखंड - तारापुर, जिला - मुंगेर, बिहार (813221) का/की निवासी हूँ।

मेरे वाहन / लाइसेंस से संबंधित विवरण निम्नलिखित है:
$vehicleInfo

परिवहन सेवा (Vahan / Sarathi / e-Challan) पोर्टल पर उपरोक्त विषय के संबंध में जांच एवं आवश्यक सुधार अपेक्षित है। इस आवेदन के साथ वाहन RC / Driving License / आधार कार्ड एवं संबंधित रसीद की छायाप्रति संलग्न है।

अतः श्रीमान से विनम्र अनुरोध है कि कृपया अभिलेख की जांच कर शीघ्र उचित निवारण करने की कृपा करें।

भवदीय / भवदीया,
नाम: $name
पिता/अभिभावक: $father
पता: $ward, तारापुर, मुंगेर (813221)
मोबाइल नंबर: $mobile
हस्ताक्षर: ___________________
                """.trimIndent()
            }
        )
    )

    fun findTemplate(id: String): TarapurFormTemplate {
        return TEMPLATES.firstOrNull { it.id == id } ?: TEMPLATES.first()
    }
}
