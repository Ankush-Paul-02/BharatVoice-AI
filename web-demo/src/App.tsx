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
  DEMO_SAFE_SMS,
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
  const [history, setHistory] = useState<ChatItem[]>([]);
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

  const recognitionRef = useRef<any>(null);
  const callTimerTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  const strings = LANGUAGES[language];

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
   * Two-Voice Call Dialogue in Browser:
   * 1) Fake Caller Voice from the other side speaks first (deep pitch 0.65)
   * 2) BharatVoice AI Assistant Voice speaks right after (clear pitch 1.1) announcing SAFE or UNSAFE!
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
    const initials = cleanName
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
      analyzeCurrentSms(DEMO_SCAM_SMS);
      return;
    }

    if (norm.includes('fake call') || norm.includes('digital arrest') || norm.includes('cbi')) {
      startCallScenario(true);
      return;
    }

    if (norm.includes('message') || norm.includes('bhejo') || norm.includes('whatsapp')) {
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

  const [mobileFrameMode, setMobileFrameMode] = useState(false);

  if (callScreenOpen && callAnalysis) {
    const mins = String(Math.floor(callSeconds / 60)).padStart(2, '0');
    const secs = String(callSeconds % 60).padStart(2, '0');
    return (
      <main className={`page-shell ${mobileFrameMode ? 'is-mobile-frame' : 'is-responsive'}`}>
        <div
          className={`app-container ${mobileFrameMode ? 'phone-frame' : 'responsive-frame'}`}
          role="region"
          aria-label="Simulated Call-Analysis Prototype"
        >
          <div className="scroll-content">
            <div className="prototype-badge">
              <div className="welcome-row" style={{ alignItems: 'center', flexWrap: 'wrap' }}>
                <div>
                  <strong>Simulated Call-Analysis Prototype</strong>
                  <div style={{ fontSize: 15, marginTop: 2 }}>
                    Voice 1: Other Side Caller → Voice 2: BharatVoice Safe/Unsafe Verdict
                  </div>
                </div>
                <button
                  type="button"
                  className="layout-toggle-btn"
                  onClick={() => setMobileFrameMode((v) => !v)}
                >
                  {mobileFrameMode ? '🖥 Full Responsive View' : '📱 Mobile Frame (390px)'}
                </button>
              </div>
              <div className="demo-grid two-col-grid" style={{ marginTop: 10 }}>
                <button className="demo-btn demo-danger" onClick={() => startCallScenario(true)}>
                  🚨 Fake CBI Call
                </button>
                <button className="demo-btn demo-blue" onClick={() => startCallScenario(false)}>
                  ✅ Safe Clinic Call
                </button>
              </div>
            </div>

            <div className="call-responsive-grid">
              {/* STEP 1: OTHER SIDE CALLER VOICE */}
              <section className={`card ${callPhase === 'CALLER_SPEAKING' ? 'warning-card' : ''}`}>
                <div className="welcome-row">
                  <div>
                    <div className="micro-label">
                      {callPhase === 'CALLER_SPEAKING'
                        ? '🎙 STEP 1 • CALLER SPEAKING NOW…'
                        : '📞 STEP 1 • OTHER SIDE CALLER VOICE'}
                    </div>
                    <h2 className="card-title">{callAnalysis.callerDisplay}</h2>
                  </div>
                  <span className="call-timer">
                    {mins}:{secs}
                  </span>
                </div>
                <div className="transcript-box">
                  <div className="micro-label">Other Side Caller Voice Says Out Loud:</div>
                  <p className="body-large">"{callAnalysis.transcript}"</p>
                </div>

                {callAnalysis.explanations.map((item, i) => (
                  <div key={item.title} className="indicator-box" style={{ marginTop: 10 }}>
                    <strong>
                      {i + 1}. {item.title}
                    </strong>
                    <p>{item.explanation}</p>
                  </div>
                ))}
              </section>

              {/* STEP 2: BHARATVOICE AI SAFE / UNSAFE VERDICT */}
              <section
                className={`card ${callAnalysis.isSafe ? 'green-success-card' : 'danger-card'}`}
                role="alert"
                aria-live="assertive"
              >
                <div className="welcome-row">
                  <span className={`status-badge ${callAnalysis.isSafe ? 'badge-safe' : 'badge-unsafe'}`}>
                    {callAnalysis.badgeText}
                  </span>
                  {callPhase === 'APP_VERDICT_SPEAKING' && (
                    <strong style={{ color: callAnalysis.isSafe ? '#146c3b' : '#b91c1c' }}>
                      🔊 App Speaking…
                    </strong>
                  )}
                </div>

                <h1 className={callAnalysis.isSafe ? 'success-title' : 'danger-title'}>
                  {callAnalysis.headline}
                </h1>

                <div className="indicator-box">
                  <strong>🔊 STEP 2 • BharatVoice AI Speaks Out Loud:</strong>
                  <p>"{callSpokenVerdict}"</p>
                </div>

                <button className="btn-danger-large" onClick={endDemoCall}>
                  END DEMO CALL (Call Kaatein)
                </button>

                <button
                  className="btn-outline"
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
              </section>
            </div>
          </div>

          <div className="bottom-dock">
            <div className="bottom-dock-inner">
              <button className="btn-danger-large" onClick={endDemoCall}>
                End Demo Call • Call Kaatein
              </button>
            </div>
          </div>
        </div>
      </main>
    );
  }

  const safeSmsCount = todaysSmsResults.filter((r) => r.isSafe).length;
  const unsafeSmsCount = todaysSmsResults.length - safeSmsCount;

  return (
    <main className={`page-shell ${mobileFrameMode ? 'is-mobile-frame' : 'is-responsive'}`}>
      <div className={`app-container ${mobileFrameMode ? 'phone-frame' : 'responsive-frame'}`}>
        <div className="scroll-content">
          {/* Header */}
          <header className="app-header">
            <div className="brand-group">
              <div className="brand-logo" aria-hidden="true">
                🎙
              </div>
              <div>
                <h1 className="brand-title">BharatVoice AI</h1>
                <p className="brand-subtitle">Your Voice, Your Access.</p>
              </div>
            </div>
            <div className="header-controls">
              <button
                type="button"
                className="layout-toggle-btn"
                onClick={() => setMobileFrameMode((v) => !v)}
                title="Switch between full responsive layout and 390px mobile frame"
              >
                {mobileFrameMode ? '🖥 Responsive' : '📱 Mobile Frame'}
              </button>
              <label className="lang-select-wrap">
                <span className="sr-only">Language</span>
                <select
                  aria-label="Select language"
                  className="lang-select"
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
          </header>

          {/* 3 Demo Controls */}
          <section aria-label="Demo controls">
            <div className="section-eyebrow">1-Tap Prototype Demos (Speaks Out Loud 🔊)</div>
            <div className="demo-grid">
              <button className="demo-btn demo-danger" onClick={triggerScamSms}>
                Simulate Scam SMS
              </button>
              <button className="demo-btn demo-blue" onClick={() => startCallScenario(true)}>
                Simulate Fake Call
              </button>
              <button className="demo-btn demo-orange" onClick={() => triggerNoiseRecovery()}>
                Simulate Noise
              </button>
            </div>
          </section>

          {/* Responsive Main Content Grid (1 col on mobile/frame, 2 cols on tablet/desktop) */}
          <div className="main-responsive-grid">
            {/* Left Column: Live Assistant, Active Workflows & Quick Voice Commands */}
            <div className="column-stack">
              {/* Selected Scam Shield Detail Card */}
              {scamAnalysis && (
                <section
                  className={`card ${scamAnalysis.isSafe ? 'green-success-card' : 'danger-card'}`}
                  role="alert"
                >
                  <div className="welcome-row">
                    <div>
                      <span className={`status-badge ${scamAnalysis.isSafe ? 'badge-safe' : 'badge-unsafe'}`}>
                        {scamAnalysis.badgeText}
                      </span>
                      <h3 className={scamAnalysis.isSafe ? 'success-title' : 'danger-title'}>
                        {scamAnalysis.headline}
                      </h3>
                    </div>
                    <button
                      className="close-btn"
                      onClick={() => setScamAnalysis(null)}
                      aria-label="Close Scam Shield"
                    >
                      ✕
                    </button>
                  </div>

                  <div className="indicator-box">
                    <strong>
                      SMS from {scamAnalysis.sms.sender} • {scamAnalysis.sms.receivedTime}
                    </strong>
                    <p>"{scamAnalysis.sms.body}"</p>
                  </div>

                  <div className="indicator-box">
                    <strong>🔊 What BharatVoice Speaks Out Loud:</strong>
                    <p>"{latestResponse}"</p>
                    {scamAnalysis.indicators.map((ind, i) => (
                      <p key={ind.title}>
                        • <strong>{i + 1}. {ind.title}:</strong> {ind.explanation}
                      </p>
                    ))}
                  </div>

                  <button
                    className={scamAnalysis.isSafe ? 'btn-success-large' : 'btn-danger-large'}
                    onClick={() => speak(latestResponse)}
                  >
                    🔊 Speak Result Out Loud (Aawaz Sunein)
                  </button>
                </section>
              )}

              {/* Contact Selection Workflow (with Real Contact Addition) */}
              {state.type === 'CLARIFY_CONTACT' && (
                <section className="card accent-card">
                  <div className="micro-label">WhatsApp & SMS • Choose Real or Saved Contact</div>
                  <h3 className="card-title">{state.prompt}</h3>

                  <button
                    className="btn-soft-blue"
                    onClick={() => setShowAddContactForm((v) => !v)}
                  >
                    ➕ Enter Real Contact Name & Mobile Number
                  </button>

                  {showAddContactForm && (
                    <div className="indicator-box stack-gap">
                      <input
                        type="text"
                        className="text-fallback-input"
                        placeholder="Contact Name (e.g. Suresh Ji)"
                        value={newContactName}
                        onChange={(e) => setNewContactName(e.target.value)}
                      />
                      <input
                        type="text"
                        className="text-fallback-input"
                        placeholder="Mobile Number (e.g. +91 9876543210)"
                        value={newContactPhone}
                        onChange={(e) => setNewContactPhone(e.target.value)}
                      />
                      <button className="btn-success-large" onClick={handleAddRealContact}>
                        Use This Real Contact
                      </button>
                    </div>
                  )}

                  <div className="stack-gap">
                    {state.candidates.map((c, idx) => (
                      <button key={c.id} className="contact-card-btn" onClick={() => selectContact(c)}>
                        <span className="avatar-circle">{c.initials}</span>
                        <span className="contact-meta">
                          <strong>
                            {idx + 1}. {c.name}{' '}
                            {c.isRealDeviceContact && (
                              <span className="status-badge badge-safe">REAL</span>
                            )}
                          </strong>
                          <span>
                            {c.relation} • {c.phoneMasked}
                          </span>
                        </span>
                      </button>
                    ))}
                  </div>
                  <button className="btn-outline" onClick={handleCancel}>
                    Cancel / Radd Karein
                  </button>
                </section>
              )}

              {/* Message Composition Workflow */}
              {state.type === 'COMPOSE_MESSAGE' && (
                <section className="card accent-card">
                  <div className="micro-label">
                    Selected Contact • {state.contact.phoneMasked}
                  </div>
                  <h3 className="card-title">{state.contact.name}</h3>
                  <p className="body-large">{state.prompt}</p>
                  <button
                    className="btn-soft-blue"
                    onClick={() => processCommand('Maine subah ki dawai le li hai.')}
                  >
                    Tap / Speak: "Maine subah ki dawai le li hai."
                  </button>
                  <button className="btn-outline" onClick={handleCancel}>
                    Cancel
                  </button>
                </section>
              )}

              {/* Yellow Confirmation Card */}
              {state.type === 'CONFIRMATION' && (
                <section className="card yellow-confirm-card">
                  <h3 className="confirm-title">⚠ Confirm Before Sending</h3>
                  <div className="confirm-detail">
                    <div>
                      <span className="micro-label">
                        Recipient ({state.recipient.phoneMasked})
                      </span>
                      <div className="confirm-value">{state.recipient.name}</div>
                    </div>
                    <div>
                      <span className="micro-label">Message</span>
                      <div className="confirm-value">{state.message}</div>
                    </div>
                  </div>
                  <div className="stack-gap">
                    <button className="btn-success-large" onClick={confirmAndSend}>
                      Haan, Bhejein
                    </button>
                    <button
                      className="btn-soft-blue"
                      onClick={() => openRealWhatsAppOrSms(state.recipient, state.message)}
                    >
                      📲 Open in Real WhatsApp App
                    </button>
                    <button className="btn-danger-outline" onClick={handleCancel}>
                      Nahi, Radd Karein
                    </button>
                  </div>
                </section>
              )}

              {/* Green Success Card */}
              {state.type === 'COMPLETED' && (
                <section className="card green-success-card">
                  <h3 className="success-title">✓ {state.headline}</h3>
                  <p className="body-large">
                    <strong>To:</strong> {state.recipient.name} ({state.recipient.phoneMasked})
                    <br />"{state.message}"
                  </p>
                  <button className="btn-success-large" onClick={() => setState({ type: 'IDLE' })}>
                    Done / Theek Hai
                  </button>
                </section>
              )}

              {/* State & Live Spoken Output Banner */}
              <section
                className={`card state-card ${
                  state.type === 'LOW_CONFIDENCE'
                    ? 'warning-card'
                    : state.type === 'LISTENING'
                    ? 'listening-card'
                    : ''
                }`}
                aria-live="polite"
              >
                <div className="welcome-row">
                  <div className="state-pill">
                    🔊 Assistant ({state.type.replace('_', ' ')})
                  </div>
                  <button className="preset-chip" onClick={() => speak(latestResponse)}>
                    🔊 Sunein
                  </button>
                </div>
                {liveTranscript && <p className="transcript-line">You said: "{liveTranscript}"</p>}
                <p className="assistant-line">{latestResponse}</p>
              </section>

              {/* Quick Voice Commands Card */}
              <section className="card stack-gap">
                <div className="section-eyebrow">WhatsApp & Real Contacts Voice Commands</div>
                <button
                  className="btn-soft-blue"
                  onClick={() => processCommand('WhatsApp kholo aur Ramesh ko message bhejo.')}
                >
                  💬 "WhatsApp kholo aur Ramesh ko message bhejo."
                </button>
                <div className="chip-row">
                  {['WhatsApp kholo', 'Message bhejo', 'Bank message check karo', 'Madad chahiye'].map(
                    (chip) => (
                      <button key={chip} className="preset-chip" onClick={() => processCommand(chip)}>
                        {chip}
                      </button>
                    )
                  )}
                </div>
              </section>
            </div>

            {/* Right Column: TODAY'S SMS INBOX (MARKED SAFE ✅ OR UNSAFE 🚨) */}
            <div className="column-stack">
              <section className="card stack-gap" aria-label="Today's SMS Safe vs Unsafe">
                <div className="welcome-row">
                  <div>
                    <h2 className="card-title">Today's SMS (Safe vs Unsafe)</h2>
                    <p className="hint-text">Tap any SMS to hear if it is SAFE or UNSAFE out loud</p>
                  </div>
                  <button className="preset-chip" onClick={speakTodaysSmsSummary}>
                    🔊 Speak All
                  </button>
                </div>

                <div className="demo-grid two-col-grid">
                  <div
                    className="demo-btn demo-danger"
                    style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}
                  >
                    {unsafeSmsCount} UNSAFE 🚨
                  </div>
                  <div
                    className="demo-btn"
                    style={{
                      background: '#ecfdf3',
                      color: '#146c3b',
                      borderColor: '#a7f3d0',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    {safeSmsCount} SAFE ✅
                  </div>
                </div>

                {todaysSmsResults.map((item) => (
                  <button
                    key={item.sms.id}
                    className={`sms-list-row ${item.isSafe ? 'sms-row-safe' : 'sms-row-unsafe'}`}
                    onClick={() => analyzeCurrentSms(item.sms)}
                  >
                    <div className="welcome-row" style={{ width: '100%' }}>
                      <div>
                        <strong>{item.sms.sender}</strong>
                        <div className="hint-text">{item.sms.receivedTime}</div>
                      </div>
                      <span className={`status-badge ${item.isSafe ? 'badge-safe' : 'badge-unsafe'}`}>
                        {item.badgeText}
                      </span>
                    </div>
                    <p style={{ margin: '8px 0 4px', fontSize: 16 }}>{item.sms.body}</p>
                    <div className="micro-label" style={{ color: item.isSafe ? '#146c3b' : '#b91c1c' }}>
                      {item.isSafe
                        ? '✓ No phishing link or OTP request • Tap to hear 🔊'
                        : `⚠ ${item.indicators.map((i) => i.title).join(' • ')} • Tap to hear 🔊`}
                    </div>
                  </button>
                ))}
              </section>
            </div>
          </div>
        </div>

        {/* Clean Sleek Bottom Voice Bar */}
        <footer className="bottom-dock">
          <div className="bottom-dock-inner">
            {showKeyboard && (
              <form
                className="text-fallback-form"
                onSubmit={(e) => {
                  e.preventDefault();
                  processCommand(textInput);
                  setTextInput('');
                }}
              >
                <input
                  type="text"
                  className="text-fallback-input"
                  value={textInput}
                  onChange={(e) => setTextInput(e.target.value)}
                  placeholder="Yahan bade aksharon mein likhein…"
                  aria-label="Type a voice command"
                />
                <button type="submit" className="text-fallback-submit">
                  Send
                </button>
              </form>
            )}

            <div className="bottom-bar-row">
              <button className="dock-side-btn" onClick={() => speak(latestResponse)}>
                🔊 Aawaz
              </button>

              <button
                className={`mic-button ${state.type === 'LISTENING' ? 'mic-listening' : ''}`}
                onClick={handleMicPress}
                aria-label={state.type === 'LISTENING' ? 'Stop listening' : strings.micLabel}
              >
                {state.type === 'LISTENING' ? '■' : '🎙'}
              </button>

              <button className="dock-side-btn" onClick={() => setShowKeyboard((v) => !v)}>
                ⌨️ Likhein
              </button>
            </div>
            <div className="mic-caption">
              {state.type === 'LISTENING' ? strings.listeningLabel : strings.micLabel}
            </div>
          </div>
        </footer>
      </div>
    </main>
  );
}
