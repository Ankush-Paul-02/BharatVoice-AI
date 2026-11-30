import React, { useEffect, useRef, useState } from 'react';
import {
  analyzeCallTranscript,
  analyzeSms,
  CallAnalysis,
  Contact,
  DEMO_FRAUD_CALL_CALLER,
  DEMO_FRAUD_CALL_TRANSCRIPT,
  DEMO_SAFE_CALL_CALLER,
  DEMO_SAFE_CALL_TRANSCRIPT,
  DEMO_SCAM_SMS,
  INITIAL_CONTACTS,
  LANGUAGES,
  normalizeTranscript,
  ScamAnalysis,
  SmsItem,
  SupportedLanguage,
  TODAYS_SMS_LIST
} from './engine';

type InteractionState =
  | { type: 'IDLE' }
  | { type: 'LISTENING' }
  | { type: 'PROCESSING'; transcript: string }
  | { type: 'CLARIFY_CONTACT'; prompt: string; candidates: Contact[] }
  | { type: 'COMPOSE_MESSAGE'; contact: Contact; prompt: string }
  | { type: 'CONFIRMATION'; recipient: Contact; message: string; prompt: string }
  | { type: 'EXECUTING'; recipient: Contact; message: string }
  | { type: 'COMPLETED'; recipient: Contact; message: string; headline: string }
  | { type: 'LOW_CONFIDENCE'; heard: string; confidence: number; message: string };

type CallPhase = 'CALLER_SPEAKING' | 'APP_VERDICT_SPEAKING' | 'VERDICT_READY';

type JudgePopupTopic = 'OVERVIEW' | 'WHATSAPP' | 'REAL_SMS' | 'REAL_CALL';

interface ChatItem {
  id: string;
  role: 'user' | 'assistant' | 'system';
  text: string;
}

export default function App() {
  const [language, setLanguage] = useState<SupportedLanguage>('hi');
  const [contacts, setContacts] = useState<Contact[]>(INITIAL_CONTACTS);
  const [showAddContactForm, setShowAddContactForm] = useState(false);
  const [newContactName, setNewContactName] = useState('');
  const [newContactPhone, setNewContactPhone] = useState('');

  const [state, setState] = useState<InteractionState>({ type: 'IDLE' });
  const [liveTranscript, setLiveTranscript] = useState('');
  const [latestResponse, setLatestResponse] = useState(LANGUAGES.hi.welcomeSpeech);
  const [, setHistory] = useState<ChatItem[]>([]);
  const [showKeyboard, setShowKeyboard] = useState(false);
  const [textInput, setTextInput] = useState('');

  const [todaysSmsResults] = useState<ScamAnalysis[]>(() =>
    TODAYS_SMS_LIST.map((item) => analyzeSms(item))
  );
  const [scamAnalysis, setScamAnalysis] = useState<ScamAnalysis | null>(null);

  const [callAnalysis, setCallAnalysis] = useState<CallAnalysis | null>(null);
  const [callPhase, setCallPhase] = useState<CallPhase>('CALLER_SPEAKING');
  const [callSpokenVerdict, setCallSpokenVerdict] = useState('');
  const [callScreenOpen, setCallScreenOpen] = useState(false);
  const [callSeconds, setCallSeconds] = useState(1);

  const [judgePopupTopic, setJudgePopupTopic] = useState<JudgePopupTopic | null>(null);
  const shownJudgeTopicsRef = useRef<Set<JudgePopupTopic>>(new Set());
  const [mobileFrameMode, setMobileFrameMode] = useState(false);

  const recognitionRef = useRef<any>(null);
  const callTimerTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const smsSectionRef = useRef<HTMLElement | null>(null);

  const strings = LANGUAGES[language];

  const openJudgePopup = (topic: JudgePopupTopic, onlyOnce = false) => {
    if (onlyOnce) {
      if (shownJudgeTopicsRef.current.has(topic)) return;
      shownJudgeTopicsRef.current.add(topic);
    }
    setJudgePopupTopic(topic);
  };

  const stopSpeechAndVibration = () => {
    if (callTimerTimeoutRef.current !== null) {
      clearTimeout(callTimerTimeoutRef.current);
      callTimerTimeoutRef.current = null;
    }
    try {
      window.speechSynthesis?.cancel();
      navigator.vibrate?.(0);
    } catch {
      // Ignore unsupported browser APIs
    }
  };

  const speak = (text: string, langCode: SupportedLanguage = language) => {
    if (typeof window === 'undefined' || typeof window.speechSynthesis === 'undefined') return;
    try {
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(text);
      utter.lang = LANGUAGES[langCode].bcp47;
      utter.pitch = 1.08;
      utter.rate = 0.92;
      window.speechSynthesis.speak(utter);
    } catch {
      // Graceful fallback
    }
  };

  /**
   * Two-Voice Call Dialogue:
   * 1) Fake Caller Voice from the other side speaks first (deep pitch 0.65)
   * 2) BharatVoice AI Assistant Voice speaks right after (clear pitch 1.1) announcing SAFE or UNSAFE
   */
  const speakCallerThenAppVerdict = (
    callerText: string,
    verdictText: string,
    isSafe: boolean
  ) => {
    stopSpeechAndVibration();
    setCallPhase('CALLER_SPEAKING');

    let verdictStarted = false;
    const startVerdict = () => {
      if (verdictStarted) return;
      verdictStarted = true;
      setCallPhase('APP_VERDICT_SPEAKING');
      setLatestResponse(verdictText);
      if (!isSafe) {
        navigator.vibrate?.([260, 140, 260, 140, 360]);
      }
      if (typeof window !== 'undefined' && typeof window.speechSynthesis !== 'undefined') {
        try {
          window.speechSynthesis.cancel();
          const verdictUtter = new SpeechSynthesisUtterance(verdictText);
          verdictUtter.lang = strings.bcp47;
          verdictUtter.pitch = 1.1;
          verdictUtter.rate = 0.93;
          verdictUtter.onend = () => setCallPhase('VERDICT_READY');
          window.speechSynthesis.speak(verdictUtter);
        } catch {
          setCallPhase('VERDICT_READY');
        }
      } else {
        setCallPhase('VERDICT_READY');
      }
    };

    if (typeof window !== 'undefined' && typeof window.speechSynthesis !== 'undefined') {
      try {
        const callerUtter = new SpeechSynthesisUtterance(callerText);
        callerUtter.lang = strings.bcp47;
        callerUtter.pitch = 0.65;
        callerUtter.rate = 0.88;
        callerUtter.onend = () => {
          callTimerTimeoutRef.current = setTimeout(startVerdict, 400);
        };
        callerUtter.onerror = () => startVerdict();
        window.speechSynthesis.speak(callerUtter);
        callTimerTimeoutRef.current = setTimeout(startVerdict, 5200);
      } catch {
        startVerdict();
      }
    } else {
      callTimerTimeoutRef.current = setTimeout(startVerdict, 2500);
    }
  };

  const appendHistory = (role: ChatItem['role'], text: string) => {
    setHistory((prev) => [...prev.slice(-14), { id: `${Date.now()}_${Math.random()}`, role, text }]);
  };

  useEffect(() => {
    if (!callScreenOpen) return;
    setCallSeconds(1);
    const id = window.setInterval(() => setCallSeconds((s) => s + 1), 1000);
    return () => window.clearInterval(id);
  }, [callScreenOpen, callAnalysis?.callerDisplay]);

  const handleLanguageChange = (nextLang: SupportedLanguage) => {
    setLanguage(nextLang);
    const msg = LANGUAGES[nextLang].languageChanged;
    setLatestResponse(msg);
    appendHistory('assistant', msg);
    speak(msg, nextLang);
  };

  const handleCancel = () => {
    stopSpeechAndVibration();
    const msg = strings.cancelled;
    setState({ type: 'IDLE' });
    setLatestResponse(msg);
    appendHistory('assistant', msg);
    speak(msg);
  };

  const selectContact = (contact: Contact) => {
    const prompt = strings.contactFound(contact.name);
    setState({ type: 'COMPOSE_MESSAGE', contact, prompt });
    setLatestResponse(prompt);
    appendHistory('assistant', prompt);
    speak(prompt);
  };

  const handleAddRealContact = () => {
    const cleanName = newContactName.trim() || 'Real Contact';
    const cleanPhone = newContactPhone.trim() || '+91 98000 00000';
    const initials =
      cleanName
        .split(/\s+/)
        .map((p) => p[0]?.toUpperCase() || '')
        .join('')
        .slice(0, 2) || 'RC';
    const created: Contact = {
      id: `real_${Date.now()}`,
      name: cleanName,
      relation: 'Real Contact',
      phoneMasked: cleanPhone,
      initials,
      rawPhoneNumber: cleanPhone,
      isRealDeviceContact: true
    };
    setContacts((prev) => [created, ...prev]);
    setShowAddContactForm(false);
    setNewContactName('');
    setNewContactPhone('');
    selectContact(created);
  };

  const openRealWhatsAppOrSms = (contact: Contact, messageBody: string) => {
    openJudgePopup('WHATSAPP');
    const digits = (contact.rawPhoneNumber || contact.phoneMasked).replace(/\D/g, '');
    const encoded = encodeURIComponent(messageBody);
    const url = digits ? `https://wa.me/${digits}?text=${encoded}` : `https://wa.me/?text=${encoded}`;
    window.open(url, '_blank', 'noopener,noreferrer');
    confirmAndSend();
  };

  const confirmAndSend = () => {
    if (state.type !== 'CONFIRMATION') return;
    const { recipient, message } = state;
    setState({ type: 'EXECUTING', recipient, message });
    window.setTimeout(() => {
      const doneMsg = strings.messageSent;
      setState({ type: 'COMPLETED', recipient, message, headline: doneMsg });
      setLatestResponse(doneMsg);
      appendHistory('assistant', doneMsg);
      speak(doneMsg);
    }, 350);
  };

  const triggerScamSms = () => {
    openJudgePopup('REAL_SMS', true);
    analyzeCurrentSms(DEMO_SCAM_SMS);
  };

  const analyzeCurrentSms = (target: SmsItem) => {
    const result = analyzeSms(target);
    setScamAnalysis(result);
    const spoken = result.isSafe
      ? `Sender ${target.sender} ka yeh SMS SAFE hai. ${strings.safeSms}`
      : `Savdhan! Sender ${target.sender} ka yeh SMS UNSAFE scam hai! ${strings.scamWarning}`;
    setLatestResponse(spoken);
    appendHistory('system', `SMS Checked (${target.sender}): ${target.body}`);
    appendHistory('assistant', spoken);
    if (!result.isSafe) {
      navigator.vibrate?.([220, 120, 220]);
    }
    speak(spoken);
  };

  const speakTodaysSmsSummary = () => {
    const safeCount = todaysSmsResults.filter((r) => r.isSafe).length;
    const unsafeCount = todaysSmsResults.length - safeCount;
    const summary = `Aaj aapke inbox mein kul ${todaysSmsResults.length} SMS hain. Inmein se ${safeCount} SMS bilkul SAFE hain, aur ${unsafeCount} SMS UNSAFE scam hain. Lal rang wale UNSAFE SMS ke kisi bhi link par click mat karein.`;
    setLatestResponse(summary);
    appendHistory('assistant', summary);
    speak(summary);
  };

  const startCallScenario = (isFakeScam: boolean) => {
    openJudgePopup('REAL_CALL', true);
    const caller = isFakeScam ? DEMO_FRAUD_CALL_CALLER : DEMO_SAFE_CALL_CALLER;
    const transcript = isFakeScam ? DEMO_FRAUD_CALL_TRANSCRIPT : DEMO_SAFE_CALL_TRANSCRIPT;
    const verdict = isFakeScam ? strings.callFraudWarning : strings.safeCallVerdict;
    const analysis = analyzeCallTranscript(transcript, caller);

    setCallAnalysis(analysis);
    setCallSpokenVerdict(verdict);
    setCallScreenOpen(true);
    setLatestResponse(`📞 Other Side Caller Speaking: "${transcript}"`);
    appendHistory('system', `Call started (${caller}): "${transcript}"`);
    appendHistory('assistant', verdict);

    speakCallerThenAppVerdict(transcript, verdict, analysis.isSafe);
  };

  const endDemoCall = () => {
    stopSpeechAndVibration();
    setCallScreenOpen(false);
    setCallAnalysis(null);
    setState({ type: 'IDLE' });
    const safeMsg = 'Call band kar di gayi hai. Aap surakshit hain.';
    setLatestResponse(safeMsg);
    appendHistory('assistant', safeMsg);
    speak(safeMsg);
  };

  const triggerNoiseRecovery = (heard = 'hmm... bhat... [background noise]', confidence = 0.42) => {
    const msg = strings.lowConfidence;
    setLiveTranscript(heard);
    setState({ type: 'LOW_CONFIDENCE', heard, confidence, message: msg });
    setLatestResponse(msg);
    appendHistory('assistant', msg);
    speak(msg);
  };

  const processCommand = (raw: string, confidence: number | null = null) => {
    const trimmed = raw.trim();
    if (!trimmed) return;

    if (confidence !== null && confidence < 0.6) {
      triggerNoiseRecovery(trimmed, confidence);
      return;
    }

    setLiveTranscript(trimmed);
    appendHistory('user', trimmed);
    const norm = normalizeTranscript(trimmed);

    if (['cancel', 'ruko', 'band karo', 'mat karo', 'radd'].some((k) => norm.includes(k))) {
      handleCancel();
      return;
    }

    if (norm.includes('baat karo') || norm.includes('speak') || norm.includes('language')) {
      if (norm.includes('hinglish')) return handleLanguageChange('hinglish');
      if (norm.includes('hindi')) return handleLanguageChange('hi');
      if (norm.includes('bangla')) return handleLanguageChange('bn');
      if (norm.includes('tamil')) return handleLanguageChange('ta');
      if (norm.includes('marathi')) return handleLanguageChange('mr');
    }

    if (state.type === 'CONFIRMATION') {
      if (['haan', 'yes', 'bhej', 'confirm'].some((k) => norm.includes(k))) {
        confirmAndSend();
        return;
      }
      if (['nahi', 'no'].some((k) => norm.includes(k))) {
        handleCancel();
        return;
      }
    }

    if (state.type === 'CLARIFY_CONTACT') {
      if (norm.includes('pehle') || norm.includes('first') || norm.includes('sharma') || norm === '1') {
        selectContact(state.candidates[0]);
        return;
      }
      if (
        (norm.includes('doosre') || norm.includes('dusre') || norm.includes('second') || norm.includes('kumar') || norm === '2') &&
        state.candidates[1]
      ) {
        selectContact(state.candidates[1]);
        return;
      }
    }

    if (state.type === 'COMPOSE_MESSAGE') {
      const prompt = strings.confirmPrompt(state.contact.name, trimmed);
      setState({
        type: 'CONFIRMATION',
        recipient: state.contact,
        message: trimmed,
        prompt
      });
      setLatestResponse(prompt);
      appendHistory('assistant', prompt);
      speak(prompt);
      return;
    }

    if (
      (norm.includes('bank') || norm.includes('sms') || norm.includes('scam')) &&
      (norm.includes('asli') || norm.includes('check') || norm.includes('fake') || norm.includes('scam'))
    ) {
      openJudgePopup('REAL_SMS', true);
      analyzeCurrentSms(DEMO_SCAM_SMS);
      return;
    }

    if (norm.includes('fake call') || norm.includes('digital arrest') || norm.includes('cbi')) {
      startCallScenario(true);
      return;
    }

    if (norm.includes('message') || norm.includes('bhejo') || norm.includes('whatsapp')) {
      openJudgePopup('WHATSAPP', true);
      const prompt = strings.duplicateRamesh;
      setState({ type: 'CLARIFY_CONTACT', prompt, candidates: contacts });
      setLatestResponse(prompt);
      appendHistory('assistant', prompt);
      speak(prompt);
      return;
    }

    if (norm.includes('madad') || norm.includes('help')) {
      setLatestResponse(strings.helpText);
      appendHistory('assistant', strings.helpText);
      speak(strings.helpText);
      return;
    }

    const fallback = strings.helpText;
    setState({ type: 'IDLE' });
    setLatestResponse(fallback);
    appendHistory('assistant', fallback);
    speak(fallback);
  };

  const handleMicPress = () => {
    if (state.type === 'LISTENING') {
      recognitionRef.current?.stop();
      setState({ type: 'IDLE' });
      return;
    }
    stopSpeechAndVibration();
    const SpeechRec = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (!SpeechRec) {
      setState({ type: 'LISTENING' });
      const msg = 'Listening in browser demo mode. Tap any voice command card or type below.';
      setLatestResponse(msg);
      speak(msg);
      return;
    }
    try {
      const rec = new SpeechRec();
      rec.lang = strings.bcp47;
      rec.interimResults = true;
      rec.maxAlternatives = 1;
      rec.onstart = () => setState({ type: 'LISTENING' });
      rec.onresult = (event: any) => {
        const res = event.results[event.results.length - 1];
        const transcript = res[0]?.transcript || '';
        setLiveTranscript(transcript);
        if (res.isFinal) {
          const conf = typeof res[0]?.confidence === 'number' && res[0].confidence > 0 ? res[0].confidence : null;
          processCommand(transcript, conf);
        }
      };
      rec.onerror = () => {
        setState({ type: 'IDLE' });
        setShowKeyboard(true);
      };
      rec.onend = () => {
        setState((prev) => (prev.type === 'LISTENING' ? { type: 'IDLE' } : prev));
      };
      recognitionRef.current = rec;
      rec.start();
    } catch {
      setState({ type: 'IDLE' });
    }
  };

  const renderAppleTopNav = () => (
    <>
      <nav className="apple-global-nav" aria-label="Primary Navigation">
        <div className="apple-nav-inner">
          <button
            type="button"
            className="apple-brand-btn"
            onClick={() => {
              if (callScreenOpen) endDemoCall();
            }}
          >
            <span className="apple-brand-glyph">🎙</span>
            <span className="apple-brand-text">BharatVoice AI</span>
          </button>

          <div className="apple-nav-links">
            <button type="button" className="apple-nav-item" onClick={handleMicPress}>
              Voice Assistant
            </button>
            <button
              type="button"
              className="apple-nav-item"
              onClick={() => processCommand('WhatsApp kholo aur Ramesh ko message bhejo.')}
            >
              WhatsApp
            </button>
            <button type="button" className="apple-nav-item" onClick={triggerScamSms}>
              Scam Shield
            </button>
            <button
              type="button"
              className="apple-nav-item"
              onClick={() => startCallScenario(true)}
            >
              Call Guard
            </button>
            <button
              type="button"
              className="apple-nav-item"
              onClick={() => openJudgePopup('OVERVIEW')}
            >
              For Judges
            </button>
            <a
              href="./BharatVoice_AI_Pitch_Deck.pdf"
              download="BharatVoice_AI_Pitch_Deck.pdf"
              className="apple-nav-item"
              style={{ textDecoration: 'none' }}
            >
              📄 Pitch Deck PDF
            </a>
          </div>

          <div className="apple-nav-actions">
            <button
              type="button"
              className="apple-view-pill"
              onClick={() => setMobileFrameMode((v) => !v)}
              title="Toggle between Apple Store full responsive view and 390px mobile frame"
            >
              {mobileFrameMode ? '🖥 Store View' : '📱 390px Frame'}
            </button>

            <label className="apple-lang-wrap">
              <span className="sr-only">Language</span>
              <select
                aria-label="Select language"
                className="apple-lang-select"
                value={language}
                onChange={(e) => handleLanguageChange(e.target.value as SupportedLanguage)}
              >
                {Object.values(LANGUAGES).map((l) => (
                  <option key={l.code} value={l.code}>
                    {l.label} ({l.nativeLabel})
                  </option>
                ))}
              </select>
            </label>
          </div>
        </div>
      </nav>

      {/* Apple Store Ribbon Banner */}
      <div className="apple-ribbon-bar">
        <span>
          Designed for Indian senior citizens aged 60–75. Every alert and action is spoken out loud
          in regional languages.{' '}
        </span>
        <button
          type="button"
          className="apple-ribbon-link"
          onClick={() => openJudgePopup('OVERVIEW')}
        >
          See Judge Note on Real Android Device ⊕
        </button>
        {'  |  '}
        <a
          href="./BharatVoice_AI_Pitch_Deck.pdf"
          download="BharatVoice_AI_Pitch_Deck.pdf"
          className="apple-ribbon-link"
          style={{ textDecoration: 'none' }}
        >
          Download Pitch Deck PDF ↗
        </a>
      </div>
    </>
  );

  const renderJudgePopupModal = () => {
    if (!judgePopupTopic) return null;

    const judgeSpokenNote =
      'Note for Hackathon Judges: Native WhatsApp intent launching, live SIM SMS inbox reading, and hardware call audio and vibration require a real Android device. In this browser prototype, simulated contacts, Today’s 5 sample SMS messages, and two-voice Web Speech synthesis are active.';

    return (
      <div
        className="judge-modal-backdrop"
        role="dialog"
        aria-modal="true"
        aria-labelledby="judge-modal-title"
        onClick={() => setJudgePopupTopic(null)}
      >
        <div className="judge-modal-card" onClick={(e) => e.stopPropagation()}>
          <div className="apple-card-top">
            <div>
              <span className="apple-eyebrow eyebrow-blue">FOR HACKATHON JUDGES</span>
              <h2 id="judge-modal-title" className="judge-modal-title">
                Real Android Device vs. Web Prototype.
              </h2>
            </div>
            <button
              type="button"
              className="apple-close-btn"
              onClick={() => setJudgePopupTopic(null)}
              aria-label="Close Judge Popup"
            >
              ✕
            </button>
          </div>

          <p className="judge-modal-intro">
            BharatVoice AI is built natively in <strong>Kotlin + Jetpack Compose</strong>. Because
            browser sandboxes cannot access Android OS telephony or SIM hardware, here is how these
            three features operate on a <strong>Real Android Device</strong> compared to this{' '}
            <strong>Web Prototype</strong>:
          </p>

          <div className="judge-feature-list">
            <div
              className={`judge-feature-item ${
                judgePopupTopic === 'WHATSAPP' || judgePopupTopic === 'OVERVIEW'
                  ? 'judge-feature-active'
                  : ''
              }`}
            >
              <div className="judge-feature-header">
                <strong>1. WhatsApp & Real Device Contacts</strong>
                <span className="judge-tag">Requires Real Android Device</span>
              </div>
              <p>
                <strong>On Real Android Device (APK):</strong> Reads phonebook contacts via{' '}
                <code>ContactsContract</code> (<code>READ_CONTACTS</code>) and launches the
                installed <strong>WhatsApp App</strong> or native <strong>SMS App</strong> directly
                after voice confirmation.
              </p>
              <p className="judge-web-note">
                <strong>In Web Demo:</strong> Demonstrates duplicate contact disambiguation (
                <em>Ramesh Sharma vs Ramesh Kumar</em>), allows entering any custom mobile number,
                and opens <code>wa.me</code>.
              </p>
            </div>

            <div
              className={`judge-feature-item ${
                judgePopupTopic === 'REAL_SMS' || judgePopupTopic === 'OVERVIEW'
                  ? 'judge-feature-active'
                  : ''
              }`}
            >
              <div className="judge-feature-header">
                <strong>2. Real Today’s SMS Inbox (Safe vs Unsafe)</strong>
                <span className="judge-tag">Requires Real Android Device</span>
              </div>
              <p>
                <strong>On Real Android Device (APK):</strong> Queries live incoming SMS messages
                from the phone’s SIM inbox via <code>Telephony.Sms.Inbox</code> (
                <code>READ_SMS</code>) and marks each today’s SMS as <strong>SAFE ✅</strong> or{' '}
                <strong>UNSAFE 🚨</strong> out loud.
              </p>
              <p className="judge-web-note">
                <strong>In Web Demo:</strong> Preloads 5 realistic Today’s SMS messages (3 SAFE ✅
                and 2 UNSAFE 🚨 phishing/KYC scams) with 1-tap voice analysis.
              </p>
            </div>

            <div
              className={`judge-feature-item ${
                judgePopupTopic === 'REAL_CALL' || judgePopupTopic === 'OVERVIEW'
                  ? 'judge-feature-active'
                  : ''
              }`}
            >
              <div className="judge-feature-header">
                <strong>3. Real Call Simulation & Two-Voice Audio</strong>
                <span className="judge-tag">Requires Real Android Device</span>
              </div>
              <p>
                <strong>On Real Android Device (APK):</strong> Uses Android{' '}
                <code>AudioManager</code>, dual-pitch native <code>TextToSpeech</code> (Caller Voice{' '}
                <code>0.68f</code> → BharatVoice Verdict <code>1.08f</code>), and{' '}
                <code>VibratorManager</code> hardware danger alerts.
              </p>
              <p className="judge-web-note">
                <strong>In Web Demo:</strong> Runs an interactive 2-Voice Call Simulation using Web
                Speech synthesis (Step 1: Fake Caller speaks → Step 2: App announces Safe/Unsafe).
              </p>
            </div>
          </div>

          <div className="judge-modal-actions">
            <button
              type="button"
              className="apple-btn apple-btn-secondary"
              onClick={() => speak(judgeSpokenNote)}
            >
              🔊 Hear Judge Note Out Loud
            </button>
            <button
              type="button"
              className="apple-btn apple-btn-primary"
              onClick={() => setJudgePopupTopic(null)}
            >
              Got It — Continue Demo
            </button>
          </div>
        </div>
      </div>
    );
  };

  if (callScreenOpen && callAnalysis) {
    const mins = String(Math.floor(callSeconds / 60)).padStart(2, '0');
    const secs = String(callSeconds % 60).padStart(2, '0');
    return (
      <div className="apple-page">
        {renderJudgePopupModal()}
        {renderAppleTopNav()}

        <main className={`apple-main ${mobileFrameMode ? 'apple-main-mobile' : ''}`}>
          {/* Apple Editorial Hero Header for Call Guard */}
          <header className="apple-hero-header">
            <div className="apple-hero-title-wrap">
              <h1 className="apple-hero-title">
                Call Guard.{' '}
                <span className="apple-hero-muted">
                  Real-time two-voice scam call protection.
                </span>
              </h1>
            </div>
            <div className="apple-hero-aside">
              <button
                type="button"
                className="apple-specialist-link"
                onClick={() => openJudgePopup('REAL_CALL')}
              >
                ⚖️ Why live call audio needs a real Android device ↗
              </button>
              <div className="apple-pill-switch">
                <button
                  type="button"
                  className={`apple-chip-btn ${!callAnalysis.isSafe ? 'apple-chip-danger' : ''}`}
                  onClick={() => startCallScenario(true)}
                >
                  🚨 Fake CBI Scam Call
                </button>
                <button
                  type="button"
                  className={`apple-chip-btn ${callAnalysis.isSafe ? 'apple-chip-safe' : ''}`}
                  onClick={() => startCallScenario(false)}
                >
                  ✅ Safe Clinic Call
                </button>
              </div>
            </div>
          </header>

          {/* Two-Column Apple Bento Grid for Call Dialogue */}
          <div className="apple-bento-grid">
            {/* Card 1: Dark Pro Card for Other Side Caller Voice */}
            <section className="apple-bento-card apple-card-dark">
              <div className="apple-card-top">
                <span className="apple-eyebrow eyebrow-orange">
                  {callPhase === 'CALLER_SPEAKING'
                    ? 'STEP 1 • CALLER SPEAKING NOW'
                    : 'STEP 1 • OTHER SIDE CALLER VOICE'}
                </span>
                <span className="apple-timer-pill">
                  {mins}:{secs}
                </span>
              </div>
              <h2 className="apple-bento-title">{callAnalysis.callerDisplay}</h2>
              <p className="apple-bento-sub">
                Simulated voice from the other end of the phone call:
              </p>

              <div className="apple-quote-panel dark-quote-panel">
                <p className="apple-quote-text">“{callAnalysis.transcript}”</p>
              </div>

              <div className="apple-list-stack">
                {callAnalysis.explanations.map((item, i) => (
                  <div key={item.title} className="apple-detail-tile dark-detail-tile">
                    <strong>
                      {i + 1}. {item.title}
                    </strong>
                    <p>{item.explanation}</p>
                  </div>
                ))}
              </div>
            </section>

            {/* Card 2: Light High-Contrast Card for BharatVoice AI Safe/Unsafe Verdict */}
            <section
              className={`apple-bento-card ${
                callAnalysis.isSafe ? 'apple-card-safe-border' : 'apple-card-danger-border'
              }`}
              role="alert"
              aria-live="assertive"
            >
              <div className="apple-card-top">
                <span
                  className={`apple-status-pill ${
                    callAnalysis.isSafe ? 'pill-safe' : 'pill-unsafe'
                  }`}
                >
                  {callAnalysis.badgeText}
                </span>
                {callPhase === 'APP_VERDICT_SPEAKING' && (
                  <span className="apple-speaking-tag">🔊 BharatVoice Speaking…</span>
                )}
              </div>

              <h2
                className={`apple-bento-title ${
                  callAnalysis.isSafe ? 'text-safe' : 'text-danger'
                }`}
              >
                {callAnalysis.headline}
              </h2>

              <div className="apple-quote-panel">
                <div className="apple-eyebrow eyebrow-blue">
                  STEP 2 • BHARATVOICE AI SPEAKS OUT LOUD
                </div>
                <p className="apple-quote-text">“{callSpokenVerdict}”</p>
              </div>

              <div className="apple-action-stack">
                <button
                  type="button"
                  className="apple-btn apple-btn-danger-large"
                  onClick={endDemoCall}
                >
                  END DEMO CALL (Call Kaatein)
                </button>

                <button
                  type="button"
                  className="apple-btn apple-btn-secondary"
                  onClick={() =>
                    speakCallerThenAppVerdict(
                      callAnalysis.transcript,
                      callSpokenVerdict,
                      callAnalysis.isSafe
                    )
                  }
                >
                  🔊 Replay Both Voices (Caller → App Verdict)
                </button>
              </div>
            </section>
          </div>
        </main>

        <footer className="apple-floating-dock">
          <div className="apple-dock-pill">
            <button
              type="button"
              className="apple-btn apple-btn-danger-large"
              onClick={endDemoCall}
            >
              End Demo Call • Call Kaatein
            </button>
          </div>
        </footer>
      </div>
    );
  }

  const safeSmsCount = todaysSmsResults.filter((r) => r.isSafe).length;
  const unsafeSmsCount = todaysSmsResults.length - safeSmsCount;

  return (
    <div className="apple-page">
      {renderJudgePopupModal()}
      {renderAppleTopNav()}

      <main className={`apple-main ${mobileFrameMode ? 'apple-main-mobile' : ''}`}>
        {/* 1. Apple Store Split Hero Section */}
        <header className="apple-hero-header">
          <div className="apple-hero-title-wrap">
            <h1 className="apple-hero-title">
              BharatVoice.{' '}
              <span className="apple-hero-muted">
                The simplest way to use your smartphone with your voice.
              </span>
            </h1>
          </div>

          <div className="apple-hero-aside">
            <div className="apple-specialist-card">
              <div className="apple-specialist-avatar">🎙</div>
              <div>
                <div className="apple-specialist-heading">Speak in your own language.</div>
                <button
                  type="button"
                  className="apple-specialist-link"
                  onClick={() => speak(strings.welcomeSpeech)}
                >
                  Hear welcome in {strings.label} ↗
                </button>
              </div>
            </div>

            <div className="apple-specialist-card">
              <div className="apple-specialist-avatar">⚖️</div>
              <div>
                <div className="apple-specialist-heading">Evaluating for the hackathon?</div>
                <button
                  type="button"
                  className="apple-specialist-link"
                  onClick={() => openJudgePopup('OVERVIEW')}
                >
                  Real Android Device vs Web Note ↗
                </button>
              </div>
            </div>
          </div>
        </header>

        {/* 2. Apple Store Category Icon Dock (Mac / iPhone / iPad style) */}
        <section className="apple-category-strip" aria-label="Quick Prototype Actions">
          <button type="button" className="apple-category-tile" onClick={handleMicPress}>
            <div className="apple-cat-icon icon-blue">🎙</div>
            <span className="apple-cat-label">Speak Now</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => processCommand('WhatsApp kholo aur Ramesh ko message bhejo.')}
          >
            <div className="apple-cat-icon icon-green">💬</div>
            <span className="apple-cat-label">WhatsApp</span>
          </button>

          <button type="button" className="apple-category-tile" onClick={triggerScamSms}>
            <div className="apple-cat-icon icon-red">🚨</div>
            <span className="apple-cat-label">Scam SMS</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => startCallScenario(true)}
          >
            <div className="apple-cat-icon icon-dark">📞</div>
            <span className="apple-cat-label">Fake Call</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => startCallScenario(false)}
          >
            <div className="apple-cat-icon icon-green">🏥</div>
            <span className="apple-cat-label">Safe Call</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => triggerNoiseRecovery()}
          >
            <div className="apple-cat-icon icon-orange">🔊</div>
            <span className="apple-cat-label">Noise Test</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => {
              speakTodaysSmsSummary();
              smsSectionRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }}
          >
            <div className="apple-cat-icon icon-blue">📩</div>
            <span className="apple-cat-label">Today’s SMS</span>
          </button>

          <button
            type="button"
            className="apple-category-tile"
            onClick={() => openJudgePopup('OVERVIEW')}
          >
            <div className="apple-cat-icon icon-indigo">⚖️</div>
            <span className="apple-cat-label">For Judges</span>
          </button>
        </section>

        {/* 3. Apple Section Heading: The latest. Take a look at what's active. */}
        <div className="apple-section-head">
          <h2 className="apple-section-title">
            Live Assistant.{' '}
            <span className="apple-hero-muted">
              Every response is spoken out loud with step-by-step confirmation.
            </span>
          </h2>
        </div>

        {/* 4. Apple Bento Showcase Grid */}
        <div className="apple-bento-grid">
          {/* Left Column: Live Voice Assistant Card + Active Workflow / Scam Shield */}
          <div className="apple-column-stack">
            {/* Dark Pro Card: Live Voice Assistant */}
            <section className="apple-bento-card apple-card-dark" aria-live="polite">
              <div className="apple-card-top">
                <span className="apple-eyebrow eyebrow-orange">
                  BHARATVOICE AI • {state.type.replace('_', ' ')}
                </span>
                <button
                  type="button"
                  className="apple-mini-pill"
                  onClick={() => speak(latestResponse)}
                >
                  🔊 Hear Out Loud
                </button>
              </div>

              <h3 className="apple-bento-title">{strings.welcomeHeading}</h3>

              {liveTranscript && (
                <p className="apple-transcript-tag">You said: “{liveTranscript}”</p>
              )}

              <div className="apple-quote-panel dark-quote-panel">
                <p className="apple-quote-text">“{latestResponse}”</p>
              </div>

              <div className="apple-chip-group">
                {['WhatsApp kholo', 'Message bhejo', 'Bank message check karo', 'Madad chahiye'].map(
                  (chip) => (
                    <button
                      key={chip}
                      type="button"
                      className="apple-dark-chip"
                      onClick={() => processCommand(chip)}
                    >
                      {chip}
                    </button>
                  )
                )}
              </div>
            </section>

            {/* Active Scam Shield Detail Card (when an SMS is inspected) */}
            {scamAnalysis && (
              <section
                className={`apple-bento-card ${
                  scamAnalysis.isSafe ? 'apple-card-safe-border' : 'apple-card-danger-border'
                }`}
                role="alert"
              >
                <div className="apple-card-top">
                  <span
                    className={`apple-status-pill ${
                      scamAnalysis.isSafe ? 'pill-safe' : 'pill-unsafe'
                    }`}
                  >
                    {scamAnalysis.badgeText}
                  </span>
                  <button
                    type="button"
                    className="apple-close-btn"
                    onClick={() => setScamAnalysis(null)}
                    aria-label="Close Scam Shield"
                  >
                    ✕
                  </button>
                </div>

                <h3
                  className={`apple-bento-title ${
                    scamAnalysis.isSafe ? 'text-safe' : 'text-danger'
                  }`}
                >
                  {scamAnalysis.headline}
                </h3>

                <div className="apple-detail-tile">
                  <strong>
                    SMS from {scamAnalysis.sms.sender} • {scamAnalysis.sms.receivedTime}
                  </strong>
                  <p>“{scamAnalysis.sms.body}”</p>
                </div>

                <div className="apple-detail-tile">
                  <strong>🔊 Spoken Verdict & Safety Indicators:</strong>
                  <p>“{latestResponse}”</p>
                  {scamAnalysis.indicators.map((ind, i) => (
                    <p key={ind.title}>
                      • <strong>{i + 1}. {ind.title}:</strong> {ind.explanation}
                    </p>
                  ))}
                </div>

                <button
                  type="button"
                  className={`apple-btn ${
                    scamAnalysis.isSafe ? 'apple-btn-safe' : 'apple-btn-danger-large'
                  }`}
                  onClick={() => speak(latestResponse)}
                >
                  🔊 Speak Verdict Out Loud (Aawaz Sunein)
                </button>
              </section>
            )}

            {/* WhatsApp & Real Contacts Card */}
            <section className="apple-bento-card">
              <div className="apple-card-top">
                <span className="apple-eyebrow eyebrow-blue">
                  WHATSAPP & REAL CONTACTS
                </span>
                <button
                  type="button"
                  className="apple-specialist-link"
                  onClick={() => openJudgePopup('WHATSAPP')}
                >
                  ⚖️ Judge Note ↗
                </button>
              </div>

              {state.type === 'CLARIFY_CONTACT' ? (
                <div className="apple-action-stack">
                  <h3 className="apple-bento-title">{state.prompt}</h3>

                  <button
                    type="button"
                    className="apple-btn apple-btn-secondary"
                    onClick={() => setShowAddContactForm((v) => !v)}
                  >
                    ➕ Enter Real Contact Name & Mobile Number
                  </button>

                  {showAddContactForm && (
                    <div className="apple-detail-tile apple-action-stack">
                      <input
                        type="text"
                        className="apple-input"
                        placeholder="Contact Name (e.g. Suresh Ji)"
                        value={newContactName}
                        onChange={(e) => setNewContactName(e.target.value)}
                      />
                      <input
                        type="text"
                        className="apple-input"
                        placeholder="Mobile Number (e.g. +91 9876543210)"
                        value={newContactPhone}
                        onChange={(e) => setNewContactPhone(e.target.value)}
                      />
                      <button
                        type="button"
                        className="apple-btn apple-btn-primary"
                        onClick={handleAddRealContact}
                      >
                        Use This Real Contact
                      </button>
                    </div>
                  )}

                  <div className="apple-action-stack">
                    {state.candidates.map((c, idx) => (
                      <button
                        key={c.id}
                        type="button"
                        className="apple-contact-row"
                        onClick={() => selectContact(c)}
                      >
                        <span className="apple-contact-avatar">{c.initials}</span>
                        <span className="apple-contact-info">
                          <strong>
                            {idx + 1}. {c.name}{' '}
                            {c.isRealDeviceContact && (
                              <span className="apple-status-pill pill-safe">REAL</span>
                            )}
                          </strong>
                          <span>
                            {c.relation} • {c.phoneMasked}
                          </span>
                        </span>
                      </button>
                    ))}
                  </div>

                  <button
                    type="button"
                    className="apple-btn apple-btn-secondary"
                    onClick={handleCancel}
                  >
                    Cancel / Radd Karein
                  </button>
                </div>
              ) : state.type === 'COMPOSE_MESSAGE' ? (
                <div className="apple-action-stack">
                  <h3 className="apple-bento-title">{state.contact.name}</h3>
                  <p className="apple-bento-sub">{state.prompt}</p>
                  <button
                    type="button"
                    className="apple-btn apple-btn-primary"
                    onClick={() => processCommand('Maine subah ki dawai le li hai.')}
                  >
                    🎙 Speak: “Maine subah ki dawai le li hai.”
                  </button>
                  <button
                    type="button"
                    className="apple-btn apple-btn-secondary"
                    onClick={handleCancel}
                  >
                    Cancel
                  </button>
                </div>
              ) : state.type === 'CONFIRMATION' ? (
                <div className="apple-action-stack">
                  <span className="apple-status-pill pill-warning">
                    CONFIRM BEFORE SENDING
                  </span>
                  <h3 className="apple-bento-title">Send to {state.recipient.name}?</h3>
                  <div className="apple-detail-tile">
                    <strong>Recipient ({state.recipient.phoneMasked})</strong>
                    <p>{state.recipient.name}</p>
                    <strong style={{ display: 'block', marginTop: 10 }}>Message</strong>
                    <p>“{state.message}”</p>
                  </div>
                  <button
                    type="button"
                    className="apple-btn apple-btn-safe"
                    onClick={confirmAndSend}
                  >
                    ✓ Haan, Bhejein
                  </button>
                  <button
                    type="button"
                    className="apple-btn apple-btn-primary"
                    onClick={() => openRealWhatsAppOrSms(state.recipient, state.message)}
                  >
                    📲 Open in Real WhatsApp App
                  </button>
                  <button
                    type="button"
                    className="apple-btn apple-btn-secondary"
                    onClick={handleCancel}
                  >
                    Nahi, Radd Karein
                  </button>
                </div>
              ) : state.type === 'COMPLETED' ? (
                <div className="apple-action-stack">
                  <span className="apple-status-pill pill-safe">SENT SAFELY</span>
                  <h3 className="apple-bento-title text-safe">✓ {state.headline}</h3>
                  <div className="apple-detail-tile">
                    <strong>To: {state.recipient.name}</strong>
                    <p>“{state.message}”</p>
                  </div>
                  <button
                    type="button"
                    className="apple-btn apple-btn-primary"
                    onClick={() => setState({ type: 'IDLE' })}
                  >
                    Done / Theek Hai
                  </button>
                </div>
              ) : (
                <div className="apple-action-stack">
                  <h3 className="apple-bento-title">Guided Voice Messaging.</h3>
                  <p className="apple-bento-sub">
                    Disambiguates duplicate contact names like Ramesh Sharma vs. Ramesh Kumar and
                    always asks for voice confirmation before sending.
                  </p>
                  <button
                    type="button"
                    className="apple-btn apple-btn-primary"
                    onClick={() => processCommand('WhatsApp kholo aur Ramesh ko message bhejo.')}
                  >
                    💬 “WhatsApp kholo aur Ramesh ko message bhejo.”
                  </button>
                </div>
              )}
            </section>
          </div>

          {/* Right Column: Today's SMS Inbox (Marked SAFE ✅ or UNSAFE 🚨) */}
          <section
            ref={smsSectionRef}
            className="apple-bento-card"
            aria-label="Today's SMS Safe vs Unsafe"
          >
            <div className="apple-card-top">
              <div>
                <span className="apple-eyebrow eyebrow-orange">SCAM SHIELD • TODAY’S INBOX</span>
                <h3 className="apple-bento-title" style={{ marginTop: 4 }}>
                  Today’s SMS.{' '}
                  <span className="apple-hero-muted">Marked Safe or Unsafe.</span>
                </h3>
              </div>
              <div className="apple-pill-switch">
                <button
                  type="button"
                  className="apple-mini-pill pill-light"
                  onClick={() => openJudgePopup('REAL_SMS')}
                >
                  📲 Sync Real SIM
                </button>
                <button
                  type="button"
                  className="apple-mini-pill pill-light"
                  onClick={speakTodaysSmsSummary}
                >
                  🔊 Speak All
                </button>
              </div>
            </div>

            <p className="apple-bento-sub">
              Tap any SMS below to hear BharatVoice AI announce whether it is safe or a scam out
              loud.
            </p>

            <div className="apple-sms-summary-bar">
              <div className="apple-summary-stat stat-unsafe">
                <span className="stat-num">{unsafeSmsCount}</span>
                <span className="stat-label">UNSAFE SCAM 🚨</span>
              </div>
              <div className="apple-summary-stat stat-safe">
                <span className="stat-num">{safeSmsCount}</span>
                <span className="stat-label">VERIFIED SAFE ✅</span>
              </div>
            </div>

            <div className="apple-sms-list">
              {todaysSmsResults.map((item) => (
                <button
                  key={item.sms.id}
                  type="button"
                  className={`apple-sms-card ${
                    item.isSafe ? 'apple-sms-safe' : 'apple-sms-unsafe'
                  }`}
                  onClick={() => analyzeCurrentSms(item.sms)}
                >
                  <div className="apple-card-top">
                    <div>
                      <strong className="apple-sms-sender">{item.sms.sender}</strong>
                      <span className="apple-sms-time">{item.sms.receivedTime}</span>
                    </div>
                    <span
                      className={`apple-status-pill ${
                        item.isSafe ? 'pill-safe' : 'pill-unsafe'
                      }`}
                    >
                      {item.badgeText}
                    </span>
                  </div>

                  <p className="apple-sms-body">{item.sms.body}</p>

                  <div
                    className={`apple-sms-foot ${
                      item.isSafe ? 'text-safe' : 'text-danger'
                    }`}
                  >
                    {item.isSafe
                      ? '✓ Verified sender • No phishing link • Tap to hear 🔊'
                      : `⚠ ${item.indicators.map((i) => i.title).join(' • ')} • Tap to hear 🔊`}
                  </div>
                </button>
              ))}
            </div>
          </section>
        </div>
      </main>

      {/* 5. Floating Frosted Glass Apple Voice Dock */}
      <footer className="apple-floating-dock">
        <div className="apple-dock-pill">
          {showKeyboard && (
            <form
              className="apple-keyboard-form"
              onSubmit={(e) => {
                e.preventDefault();
                processCommand(textInput);
                setTextInput('');
              }}
            >
              <input
                type="text"
                className="apple-input"
                value={textInput}
                onChange={(e) => setTextInput(e.target.value)}
                placeholder="Yahan bade aksharon mein likhein…"
                aria-label="Type a voice command"
              />
              <button type="submit" className="apple-btn apple-btn-primary apple-send-btn">
                Send
              </button>
            </form>
          )}

          <div className="apple-dock-row">
            <button
              type="button"
              className="apple-dock-btn"
              onClick={() => speak(latestResponse)}
            >
              🔊 Aawaz Sunein
            </button>

            <div className="apple-mic-center">
              <button
                type="button"
                className={`apple-mic-orb ${
                  state.type === 'LISTENING' ? 'apple-mic-listening' : ''
                }`}
                onClick={handleMicPress}
                aria-label={state.type === 'LISTENING' ? 'Stop listening' : strings.micLabel}
              >
                {state.type === 'LISTENING' ? '■' : '🎙'}
              </button>
              <span className="apple-mic-label">
                {state.type === 'LISTENING' ? strings.listeningLabel : strings.micLabel}
              </span>
            </div>

            <button
              type="button"
              className="apple-dock-btn"
              onClick={() => setShowKeyboard((v) => !v)}
            >
              ⌨️ Likhein
            </button>
          </div>
        </div>
      </footer>
    </div>
  );
}
