import React, { useEffect, useRef, useState } from 'react';
import {
  analyzeCallTranscript,
  analyzeSms,
  CallAnalysis,
  Contact,
  DEMO_FRAUD_CALL_TRANSCRIPT,
  DEMO_SAFE_SMS,
  DEMO_SCAM_SMS,
  LANGUAGES,
  MOCK_CONTACTS,
  normalizeTranscript,
  ScamAnalysis,
  SupportedLanguage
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

interface ChatItem {
  id: string;
  role: 'user' | 'assistant' | 'system';
  text: string;
}

export default function App() {
  const [language, setLanguage] = useState<SupportedLanguage>('hi');
  const [state, setState] = useState<InteractionState>({ type: 'IDLE' });
  const [liveTranscript, setLiveTranscript] = useState('');
  const [latestResponse, setLatestResponse] = useState(LANGUAGES.hi.welcomeSpeech);
  const [history, setHistory] = useState<ChatItem[]>([]);
  const [showKeyboard, setShowKeyboard] = useState(false);
  const [textInput, setTextInput] = useState('');
  const [smsPreview, setSmsPreview] = useState<typeof DEMO_SCAM_SMS | null>(null);
  const [scamAnalysis, setScamAnalysis] = useState<ScamAnalysis | null>(null);
  const [callAnalysis, setCallAnalysis] = useState<CallAnalysis | null>(null);
  const [callScreenOpen, setCallScreenOpen] = useState(false);
  const [callSeconds, setCallSeconds] = useState(12);
  const recognitionRef = useRef<any>(null);

  const strings = LANGUAGES[language];

  const speak = (text: string, langCode: SupportedLanguage = language) => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    try {
      window.speechSynthesis.cancel();
      const utter = new SpeechSynthesisUtterance(text);
      utter.lang = LANGUAGES[langCode].bcp47;
      utter.rate = 0.92;
      window.speechSynthesis.speak(utter);
    } catch {
      // Graceful silent fallback when browser TTS is unavailable
    }
  };

  const stopSpeechAndVibration = () => {
    try {
      window.speechSynthesis?.cancel();
      navigator.vibrate?.(0);
    } catch {
      // Ignore unsupported browser APIs
    }
  };

  const appendHistory = (role: ChatItem['role'], text: string) => {
    setHistory((prev) => [...prev.slice(-14), { id: `${Date.now()}_${Math.random()}`, role, text }]);
  };

  useEffect(() => {
    if (!callScreenOpen) return;
    setCallSeconds(12);
    const id = window.setInterval(() => setCallSeconds((s) => s + 1), 1000);
    return () => window.clearInterval(id);
  }, [callScreenOpen]);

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

  const analyzeCurrentSms = (overrideSms?: typeof DEMO_SCAM_SMS) => {
    const target = overrideSms || smsPreview || DEMO_SCAM_SMS;
    setSmsPreview(target);
    const result = analyzeSms(target.body);
    setScamAnalysis(result);
    const spoken = result.riskLevel === 'HIGH_RISK' ? strings.scamWarning : strings.safeSms;
    setLatestResponse(spoken);
    appendHistory('system', `Demo SMS from ${target.sender}: ${target.body}`);
    appendHistory('assistant', spoken);
    if (result.riskLevel === 'HIGH_RISK') {
      navigator.vibrate?.([220, 120, 220]);
    }
    speak(spoken);
  };

  const triggerFakeCall = () => {
    const analysis = analyzeCallTranscript(DEMO_FRAUD_CALL_TRANSCRIPT);
    setCallAnalysis(analysis);
    setCallScreenOpen(true);
    setLatestResponse(strings.callFraudWarning);
    appendHistory('system', `Simulated Call-Analysis started: ${DEMO_FRAUD_CALL_TRANSCRIPT}`);
    appendHistory('assistant', strings.callFraudWarning);
    navigator.vibrate?.([260, 140, 260, 140, 360]);
    speak(strings.callFraudWarning);
  };

  const endDemoCall = () => {
    stopSpeechAndVibration();
    setCallScreenOpen(false);
    setCallAnalysis(null);
    setState({ type: 'IDLE' });
    const safeMsg = 'Nakli call band kar di gayi hai. Aap surakshit hain.';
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
      analyzeCurrentSms();
      return;
    }

    if (norm.includes('fake call') || norm.includes('digital arrest') || norm.includes('cbi')) {
      triggerFakeCall();
      return;
    }

    if (norm.includes('message') || norm.includes('bhejo') || norm.includes('whatsapp')) {
      const rameshMatches = MOCK_CONTACTS.filter((c) => c.name.toLowerCase().includes('ramesh'));
      const prompt = strings.duplicateRamesh;
      setState({ type: 'CLARIFY_CONTACT', prompt, candidates: rameshMatches });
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

  if (callScreenOpen && callAnalysis) {
    const mins = String(Math.floor(callSeconds / 60)).padStart(2, '0');
    const secs = String(callSeconds % 60).padStart(2, '0');
    return (
      <main className="page-shell">
        <div className="phone-frame" role="region" aria-label="Simulated Call-Analysis Prototype">
          <div className="scroll-content">
            <div className="prototype-badge">
              <strong>Simulated Call-Analysis Prototype</strong>
              <span>Local demo transcript only — does not access real cellular call audio.</span>
            </div>

            <section className="card danger-card" role="alert" aria-live="assertive">
              <h1 className="danger-title">🚨 {callAnalysis.headline}</h1>
              <button className="btn-danger-large" onClick={endDemoCall}>
                END DEMO CALL (Call Kaatein)
              </button>
              <button className="btn-danger-outline" onClick={() => speak(strings.callFraudWarning)}>
                🔊 Speak Warning Out Loud (Aawaz Sunein)
              </button>
              {callAnalysis.explanations.map((item, i) => (
                <div key={item.title} className="indicator-box">
                  <strong>
                    {i + 1}. {item.title}
                  </strong>
                  <p>{item.explanation}</p>
                </div>
              ))}
            </section>

            <section className="card center-card">
              <div className="call-pulse-avatar" aria-hidden="true">📞</div>
              <h2 className="card-title">+91 140-882-0911 (Simulated Caller)</h2>
              <p className="call-timer">
                Simulated Call • {mins}:{secs}
              </p>
              <div className="transcript-box">
                <div className="micro-label">What the Fake Caller Says (Demo Transcript)</div>
                <p className="body-large">"{DEMO_FRAUD_CALL_TRANSCRIPT}"</p>
              </div>
            </section>
          </div>

          <div className="bottom-dock">
            <button className="btn-danger-large" onClick={endDemoCall}>
              End Demo Call • Call Kaatein
            </button>
          </div>
        </div>
      </main>
    );
  }

  return (
    <main className="page-shell">
      <div className="phone-frame">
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
          </header>

          {/* 3 Demo Controls */}
          <section aria-label="Demo controls">
            <div className="section-eyebrow">1-Tap Prototype Demos (Speaks Out Loud 🔊)</div>
            <div className="demo-grid">
              <button className="demo-btn demo-danger" onClick={triggerScamSms}>
                Simulate Scam SMS
              </button>
              <button className="demo-btn demo-blue" onClick={triggerFakeCall}>
                Simulate Fake Call
              </button>
              <button className="demo-btn demo-orange" onClick={() => triggerNoiseRecovery()}>
                Simulate Noise
              </button>
            </div>
          </section>

          {/* Top-Positioned Scam Shield Card (Instant & Crystal Clear) */}
          {smsPreview && scamAnalysis && (
            <section
              className={`card ${
                scamAnalysis.riskLevel === 'HIGH_RISK' ? 'danger-card' : 'green-success-card'
              }`}
              role="alert"
            >
              <div className="welcome-row">
                <div>
                  <div className="micro-label">SCAM SHIELD • SMS DEMO</div>
                  <h3
                    className={
                      scamAnalysis.riskLevel === 'HIGH_RISK' ? 'danger-title' : 'success-title'
                    }
                  >
                    {scamAnalysis.headline}
                  </h3>
                </div>
                <button
                  className="close-btn"
                  onClick={() => {
                    setSmsPreview(null);
                    setScamAnalysis(null);
                  }}
                  aria-label="Close Scam Shield"
                >
                  ✕
                </button>
              </div>

              <div className="indicator-box">
                <strong>Step 1 • SMS Received from {smsPreview.sender}</strong>
                <p>"{smsPreview.body}"</p>
              </div>

              <div className="indicator-box">
                <strong>Step 2 • What BharatVoice Speaks Out Loud:</strong>
                <p>"{latestResponse}"</p>
                {scamAnalysis.indicators.map((ind, i) => (
                  <p key={ind.title}>
                    • <strong>{i + 1}. {ind.title}:</strong> {ind.explanation}
                  </p>
                ))}
              </div>

              <button className="btn-danger-large" onClick={() => speak(latestResponse)}>
                🔊 Speak Result Out Loud (Aawaz Mein Sunein)
              </button>

              {scamAnalysis.riskLevel === 'HIGH_RISK' ? (
                <button
                  className="btn-outline"
                  onClick={() => analyzeCurrentSms(DEMO_SAFE_SMS)}
                >
                  ✅ Test Safe Bank SMS (Compare)
                </button>
              ) : (
                <button
                  className="btn-outline"
                  onClick={() => analyzeCurrentSms(DEMO_SCAM_SMS)}
                >
                  🚨 Test Fake KYC Scam SMS
                </button>
              )}
            </section>
          )}

          {/* Contact Selection Workflow */}
          {state.type === 'CLARIFY_CONTACT' && (
            <section className="card accent-card">
              <div className="micro-label">Simulated WhatsApp • Choose Contact</div>
              <h3 className="card-title">{state.prompt}</h3>
              <div className="stack-gap">
                {state.candidates.map((c, idx) => (
                  <button key={c.id} className="contact-card-btn" onClick={() => selectContact(c)}>
                    <span className="avatar-circle">{c.initials}</span>
                    <span className="contact-meta">
                      <strong>
                        {idx + 1}. {c.name}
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
              <div className="micro-label">Selected Contact</div>
              <h3 className="card-title">{state.contact.name}</h3>
              <p className="body-large">{state.prompt}</p>
              <button
                className="btn-soft-blue"
                onClick={() => processCommand('Maine subah ki dawai le li hai.')}
              >
                Tap / Say: "Maine subah ki dawai le li hai."
              </button>
              <button className="btn-outline" onClick={handleCancel}>
                Cancel
              </button>
            </section>
          )}

          {/* Yellow Confirmation Card */}
          {state.type === 'CONFIRMATION' && (
            <section className="card yellow-confirm-card">
              <h3 className="confirm-title">⚠ Confirm Before Sending (Demo)</h3>
              <div className="confirm-detail">
                <div>
                  <span className="micro-label">Recipient</span>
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
                <strong>To:</strong> {state.recipient.name}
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

          {/* Welcome Card */}
          <section className="card welcome-card">
            <div className="welcome-row">
              <h2 className="welcome-heading">{strings.welcomeHeading}</h2>
              <button
                className="audio-replay-btn"
                onClick={() => speak(strings.welcomeSpeech)}
                aria-label="Speak welcome message"
              >
                🔊
              </button>
            </div>
            <p className="welcome-sub">{strings.welcomeSupporting}</p>
          </section>

          {/* Quick Voice Commands Card */}
          <section className="card stack-gap">
            <div className="section-eyebrow">Tap a Voice Command (Speaks Out Loud 🔊)</div>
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

        {/* Clean Sleek Bottom Voice Bar */}
        <footer className="bottom-dock">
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
        </footer>
      </div>
    </main>
  );
}
