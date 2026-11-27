export type SupportedLanguage = 'hi' | 'bn' | 'ta' | 'mr' | 'hinglish';

export interface LanguageMeta {
  code: SupportedLanguage;
  bcp47: string;
  label: string;
  nativeLabel: string;
  voiceSwitch: string;
  welcomeHeading: string;
  welcomeSupporting: string;
  welcomeSpeech: string;
  micLabel: string;
  listeningLabel: string;
  lowConfidence: string;
  cancelled: string;
  duplicateRamesh: string;
  contactFound: (name: string) => string;
  confirmPrompt: (name: string, msg: string) => string;
  messageSent: string;
  scamWarning: string;
  safeSms: string;
  callFraudWarning: string;
  safeCallVerdict: string;
  helpText: string;
  languageChanged: string;
}

export const LANGUAGES: Record<SupportedLanguage, LanguageMeta> = {
  hi: {
    code: 'hi',
    bcp47: 'hi-IN',
    label: 'Hindi',
    nativeLabel: 'हिन्दी',
    voiceSwitch: 'Hindi mein baat karo',
    welcomeHeading: 'Namaste! Aapka BharatVoice AI mein swagat hai.',
    welcomeSupporting: 'Aap apni bhasha mein boliye. Main aapki madad karunga.',
    welcomeSpeech:
      'Namaste! BharatVoice AI mein aapka swagat hai. Aap Hindi, Bengali, Tamil ya Marathi mein bol sakte hain. Main aapki kya madad karoon?',
    micLabel: 'Bolne ke liye dabayein',
    listeningLabel: 'Sun raha hoon… Boliye',
    lowConfidence: 'Aawaz saaf nahi aayi. Kripya dobara boliye.',
    cancelled: 'Theek hai, maine yeh kaam radd kar diya hai. Koi message nahi bheja gaya.',
    duplicateRamesh: 'Aapke contacts mein do Ramesh hain. Kise message bhejna hai?',
    contactFound: (name) => `${name} mil gaye. Kya message bhejna hai?`,
    confirmPrompt: (name, msg) =>
      `Aap ${name} ko yeh message bhejna chahte hain: ${msg}. Kya main bhej doon?`,
    messageSent: 'Message bhej diya gaya hai.',
    scamWarning:
      'Savdhan! Yeh SMS UNSAFE hai. Yeh possible bank scam hai. Is link par click mat karein aur apna OTP kisi ke saath share mat karein.',
    safeSms:
      'Yeh SMS SAFE hai. Ismein koi nakli link, dhamki, ya OTP ki maang nahi hai.',
    callFraudWarning:
      'Savdhan! Yeh call UNSAFE hai! Yeh nakli CBI officer ki scam call hai. Koi bhi sarkari officer digital arrest ya OTP nahi maangta. Kripya turant End Call button dabayein!',
    safeCallVerdict:
      'BharatVoice Janch: Yeh call SAFE hai. Is call mein koi OTP, paise, ya digital arrest ki dhamki nahi di gayi hai. Yeh ek surakshit clinic reminder call hai.',
    helpText:
      "Aap keh sakte hain: 'WhatsApp kholo aur Ramesh ko message bhejo' ya 'Bank message check karo'.",
    languageChanged: 'Theek hai, ab main Hindi mein baat karunga.'
  },
  bn: {
    code: 'bn',
    bcp47: 'bn-IN',
    label: 'Bengali',
    nativeLabel: 'বাংলা',
    voiceSwitch: 'Bangla mein baat karo',
    welcomeHeading: 'Nomoshkar! BharatVoice AI-te apnake swagoto.',
    welcomeSupporting: 'Apni apnar bhashay bolun. Ami apnake shahajjo korbo.',
    welcomeSpeech:
      'Nomoshkar! BharatVoice AI-te apnake swagoto. Apni Bangla, Hindi, Tamil ba Marathite kotha bolte paren.',
    micLabel: 'Bolte ekhane chapun',
    listeningLabel: 'Shunchi… Bolun',
    lowConfidence: 'Awaaz porishkar shona jayni. Doya kore abar bolun.',
    cancelled: 'Thik ache, kaajti batil kora hoyeche.',
    duplicateRamesh: 'Apnar contacts-e dujon Ramesh achen. Kake message pathaben?',
    contactFound: (name) => `${name} pawa geche. Ki message pathaben?`,
    confirmPrompt: (name, msg) =>
      `Apni ${name}-ke ei message pathate chan: ${msg}. Ami ki pathabo?`,
    messageSent: 'Message pathano hoye geche.',
    scamWarning:
      'Shabdhan! Ei SMS-ti UNSAFE scam. Ei link-e click korben na ebong OTP share korben na.',
    safeSms: 'Ei SMS-ti SAFE. Kono scam sanket pawa jayni.',
    callFraudWarning:
      'Shabdhan! Ei call-ti UNSAFE bhuyo call! Kono CBI officer digital arrest ba OTP chay na. Turont call kete din.',
    safeCallVerdict:
      'Ei call-ti SAFE. Kono OTP ba dhamki dewa hoyni.',
    helpText: "Apni bolte paren: 'WhatsApp kholo ar Ramesh ke message pathao' ba 'Bank message check koro'.",
    languageChanged: 'Thik ache, ekhon ami Bangla-y kotha bolbo.'
  },
  ta: {
    code: 'ta',
    bcp47: 'ta-IN',
    label: 'Tamil',
    nativeLabel: 'தமிழ்',
    voiceSwitch: 'Tamil mein baat karo',
    welcomeHeading: 'Vanakkam! BharatVoice AI-il ungalai varaverkirom.',
    welcomeSupporting: 'Ungal mozhiyil pesungal. Naan ungalukku udhavuven.',
    welcomeSpeech:
      'Vanakkam! BharatVoice AI-il ungalai varaverkirom. Neengal Tamil, Hindi, Bengali alladhu Marathiyil pesalam.',
    micLabel: 'Pesa inge azhuthungal',
    listeningLabel: 'Ketkiren… Pesungal',
    lowConfidence: 'Kural thelivaga ketkavillai. Thayavu seidhu meendum pesungal.',
    cancelled: 'Sari, indha seyal rathu seyyappattadhu.',
    duplicateRamesh: 'Ungal contacts-il irandu Ramesh ullanar. Yaarukku message anuppa vendum?',
    contactFound: (name) => `${name} kidaithuvittar. Enna message anuppa vendum?`,
    confirmPrompt: (name, msg) =>
      `Neengal ${name}-kku indha message anuppa virumbugireergal: ${msg}. Anuppattuma?`,
    messageSent: 'Message anuppappattadhu.',
    scamWarning:
      'Echarikkai! Indha SMS UNSAFE mosadi. Link-ai thodadheergal, OTP-ai pagiradheergal.',
    safeSms: 'Indha SMS SAFE. Mosadi arikuri illai.',
    callFraudWarning:
      'Echarikkai! Indha call UNSAFE mosadi azhaippu! Endha CBI adhikariyum digital arrest alladhu OTP ketka maattargal.',
    safeCallVerdict:
      'Indha call SAFE. Endha OTP alladhu mirattalum illai.',
    helpText: "Neengal sollalam: 'WhatsApp kholo aur Ramesh ko message bhejo' alladhu 'Bank message check karo'.",
    languageChanged: 'Sari, ippo naan Tamilil pesuven.'
  },
  mr: {
    code: 'mr',
    bcp47: 'mr-IN',
    label: 'Marathi',
    nativeLabel: 'मराठी',
    voiceSwitch: 'Marathi mein baat karo',
    welcomeHeading: 'Namaskar! BharatVoice AI madhye tumche swagat aahe.',
    welcomeSupporting: 'Tumhi tumchya bhashet bola. Mi tumhala madat karen.',
    welcomeSpeech:
      'Namaskar! BharatVoice AI madhye tumche swagat aahe. Tumhi Marathi, Hindi, Bengali kiwa Tamil madhye bolu shakta.',
    micLabel: 'Bolnyasathi daba',
    listeningLabel: 'Aikat aahe… Bola',
    lowConfidence: 'Aawaz spasta aala nahi. Krupaya punha bola.',
    cancelled: 'Thik aahe, he kaam radd kele aahe.',
    duplicateRamesh: 'Tumchya contacts madhye don Ramesh aahet. Konala message pathvaycha?',
    contactFound: (name) => `${name} sapadle. Kay message pathvaycha?`,
    confirmPrompt: (name, msg) =>
      `Tumhi ${name} yanna ha message pathvu ichhita: ${msg}. Mi pathvu ka?`,
    messageSent: 'Message pathavla gela aahe.',
    scamWarning:
      'Savdhan! Ha SMS UNSAFE scam aahe. Link var click karu naka aani OTP share karu naka.',
    safeSms: 'Ha SMS SAFE aahe. Yaat fasavnukichi chinhe nahit.',
    callFraudWarning:
      'Savdhan! Ha call UNSAFE fasavnukicha call aahe! Kontahi CBI adhikari digital arrest kiwa OTP magat nahi.',
    safeCallVerdict:
      'Ha call SAFE aahe. Yaat kontahi OTP kiwa dhamki nahi.',
    helpText: "Tumhi mhanu shakta: 'WhatsApp kholo aur Ramesh ko message bhejo' kiwa 'Bank message check karo'.",
    languageChanged: 'Thik aahe, aata mi Marathit bolen.'
  },
  hinglish: {
    code: 'hinglish',
    bcp47: 'en-IN',
    label: 'Hinglish',
    nativeLabel: 'Hinglish',
    voiceSwitch: 'Hinglish mein baat karo',
    welcomeHeading: 'Namaste! Welcome to BharatVoice AI.',
    welcomeSupporting: 'Speak naturally in your language. I am here to help safely.',
    welcomeSpeech:
      'Namaste! BharatVoice AI mein aapka swagat hai. Aap Hindi, Bengali, Tamil, Marathi ya Hinglish mein bol sakte hain.',
    micLabel: 'Bolne ke liye dabayein',
    listeningLabel: 'Listening… Please speak',
    lowConfidence: 'Aawaz saaf nahi aayi. Please try speaking again clearly.',
    cancelled: 'Action cancelled. No message was sent.',
    duplicateRamesh: 'Aapke contacts mein do Ramesh hain. Kise message bhejna hai?',
    contactFound: (name) => `${name} mil gaye. Kya message bhejna hai?`,
    confirmPrompt: (name, msg) =>
      `Aap ${name} ko yeh message bhejna chahte hain: ${msg}. Kya main bhej doon?`,
    messageSent: 'Message bhej diya gaya hai.',
    scamWarning:
      'Savdhan! Yeh SMS UNSAFE hai (Possible Bank Scam). Is link par click mat karein aur apna OTP kisi ke saath share mat karein.',
    safeSms: 'Yeh SMS SAFE hai. No scam indicators detected in this SMS.',
    callFraudWarning:
      'Alert! Yeh call UNSAFE hai! No real CBI officer conducts digital arrest or asks for OTP. Please end this call immediately!',
    safeCallVerdict:
      'This call is SAFE. No OTP request, money demand, or digital arrest threat was detected.',
    helpText:
      "Try: 'WhatsApp kholo aur Ramesh ko message bhejo' or 'Bank message check karo'.",
    languageChanged: 'Sure! Now I will speak in Hinglish.'
  }
};

export interface Contact {
  id: string;
  name: string;
  relation: string;
  phoneMasked: string;
  initials: string;
  rawPhoneNumber?: string;
  isRealDeviceContact?: boolean;
}

export const INITIAL_CONTACTS: Contact[] = [
  {
    id: 'contact_ramesh_sharma',
    name: 'Ramesh Sharma',
    relation: 'Family • Son',
    phoneMasked: '+91 98101 11101',
    initials: 'RS',
    rawPhoneNumber: '+919810111101',
    isRealDeviceContact: false
  },
  {
    id: 'contact_ramesh_kumar',
    name: 'Ramesh Kumar',
    relation: 'Neighbor • Clinic Friend',
    phoneMasked: '+91 98204 22204',
    initials: 'RK',
    rawPhoneNumber: '+919820422204',
    isRealDeviceContact: false
  },
  {
    id: 'contact_priya_verma',
    name: 'Priya Verma',
    relation: 'Family • Daughter',
    phoneMasked: '+91 97318 33318',
    initials: 'PV',
    rawPhoneNumber: '+919731833318',
    isRealDeviceContact: false
  },
  {
    id: 'contact_dr_mehta',
    name: 'Dr. Anil Mehta',
    relation: 'Family Doctor',
    phoneMasked: '+91 99450 44450',
    initials: 'AM',
    rawPhoneNumber: '+919945044450',
    isRealDeviceContact: false
  }
];

export interface SmsItem {
  id: string;
  sender: string;
  receivedTime: string;
  body: string;
}

export const DEMO_SCAM_SMS: SmsItem = {
  id: 'sms_sbi_kyc_scam',
  sender: 'VM-SBIKYC',
  receivedTime: 'Today, 10:15 AM',
  body: 'URGENT: Your SBI account will be blocked today. Update PAN KYC at bit.ly/sbi-kyc99 and share OTP.'
};

export const DEMO_SAFE_SMS: SmsItem = {
  id: 'sms_sbi_debit_safe',
  sender: 'AD-SBIINB',
  receivedTime: 'Today, 09:40 AM',
  body: 'Your SBI A/c XX4821 is debited by INR 450.00 at Apollo Pharmacy on 27-Nov. Avl Bal: INR 18,420.50.'
};

export const TODAYS_SMS_LIST: SmsItem[] = [
  DEMO_SCAM_SMS,
  DEMO_SAFE_SMS,
  {
    id: 'sms_lottery_scam',
    sender: 'JD-PRIZE9',
    receivedTime: 'Today, 08:55 AM',
    body: 'URGENT: You won INR 25,00,000 Lottery! Click tinyurl.com/claim-25lakh immediately and share OTP & UPI PIN.'
  },
  {
    id: 'sms_electricity_safe',
    sender: 'VM-BESCOM',
    receivedTime: 'Today, 08:10 AM',
    body: 'Thank you! Electricity Bill of INR 1,120 for Account 882104 has been received. Receipt No. B99412.'
  },
  {
    id: 'sms_clinic_safe',
    sender: 'AX-APCLIN',
    receivedTime: 'Today, 07:30 AM',
    body: 'Reminder: Your routine health checkup with Dr. Anil Mehta is confirmed for tomorrow at 10:30 AM.'
  }
];

export const DEMO_FRAUD_CALL_CALLER = '+91 140-882-0911 (Unknown Caller)';
export const DEMO_FRAUD_CALL_TRANSCRIPT =
  'Main CBI officer bol raha hoon... Aap digital arrest mein hain... Apna OTP batayein.';

export const DEMO_SAFE_CALL_CALLER = '+91 99450 44450 (Apollo Clinic Desk)';
export const DEMO_SAFE_CALL_TRANSCRIPT =
  'Namaste ji, main Apollo Clinic se bol raha hoon. Kal subah 10 baje Dr. Anil Mehta ke saath aapka routine checkup hai. Dhanyavaad.';

export function normalizeTranscript(raw: string): string {
  let out = raw
    .trim()
    .replace(/[।,!?.;:]+/g, ' ')
    .replace(/\s+/g, ' ')
    .toLowerCase();

  const rules: Array<[RegExp, string]> = [
    [/\b(whats\s*app|wats\s*ap|whatsap|watsap|bhatsap|vatsap|whatsup)\b/gi, 'whatsapp'],
    [/\b(mesaj|mesej|massege|massage|sandesh)\b/gi, 'message'],
    [/\b(baink|byank)\b/gi, 'bank'],
    [/\b(dawa|dava|davai)\b/gi, 'dawai'],
    [/\brames\b/gi, 'ramesh'],
    [/\bbengali\b/gi, 'bangla'],
    [/\bo\s*t\s*p\b/gi, 'otp']
  ];

  for (const [pattern, replacement] of rules) {
    out = out.replace(pattern, replacement);
  }
  return out.replace(/\s+/g, ' ').trim();
}

export interface RiskIndicator {
  title: string;
  explanation: string;
}

export interface ScamAnalysis {
  sms: SmsItem;
  riskLevel: 'HIGH_RISK' | 'CAUTION' | 'SAFE';
  isSafe: boolean;
  badgeText: string;
  headline: string;
  indicators: RiskIndicator[];
  safetyNote: string;
}

export function analyzeSms(sms: SmsItem): ScamAnalysis {
  const body = sms.body;
  const lower = body.toLowerCase();
  const indicators: RiskIndicator[] = [];

  if (
    ['urgent', 'blocked today', 'will be blocked', 'suspended', 'deactivate', 'you won'].some((k) =>
      lower.includes(k)
    )
  ) {
    indicators.push({
      title: 'Urgent Threat / Pressure',
      explanation: 'Claims your account will be blocked today or creates urgency to rush you.'
    });
  }

  const shortUrl = body.match(/\b(bit\.ly|tinyurl\.com|t\.co|goo\.gl|rb\.gy)\/\S*/i);
  if (shortUrl) {
    indicators.push({
      title: 'Suspicious Shortened Link',
      explanation: `Uses an unfamiliar shortened URL (${shortUrl[0]}) instead of an official bank app.`
    });
  }

  const asksOtp =
    ['share otp', 'send otp', 'otp', 'cvv', 'atm pin', 'upi pin'].some((k) =>
      lower.includes(k)
    ) && !lower.includes('never share otp') && !lower.includes('do not share otp');
  if (asksOtp) {
    indicators.push({
      title: 'OTP / PIN Request',
      explanation: 'Requests sensitive OTP or banking credentials. Real banks never ask you to share OTPs.'
    });
  }

  if (indicators.length >= 2) {
    return {
      sms,
      riskLevel: 'HIGH_RISK',
      isSafe: false,
      badgeText: 'UNSAFE 🚨',
      headline: 'Possible Scam Detected',
      indicators,
      safetyNote:
        'UNSAFE: Multiple phishing indicators detected. Never click unknown links or share OTPs.'
    };
  }
  if (indicators.length === 1) {
    return {
      sms,
      riskLevel: 'CAUTION',
      isSafe: false,
      badgeText: 'UNSAFE 🚨',
      headline: 'Use Caution With This Message',
      indicators,
      safetyNote: 'CAUTION: One warning cue appeared. Verify directly with your bank branch.'
    };
  }
  return {
    sms,
    riskLevel: 'SAFE',
    isSafe: true,
    badgeText: 'SAFE ✅',
    headline: 'Safe Message (Surakshit)',
    indicators: [],
    safetyNote: 'SAFE: No urgent threat, shortened link, or OTP request found in this SMS.'
  };
}

export interface CallAnalysis {
  callerDisplay: string;
  transcript: string;
  riskLevel: 'HIGH_RISK' | 'CAUTION' | 'SAFE';
  isSafe: boolean;
  badgeText: string;
  headline: string;
  explanations: RiskIndicator[];
}

export function analyzeCallTranscript(
  transcript: string,
  callerDisplay = DEMO_FRAUD_CALL_CALLER
): CallAnalysis {
  const lower = transcript.toLowerCase();
  const explanations: RiskIndicator[] = [];

  if (['cbi officer', 'police officer', 'cyber crime', 'customs officer'].some((k) => lower.includes(k))) {
    explanations.push({
      title: 'Possible Government Official Impersonation',
      explanation: 'Caller claims to be a CBI or government officer to create authority pressure.'
    });
  }
  if (['digital arrest', 'arrest warrant', 'kisi ko mat batana'].some((k) => lower.includes(k))) {
    explanations.push({
      title: 'Digital Arrest Intimidation',
      explanation: 'Threatens "digital arrest" — no legitimate Indian agency conducts phone or video arrests.'
    });
  }
  if (['otp', 'o t p', 'bank password', 'transfer money'].some((k) => lower.includes(k))) {
    explanations.push({
      title: 'Sensitive OTP Request',
      explanation: 'Asks for your OTP or banking details during the call. Genuine officials never ask for OTPs.'
    });
  }

  if (explanations.length >= 2) {
    return {
      callerDisplay,
      transcript,
      riskLevel: 'HIGH_RISK',
      isSafe: false,
      badgeText: 'UNSAFE • FRAUD CALL 🚨',
      headline: 'Potential Fraudulent Call',
      explanations
    };
  }
  if (explanations.length === 1) {
    return {
      callerDisplay,
      transcript,
      riskLevel: 'CAUTION',
      isSafe: false,
      badgeText: 'UNSAFE • CAUTION 🚨',
      headline: 'Stay Alert on This Call',
      explanations
    };
  }
  return {
    callerDisplay,
    transcript,
    riskLevel: 'SAFE',
    isSafe: true,
    badgeText: 'SAFE CALL ✅',
    headline: 'Safe Call (Surakshit Call)',
    explanations: []
  };
}
