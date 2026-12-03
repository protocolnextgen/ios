package com.example.i18n

data class LocalizedText(
    val en: String,
    val hi: String,
    val mr: String,
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
        AppLanguage.MR -> mr
    }
}

data class LocalizedDrillQuestion(
    val id: String,
    val prompt: LocalizedText,
    val optionsEn: List<String>,
    val optionsHi: List<String> = optionsEn,
    val optionsMr: List<String> = optionsEn,
    val correctIndex: Int,
    val tip: LocalizedText,
) {
    fun options(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.EN -> optionsEn
        AppLanguage.HI -> optionsHi
        AppLanguage.MR -> optionsMr
    }
}

object FunTimeContent {

    private val spellingPrompt = LocalizedText(
        en = "Pick the correctly spelled word:",
        hi = "सही स्पेलिंग वाला शब्द चुनें:",
        mr = "अचूक स्पेलिंग असलेला शब्द निवडा:",
    )

    val spellingBank: List<LocalizedDrillQuestion> = listOf(
        LocalizedDrillQuestion(
            id = "sp_1",
            prompt = spellingPrompt,
            optionsEn = listOf("Accomodate", "Accommodate", "Acommodate", "Accommadate"),
            correctIndex = 1,
            tip = LocalizedText(
                en = "Accommodate has double 'c' and double 'm'.",
                hi = "Accommodate में दो बार 'c' और दो बार 'm' आता है।",
                mr = "Accommodate मध्ये दोन वेळा 'c' आणि दोन वेळा 'm' येतात.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sp_2",
            prompt = spellingPrompt,
            optionsEn = listOf("Seperate", "Separat", "Separate", "Seperete"),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Think 'a rat' inside sep-a-rate.",
                hi = "याद रखें: sep-a-rate के बीच में 'a' आता है, 'e' नहीं।",
                mr = "लक्षात ठेवा: sep-a-rate मध्ये मधोमध 'a' येतो, 'e' नाही.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sp_3",
            prompt = spellingPrompt,
            optionsEn = listOf("Definately", "Definitly", "Definitely", "Definetly"),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Comes from 'finite' -> de-finite-ly.",
                hi = "यह 'finite' शब्द से बना है -> de-finite-ly।",
                mr = "हा शब्द 'finite' पासून तयार झाला आहे -> de-finite-ly.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sp_4",
            prompt = spellingPrompt,
            optionsEn = listOf("Pronunciation", "Pronounciation", "Prenunciation", "Pronunciaton"),
            correctIndex = 0,
            tip = LocalizedText(
                en = "Even though 'pronounce' has an 'o', the noun drops it: pronunciation.",
                hi = "हालाँकि 'pronounce' में 'o' होता है, संज्ञा रूप में यह हट जाता है: pronunciation।",
                mr = "'pronounce' मध्ये 'o' असला तरी नाम स्वरूपात तो निघून जातो: pronunciation.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sp_5",
            prompt = spellingPrompt,
            optionsEn = listOf("Occurence", "Ocurrence", "Occurrence", "Occurrance"),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Occurrence uses double 'c' and double 'r'.",
                hi = "Occurrence में दो बार 'c' और दो बार 'r' आता है।",
                mr = "Occurrence मध्ये दोन वेळा 'c' आणि दोन वेळा 'r' येतात.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sp_6",
            prompt = spellingPrompt,
            optionsEn = listOf("Priviledge", "Privilege", "Privelege", "Privilage"),
            correctIndex = 1,
            tip = LocalizedText(
                en = "No 'd' in privilege.",
                hi = "Privilege की स्पेलिंग में 'd' नहीं आता है।",
                mr = "Privilege च्या स्पेलिंगमध्ये 'd' येत नाही.",
            ),
        ),
    )

    val sentenceBank: List<LocalizedDrillQuestion> = listOf(
        LocalizedDrillQuestion(
            id = "sent_1",
            prompt = LocalizedText(
                en = "Choose the best line for a self-introduction:",
                hi = "आत्म-परिचय (self-introduction) के लिए सबसे सही वाक्य चुनें:",
                mr = "स्वतःच्या ओळखीसाठी (self-introduction) सर्वात योग्य वाक्य निवडा:",
            ),
            optionsEn = listOf(
                "Myself Rahul from computer branch.",
                "I am Rahul, a final-year Computer Engineering student.",
                "Me Rahul studying computer.",
                "I myself am Rahul student.",
            ),
            correctIndex = 1,
            tip = LocalizedText(
                en = "Avoid starting with 'Myself <name>'; use 'I am...' or 'My name is...'.",
                hi = "'Myself <नाम>' से शुरुआत करने से बचें; हमेशा 'I am...' या 'My name is...' बोलें।",
                mr = "'Myself <नाव>' ने सुरुवात करणे टाळा; नेहमी 'I am...' किंवा 'My name is...' वापरा.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sent_2",
            prompt = LocalizedText(
                en = "Choose the clearest way to explain a project role:",
                hi = "अपनी प्रोजेक्ट भूमिका समझाने का सबसे स्पष्ट तरीका चुनें:",
                mr = "तुमची प्रोजेक्टमधील भूमिका स्पष्ट करण्याचा सर्वात योग्य मार्ग निवडा:",
            ),
            optionsEn = listOf(
                "I built the API endpoints and reduced page load time by half.",
                "I did some backend stuff and things worked good.",
                "Me and my team only was doing API.",
                "Basically, like, I am doing the server part.",
            ),
            correctIndex = 0,
            tip = LocalizedText(
                en = "Action verb + specific result makes interview answers memorable.",
                hi = "सक्रिय क्रिया (action verb) + ठोस परिणाम बताने से साक्षात्कार के उत्तर प्रभावशाली बनते हैं।",
                mr = "कृती दर्शक क्रियापद + नेमका परिणाम सांगितल्याने मुलाखतीतील उत्तर प्रभावी ठरते.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sent_3",
            prompt = LocalizedText(
                en = "Pick the grammatically accurate sentence:",
                hi = "व्याकरण की दृष्टि से सही वाक्य चुनें:",
                mr = "व्याकरणाच्या दृष्टीने अचूक वाक्य निवडा:",
            ),
            optionsEn = listOf(
                "She don't have the report ready yet.",
                "She didn't had the report ready yet.",
                "She doesn't have the report ready yet.",
                "She hasn't no report ready.",
            ),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Singular third-person takes 'doesn't have'.",
                hi = "एकवचन अन्य पुरुष (She/He) के साथ हमेशा 'doesn't have' का उपयोग होता है।",
                mr = "एकवचनी तृतीय पुरुषी कर्त्यासोबत (She/He) नेहमी 'doesn't have' वापरतात.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sent_4",
            prompt = LocalizedText(
                en = "How should you politely disagree in a group discussion?",
                hi = "समूह चर्चा (GD) में विनम्रता से असहमति कैसे जतानी चाहिए?",
                mr = "गट चर्चेत (GD) नम्रपणे वेगळे मत कसे मांडावे?",
            ),
            optionsEn = listOf(
                "You are totally wrong about that.",
                "That makes no sense at all.",
                "I see your point, though I look at it slightly differently because…",
                "Listen to me first, ignore what he said.",
            ),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Acknowledge the speaker's point first, then add your reason calmly.",
                hi = "पहले सामने वाले की बात को सम्मान दें, फिर शांति से अपना कारण बताएं।",
                mr = "प्रथम समोरच्याचा मुद्दा मान्य करा, आणि नंतर शांतपणे तुमचे कारण मांडा.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sent_5",
            prompt = LocalizedText(
                en = "Which sentence is concise and direct?",
                hi = "कौन-सा वाक्य संक्षिप्त, पेशेवर और सीधा है?",
                mr = "खालीलपैकी कोणते वाक्य संक्षिप्त आणि थेट आहे?",
            ),
            optionsEn = listOf(
                "Please revert back to me as soon as possible at the earliest.",
                "Could you please share an update by Friday?",
                "Kindly do the needful and revert the same.",
                "I am waiting since morning for your reply back.",
            ),
            correctIndex = 1,
            tip = LocalizedText(
                en = "Avoid redundant phrases like 'revert back' or 'at the earliest'.",
                hi = "'revert back' या 'at the earliest' जैसे दोहराव वाले शब्दों से बचें।",
                mr = "'revert back' किंवा 'at the earliest' यांसारखी पुनरावृत्ती टाळा.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "sent_6",
            prompt = LocalizedText(
                en = "Pick the correct question form:",
                hi = "सही प्रश्नवाचक वाक्य चुनें:",
                mr = "योग्य प्रश्नार्थक वाक्य निवडा:",
            ),
            optionsEn = listOf(
                "Where you are interning this summer?",
                "Where did you interned last summer?",
                "Where are you interning this summer?",
                "Where you interning this summer?",
            ),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Place the auxiliary verb ('are') before the subject ('you').",
                hi = "प्रश्न पूछते समय सहायक क्रिया ('are') को कर्ता ('you') से पहले रखें।",
                mr = "प्रश्न विचारताना सहाय्यक क्रियापद ('are') कर्त्यापूर्वी ('you') ठेवा.",
            ),
        ),
    )

    val softSkillsBank: List<LocalizedDrillQuestion> = listOf(
        LocalizedDrillQuestion(
            id = "ss_1",
            prompt = LocalizedText(
                en = "What shows active listening during a group discussion?",
                hi = "समूह चर्चा (GD) के दौरान सक्रिय श्रवण (active listening) क्या दर्शाता है?",
                mr = "गट चर्चेदरम्यान (GD) लक्षपूर्वक ऐकणे कशातून दिसून येते?",
            ),
            optionsEn = listOf(
                "Waiting impatiently to interrupt with your pre-written line",
                "Looking at your notes the whole time",
                "Building on a teammate's point by name before adding your view",
                "Speaking louder than everyone else",
            ),
            optionsHi = listOf(
                "अपनी रटी हुई पंक्ति बोलने के लिए बीच में टोकने का इंतज़ार करना",
                "पूरे समय केवल अपने नोट्स की ओर देखते रहना",
                "अपना विचार रखने से पहले साथी के नाम के साथ उनकी बात को आगे बढ़ाना",
                "बाकी सभी लोगों से तेज़ आवाज़ में बोलना",
            ),
            optionsMr = listOf(
                "तुमची पाठ केलेली ओळ बोलण्यासाठी मधेच तोडण्याची घाई करणे",
                "संपूर्ण वेळ फक्त तुमच्या नोट्सकडे पाहत राहणे",
                "तुमचे मत मांडण्यापूर्वी सहकाऱ्याचे नाव घेऊन त्याच्या मुद्द्यावर भर घालणे",
                "इतर सर्वांपेक्षा मोठ्या आवाजात बोलणे",
            ),
            correctIndex = 2,
            tip = LocalizedText(
                en = "Referencing a peer's point proves you genuinely listened.",
                hi = "किसी साथी के बिंदु का उल्लेख करना साबित करता है कि आपने ध्यान से सुना।",
                mr = "सहकाऱ्याच्या मुद्द्याचा संदर्भ दिल्याने तुम्ही लक्षपूर्वक ऐकले हे सिद्ध होते.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "ss_2",
            prompt = LocalizedText(
                en = "When recording a 60-second video answer on your phone, where should you look?",
                hi = "अपने फ़ोन पर 60-सेकंड का वीडियो उत्तर रिकॉर्ड करते समय आपको कहाँ देखना चाहिए?",
                mr = "फोनवर ६० सेकंदांचा व्हिडिओ रेकॉर्ड करताना तुम्ही कुठे पाहावे?",
            ),
            optionsEn = listOf(
                "At the floor while thinking",
                "Directly into the camera lens",
                "At the bottom edge of the screen",
                "Away from the phone",
            ),
            optionsHi = listOf(
                "सोचते समय ज़मीन की ओर",
                "सीधे कैमरा लेंस की ओर",
                "स्क्रीन के निचले हिस्से की ओर",
                "फ़ोन से दूसरी तरफ",
            ),
            optionsMr = listOf(
                "विचार करताना जमिनीकडे",
                "थेट कॅमेऱ्याच्या लेन्सकडे",
                "स्क्रीनच्या खालच्या कडेकडे",
                "फोनपासून दुसरीकडे",
            ),
            correctIndex = 1,
            tip = LocalizedText(
                en = "Looking at the lens feels like steady eye contact to the listener.",
                hi = "कैमरा लेंस की ओर देखने से सुनने वाले को आत्मविश्वास भरा दृष्टि संपर्क महसूस होता है।",
                mr = "लेन्सकडे पाहिल्यास समोरच्याला तुमचा आत्मविश्वासपूर्ण नजरेचा संपर्क जाणवतो.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "ss_3",
            prompt = LocalizedText(
                en = "What structure helps keep a 1-minute answer crisp?",
                hi = "1-मिनट के उत्तर को सटीक और प्रभावशाली रखने में कौन-सी संरचना मदद करती है?",
                mr = "१ मिनिटाचे उत्तर नेमके आणि प्रभावी ठेवण्यासाठी कोणती मांडणी मदत करते?",
            ),
            optionsEn = listOf(
                "State your main point -> give one brief example -> conclude cleanly",
                "Tell your full life story before answering",
                "Repeat the question three times",
                "Speak as fast as possible without pauses",
            ),
            optionsHi = listOf(
                "मुख्य बात कहें -> एक संक्षिप्त उदाहरण दें -> स्पष्ट निष्कर्ष निकालें",
                "उत्तर देने से पहले अपनी पूरी जीवन कहानी सुनाएं",
                "प्रश्न को तीन बार दोहराएं",
                "बिना रुके जितनी जल्दी हो सके बोलें",
            ),
            optionsMr = listOf(
                "मुख्य मुद्दा सांगा -> एक छोटे उदाहरण द्या -> स्पष्ट समारोप करा",
                "उत्तर देण्यापूर्वी संपूर्ण जीवनकथा सांगा",
                "प्रश्न तीन वेळा पुन्हा बोला",
                "न थांबता शक्य तितक्या वेगाने बोला",
            ),
            correctIndex = 0,
            tip = LocalizedText(
                en = "Point -> Example -> Takeaway works for almost every interview question.",
                hi = "मुख्य बिंदु -> उदाहरण -> निष्कर्ष लगभग हर साक्षात्कार प्रश्न के लिए कारगर होता है।",
                mr = "मुद्दा -> उदाहरण -> निष्कर्ष ही पद्धत जवळपास प्रत्येक मुलाखतीच्या प्रश्नासाठी उपयुक्त ठरते.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "ss_4",
            prompt = LocalizedText(
                en = "If you lose your train of thought mid-sentence, what should you do?",
                hi = "यदि वाक्य के बीच में आप अपना विचार भूल जाएं, तो आपको क्या करना चाहिए?",
                mr = "वाक्याच्या मधोमध तुमचा विचार खंडित झाल्यास तुम्ही काय करावे?",
            ),
            optionsEn = listOf(
                "Fill the silence with 'uh, um, basically, like'",
                "Panic and stop the interview",
                "Pause calmly for a beat, take a breath, and continue clearly",
                "Apologise five times in a row",
            ),
            optionsHi = listOf(
                "चुप्पी को 'उह, अम, बेसिकली, लाइक' से भरें",
                "घबरा जाएं और साक्षात्कार रोक दें",
                "एक पल शांति से रुकें, गहरी सांस लें और स्पष्ट रूप से आगे बोलें",
                "लगातार पांच बार माफ़ी मांगें",
            ),
            optionsMr = listOf(
                "शांतता 'उह, अम, बेसिकली, लाईक' अशा शब्दांनी भरावी",
                "घाबरून मुलाखत थांबवावी",
                "एक क्षण शांतपणे थांबावे, श्वास घ्यावा आणि स्पष्टपणे पुढे बोलावे",
                "सलग पाच वेळा माफी मागावी",
            ),
            correctIndex = 2,
            tip = LocalizedText(
                en = "A calm 1-second silent pause sounds confident and composed.",
                hi = "1 सेकंड का शांत विराम घबराहट के बजाय आत्मविश्वास और संयम दर्शाता है।",
                mr = "१ सेकंदाचा शांत विराम गोंधळण्याऐवजी आत्मविश्वास आणि संयम दाखवतो.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "ss_5",
            prompt = LocalizedText(
                en = "Why does SkillFlex use human mentors instead of AI to score your videos?",
                hi = "SkillFlex आपके वीडियो का मूल्यांकन करने के लिए AI के बजाय मानव मेंटर का उपयोग क्यों करता है?",
                mr = "SkillFlex तुमच्या व्हिडिओंचे मूल्यांकन करण्यासाठी AI ऐवजी मानवी मार्गदर्शकांची मदत का घेते?",
            ),
            optionsEn = listOf(
                "Human mentors understand tone, context, and practical clarity better",
                "Phones cannot play video",
                "AI refuses to grade audio",
                "Only mentors can open PDFs",
            ),
            optionsHi = listOf(
                "मानव मेंटर लहजे, संदर्भ और व्यावहारिक स्पष्टता को बेहतर समझते हैं",
                "फ़ोन वीडियो नहीं चला सकते",
                "AI ऑडियो को अंक देने से मना करता है",
                "केवल मेंटर ही PDF खोल सकते हैं",
            ),
            optionsMr = listOf(
                "मानवी मार्गदर्शक बोलण्याचा सूर, संदर्भ आणि व्यावहारिक स्पष्टता अधिक चांगली समजतात",
                "फोनवर व्हिडिओ चालत नाहीत",
                "AI ऑडिओ तपासण्यास नकार देते",
                "फक्त मार्गदर्शकच PDF उघडू शकतात",
            ),
            correctIndex = 0,
            tip = LocalizedText(
                en = "Real communication happens between people — human review captures nuance.",
                hi = "असली संवाद लोगों के बीच होता है — मानव समीक्षा बारीकियों को सही पकड़ती है।",
                mr = "खरा संवाद माणसांमध्ये होतो — मानवी परीक्षणामुळे बारकावे अचूक समजतात.",
            ),
        ),
        LocalizedDrillQuestion(
            id = "ss_6",
            prompt = LocalizedText(
                en = "In a GD when someone is quiet and hasn't spoken yet, a strong leader:",
                hi = "समूह चर्चा (GD) में जब कोई चुप हो और अभी तक न बोला हो, तो एक अच्छा लीडर क्या करता है?",
                mr = "गट चर्चेत (GD) एखादी व्यक्ती शांत असेल आणि अद्याप बोलली नसेल, तर उत्तम नेतृत्व करणारा विद्यार्थी:",
            ),
            optionsEn = listOf(
                "Mocks them for being silent",
                "Invites their perspective kindly before the round ends",
                "Takes their speaking time too",
                "Ignores everyone else",
            ),
            optionsHi = listOf(
                "चुप रहने पर उनका मज़ाक उड़ाता है",
                "राउंड समाप्त होने से पहले विनम्रता से उनके विचार भी आमंत्रित करता है",
                "उनके बोलने का समय भी खुद ले लेता है",
                "बाकी सभी को अनदेखा कर देता है",
            ),
            optionsMr = listOf(
                "शांत राहिल्याबद्दल त्यांची थट्टा करतो",
                "चर्चा संपण्यापूर्वी नम्रपणे त्यांचे मत मांडण्याची संधी देतो",
                "त्यांच्या बोलण्याचा वेळही स्वतःच घेतो",
                "इतर सर्वांकडे दुर्लक्ष करतो",
            ),
            correctIndex = 1,
            tip = LocalizedText(
                en = "Facilitating quieter peers demonstrates leadership and maturity.",
                hi = "चुप साथियों को बोलने का अवसर देना नेतृत्व और परिपक्वता को दर्शाता है।",
                mr = "शांत सहकाऱ्यांना बोलण्याची संधी देणे हे नेतृत्वगुण आणि समजूतदारपणा दर्शवते.",
            ),
        ),
    )
}
