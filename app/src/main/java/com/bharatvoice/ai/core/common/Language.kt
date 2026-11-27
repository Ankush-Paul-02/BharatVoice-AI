package com.bharatvoice.ai.core.common

import java.util.Locale

enum class SupportedLanguage(
    val code: String,
    val bcp47Tag: String,
    val displayName: String,
    val nativeLabel: String,
    val voiceSwitchCommand: String
) {
    HINDI(
        code = "hi",
        bcp47Tag = "hi-IN",
        displayName = "Hindi",
        nativeLabel = "हिन्दी",
        voiceSwitchCommand = "Hindi mein baat karo"
    ),
    BENGALI(
        code = "bn",
        bcp47Tag = "bn-IN",
        displayName = "Bengali",
        nativeLabel = "বাংলা",
        voiceSwitchCommand = "Bangla mein baat karo"
    ),
    TAMIL(
        code = "ta",
        bcp47Tag = "ta-IN",
        displayName = "Tamil",
        nativeLabel = "தமிழ்",
        voiceSwitchCommand = "Tamil mein baat karo"
    ),
    MARATHI(
        code = "mr",
        bcp47Tag = "mr-IN",
        displayName = "Marathi",
        nativeLabel = "मराठी",
        voiceSwitchCommand = "Marathi mein baat karo"
    ),
    HINGLISH(
        code = "hinglish",
        bcp47Tag = "en-IN",
        displayName = "Hinglish",
        nativeLabel = "Hinglish",
        voiceSwitchCommand = "Hinglish mein baat karo"
    );

    fun toLocale(): Locale = Locale.forLanguageTag(bcp47Tag)

    companion object {
        fun fromCode(code: String?): SupportedLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HINDI
    }
}

data class LanguageStrings(
    val welcomeHeading: String,
    val welcomeSupporting: String,
    val welcomeSpeech: String,
    val micPrompt: String,
    val micListening: String,
    val languageChangedMessage: String,
    val lowConfidenceMessage: String,
    val cancelledMessage: String,
    val helpMessage: String,
    val duplicateRameshQuestion: String,
    val contactFoundAskMessage: (String) -> String,
    val confirmMessagePrompt: (String, String) -> String,
    val messageSentSuccess: String,
    val scamWarningSpeech: String,
    val safeSmsSpeech: String,
    val callFraudWarningSpeech: String,
    val unknownCommandMessage: String,
    val whatsappOpenedMessage: String,
    val micPermissionDeniedMessage: String
)

object LocalizedPrompts {
    fun forLanguage(language: SupportedLanguage): LanguageStrings = when (language) {
        SupportedLanguage.HINDI -> LanguageStrings(
            welcomeHeading = "Namaste! Aapka BharatVoice AI mein swagat hai.",
            welcomeSupporting = "Aap apni bhasha mein boliye. Main aapki madad karunga.",
            welcomeSpeech = "Namaste! BharatVoice AI mein aapka swagat hai. Aap Hindi, Bengali, Tamil ya Marathi mein bol sakte hain. Main aapki kya madad karoon?",
            micPrompt = "Bolne ke liye dabayein",
            micListening = "Sun raha hoon… Boliye",
            languageChangedMessage = "Theek hai, ab main Hindi mein baat karunga.",
            lowConfidenceMessage = "Aawaz saaf nahi aayi. Kripya dobara boliye.",
            cancelledMessage = "Theek hai, maine yeh kaam radd kar diya hai. Koi message nahi bheja gaya.",
            helpMessage = "Aap keh sakte hain: 'WhatsApp kholo aur Ramesh ko message bhejo', 'Bank message check karo', ya upar diye gaye demo button dabayein.",
            duplicateRameshQuestion = "Aapke contacts mein do Ramesh hain. Kise message bhejna hai?",
            contactFoundAskMessage = { name -> "$name mil gaye. Kya message bhejna hai?" },
            confirmMessagePrompt = { name, msg ->
                "Aap $name ko yeh message bhejna chahte hain: $msg. Kya main bhej doon?"
            },
            messageSentSuccess = "Message bhej diya gaya hai.",
            scamWarningSpeech = "Savdhan! Yeh possible bank scam hai. Is link par click mat karein aur apna OTP kisi ke saath share mat karein.",
            safeSmsSpeech = "Is SMS mein koi tatkal scam sanket nahi mila, phir bhi kabhi kisi ke saath apna OTP ya PIN share na karein.",
            callFraudWarningSpeech = "Savdhan! Yeh sambhavit dhokhadhadi call hai. Koi bhi CBI ya police officer digital arrest ya OTP nahi maangta. Kripya call turant kaat dein.",
            unknownCommandMessage = "Mujhe samajh nahi aaya. Aap WhatsApp message bhejne, bank SMS jaanchne, ya madad ke liye bol sakte hain.",
            whatsappOpenedMessage = "WhatsApp simulation khul gaya hai. Aap kisko message bhejna chahte hain?",
            micPermissionDeniedMessage = "Microphone ki anumati nahi mili. Aap neeche bade aksharon mein likh sakte hain ya button chun sakte hain."
        )

        SupportedLanguage.BENGALI -> LanguageStrings(
            welcomeHeading = "Nomoshkar! BharatVoice AI-te apnake swagoto.",
            welcomeSupporting = "Apni apnar bhashay bolun. Ami apnake shahajjo korbo.",
            welcomeSpeech = "Nomoshkar! BharatVoice AI-te apnake swagoto. Apni Bangla, Hindi, Tamil ba Marathite kotha bolte paren. Ami apnake ki shahajjo korbo?",
            micPrompt = "Bolte ekhane chapun",
            micListening = "Shunchi… Bolun",
            languageChangedMessage = "Thik ache, ekhon ami Bangla-y kotha bolbo.",
            lowConfidenceMessage = "Awaaz porishkar shona jayni. Doya kore abar bolun.",
            cancelledMessage = "Thik ache, kaajti batil kora hoyeche. Kono message pathano hoyni.",
            helpMessage = "Apni bolte paren: 'WhatsApp kholo ar Ramesh ke message pathao', ba 'Bank message check koro'.",
            duplicateRameshQuestion = "Apnar contacts-e dujon Ramesh achen. Kake message pathaben?",
            contactFoundAskMessage = { name -> "$name pawa geche. Ki message pathaben?" },
            confirmMessagePrompt = { name, msg ->
                "Apni $name-ke ei message pathate chan: $msg. Ami ki pathabo?"
            },
            messageSentSuccess = "Message pathano hoye geche.",
            scamWarningSpeech = "Shabdhan! Eta shombhabito bank scam hote pare. Ei link-e click korben na ebong apnar OTP kauke bolben na.",
            safeSmsSpeech = "Ei SMS-e kono scam-er lokkhon pawa jayni, tobuo kokhono OTP ba PIN share korben na.",
            callFraudWarningSpeech = "Shabdhan! Eta shombhabito bhuyo call. Kono CBI officer digital arrest ba OTP chay na. Doya kore call kete din.",
            unknownCommandMessage = "Ami bujhte parini. Apni WhatsApp message ba bank SMS check korte bolte paren.",
            whatsappOpenedMessage = "WhatsApp simulation khola hoyeche. Kake message pathaben?",
            micPermissionDeniedMessage = "Microphone onumoti pawa jayni. Niche boro okkhore likhe ba button chepe byabohar korun."
        )

        SupportedLanguage.TAMIL -> LanguageStrings(
            welcomeHeading = "Vanakkam! BharatVoice AI-il ungalai varaverkirom.",
            welcomeSupporting = "Ungal mozhiyil pesungal. Naan ungalukku udhavuven.",
            welcomeSpeech = "Vanakkam! BharatVoice AI-il ungalai varaverkirom. Neengal Tamil, Hindi, Bengali alladhu Marathiyil pesalam. Naan eppadi udhavattum?",
            micPrompt = "Pesa inge azhuthungal",
            micListening = "Ketkiren… Pesungal",
            languageChangedMessage = "Sari, ippo naan Tamilil pesuven.",
            lowConfidenceMessage = "Kural thelivaga ketkavillai. Thayavu seidhu meendum pesungal.",
            cancelledMessage = "Sari, indha seyal rathu seyyappattadhu. Endha message-um anuppappadavillai.",
            helpMessage = "Neengal sollalam: 'WhatsApp kholo aur Ramesh ko message bhejo', alladhu 'Bank message check karo'.",
            duplicateRameshQuestion = "Ungal contacts-il irandu Ramesh ullanar. Yaarukku message anuppa vendum?",
            contactFoundAskMessage = { name -> "$name kidaithuvittar. Enna message anuppa vendum?" },
            confirmMessagePrompt = { name, msg ->
                "Neengal $name-kku indha message anuppa virumbugireergal: $msg. Anuppattuma?"
            },
            messageSentSuccess = "Message anuppappattadhu.",
            scamWarningSpeech = "Echarikkai! Idhu bank mosadi aaga irukkalam. Indha link-ai thodadheergal, ungal OTP-ai yaaridamum pagiradheergal.",
            safeSmsSpeech = "Indha SMS-il mosadi arikuri illai, aanalum eppodhum OTP alladhu PIN pagiradheergal.",
            callFraudWarningSpeech = "Echarikkai! Idhu mosadi azhaippu aaga irukkalam. Endha CBI adhikariyum digital arrest alladhu OTP ketka maattargal. Call-ai udane thundikkavum.",
            unknownCommandMessage = "Enakku puriyavillai. WhatsApp message alladhu bank SMS parikshai patri pesungal.",
            whatsappOpenedMessage = "WhatsApp simulation thirakkappattadhu. Yaarukku message anuppa vendum?",
            micPermissionDeniedMessage = "Microphone anumadhi illai. Keezhe periya ezhuthil type seiyalam alladhu button-ai azhuthalam."
        )

        SupportedLanguage.MARATHI -> LanguageStrings(
            welcomeHeading = "Namaskar! BharatVoice AI madhye tumche swagat aahe.",
            welcomeSupporting = "Tumhi tumchya bhashet bola. Mi tumhala madat karen.",
            welcomeSpeech = "Namaskar! BharatVoice AI madhye tumche swagat aahe. Tumhi Marathi, Hindi, Bengali kiwa Tamil madhye bolu shakta. Mi tumhala kay madat karu?",
            micPrompt = "Bolnyasathi daba",
            micListening = "Aikat aahe… Bola",
            languageChangedMessage = "Thik aahe, aata mi Marathit bolen.",
            lowConfidenceMessage = "Aawaz spasta aala nahi. Krupaya punha bola.",
            cancelledMessage = "Thik aahe, he kaam radd kele aahe. Kontahi message pathavla nahi.",
            helpMessage = "Tumhi mhanu shakta: 'WhatsApp kholo aur Ramesh ko message bhejo' kiwa 'Bank message check karo'.",
            duplicateRameshQuestion = "Tumchya contacts madhye don Ramesh aahet. Konala message pathvaycha?",
            contactFoundAskMessage = { name -> "$name sapadle. Kay message pathvaycha?" },
            confirmMessagePrompt = { name, msg ->
                "Tumhi $name yanna ha message pathvu ichhita: $msg. Mi pathvu ka?"
            },
            messageSentSuccess = "Message pathavla gela aahe.",
            scamWarningSpeech = "Savdhan! Ha sambhavit bank scam asu shakto. Ya link var click karu naka aani tumcha OTP konalahi sangu naka.",
            safeSmsSpeech = "Ya SMS madhye tatkal fasavnukichi chinhe disli nahit, tari kadhihi OTP kiwa PIN share karu naka.",
            callFraudWarningSpeech = "Savdhan! Ha sambhavit fasavnukicha call aahe. Kontahi CBI adhikari digital arrest kiwa OTP magat nahi. Krupaya call lagach band kara.",
            unknownCommandMessage = "Mala samajle nahi. Tumhi WhatsApp message kiwa bank SMS tapasanyasathi bolu shakta.",
            whatsappOpenedMessage = "WhatsApp simulation ughadle aahe. Konala message pathvaycha?",
            micPermissionDeniedMessage = "Microphone parvangi milali nahi. Khali mothya aksharat lihun kiwa button dabun vapra."
        )

        SupportedLanguage.HINGLISH -> LanguageStrings(
            welcomeHeading = "Namaste! Welcome to BharatVoice AI.",
            welcomeSupporting = "Speak naturally in your language. I am here to help you safely.",
            welcomeSpeech = "Namaste! BharatVoice AI mein aapka swagat hai. Aap Hindi, Bengali, Tamil, Marathi ya Hinglish mein bol sakte hain. How can I help you today?",
            micPrompt = "Bolne ke liye dabayein",
            micListening = "Listening… Please speak",
            languageChangedMessage = "Sure! Now I will speak in Hinglish.",
            lowConfidenceMessage = "Aawaz saaf nahi aayi. Please try speaking again clearly.",
            cancelledMessage = "Action cancelled. No message was sent.",
            helpMessage = "Try saying: 'WhatsApp kholo aur Ramesh ko message bhejo', 'Bank message check karo', or tap a demo button above.",
            duplicateRameshQuestion = "Aapke contacts mein do Ramesh hain. Kise message bhejna hai?",
            contactFoundAskMessage = { name -> "$name mil gaye. Kya message bhejna hai?" },
            confirmMessagePrompt = { name, msg ->
                "Aap $name ko yeh message bhejna chahte hain: $msg. Kya main bhej doon?"
            },
            messageSentSuccess = "Message bhej diya gaya hai.",
            scamWarningSpeech = "Savdhan! Yeh possible bank scam hai. Is link par click mat karein aur apna OTP kisi ke saath share mat karein.",
            safeSmsSpeech = "No urgent scam indicators were detected in this SMS, but never share your OTP or bank PIN with anyone.",
            callFraudWarningSpeech = "Alert! Potential fraudulent call detected. No real CBI officer conducts digital arrest or asks for OTP. Please end this demo call.",
            unknownCommandMessage = "I did not catch that command. Try sending a WhatsApp message, checking a bank SMS, or asking for help.",
            whatsappOpenedMessage = "WhatsApp simulation is open. Who would you like to message?",
            micPermissionDeniedMessage = "Microphone permission is unavailable. You can type in large print below or tap a quick command."
        )
    }
}
