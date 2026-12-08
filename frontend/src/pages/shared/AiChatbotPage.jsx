import React, { useEffect, useState } from 'react';
import { Bot, RotateCcw, Send } from 'lucide-react';
import { aiAnalyticsApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import { SafetyDisclaimerBanner } from '../../components/common/UiComponents';
import { extractApiError } from '../../utils/formatters';

const INITIAL_BOT_MSG = {
  sender: 'BOT',
  text: 'Hello! Ask me about blood donation eligibility, the 90-day prototype gap, PRBC vs Plasma vs Platelets compatibility, pre/post-donation care, or QR certificates.',
  sourceMode: 'VERIFIED_KB',
};

export default function AiChatbotPage() {
  const { user } = useAuth();
  const { lang } = useLanguage();
  const storageKey = `hc_chat_uuid_${user?.userId || 'anon'}`;
  const [conversationUuid, setConversationUuid] = useState(() => sessionStorage.getItem(storageKey));
  const [messages, setMessages] = useState([INITIAL_BOT_MSG]);
  const [input, setInput] = useState('');
  const [inputError, setInputError] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    const savedUuid = sessionStorage.getItem(storageKey);
    if (!savedUuid) return;
    aiAnalyticsApi
      .getMessages(savedUuid)
      .then((res) => {
        if (Array.isArray(res.data) && res.data.length > 0) {
          setConversationUuid(savedUuid);
          setMessages(
            res.data.map((m) => ({
              sender: m.senderType,
              text: m.messageText,
              sourceMode: m.sourceMode,
              kbArticleCode: m.kbArticleCode,
              confidenceScore: m.confidenceScore,
            }))
          );
        }
      })
      .catch(() => {
        sessionStorage.removeItem(storageKey);
        setConversationUuid(null);
      });
  }, [storageKey]);

  const quickQuestions = [
    'Who can generally donate blood?',
    'How many days should I wait between donations?',
    'Why are red cells, plasma, and platelets matched differently?',
    'What should I do before and after donating blood?',
  ];

  const resetConversation = () => {
    sessionStorage.removeItem(storageKey);
    setConversationUuid(null);
    setMessages([INITIAL_BOT_MSG]);
    setInputError('');
  };

  const send = async (textToSend) => {
    const msg = (textToSend ?? input).trim();
    if (!msg) {
      setInputError('Please enter a question before sending.');
      return;
    }
    if (sending) return;
    setInputError('');
    setMessages((prev) => [...prev, { sender: 'USER', text: msg }]);
    setInput('');
    setSending(true);
    try {
      const res = await aiAnalyticsApi.sendChat({
        conversationUuid,
        message: msg,
        language: lang,
      });
      setConversationUuid(res.data.conversationUuid);
      sessionStorage.setItem(storageKey, res.data.conversationUuid);
      setMessages((prev) => [
        ...prev,
        {
          sender: 'BOT',
          text: res.data.reply,
          sourceMode: res.data.sourceMode,
          kbArticleCode: res.data.kbArticleCode,
          confidenceScore: res.data.confidenceScore,
          disclaimer: res.data.medicalDisclaimer,
        },
      ]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        { sender: 'BOT', text: extractApiError(err, 'Chatbot unavailable'), sourceMode: 'FALLBACK_SAFE' },
      ]);
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="space-y-4 max-w-4xl mx-auto">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2">
          <Bot className="w-6 h-6 text-red-600" />
          <div>
            <h2 className="text-xl font-bold text-slate-900">HemoConnect Grounded AI Assistant</h2>
            <p className="text-xs text-slate-500">Multilingual (English / Hindi / Marathi) • Verified Knowledge Base</p>
          </div>
        </div>
        {conversationUuid && (
          <button
            type="button"
            onClick={resetConversation}
            className="text-xs px-3 py-1.5 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 text-slate-700 font-semibold inline-flex items-center gap-1.5"
          >
            <RotateCcw className="w-3.5 h-3.5" /> New Conversation
          </button>
        )}
      </div>

      <SafetyDisclaimerBanner />

      <div className="flex flex-wrap gap-2">
        {quickQuestions.map((q) => (
          <button
            key={q}
            type="button"
            onClick={() => send(q)}
            className="text-xs px-3 py-1.5 rounded-full bg-white border border-slate-200 hover:border-red-400 text-slate-700"
          >
            {q}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-xl border border-slate-200 shadow-sm flex flex-col h-[460px]">
        <div className="flex-1 overflow-y-auto p-5 space-y-4">
          {messages.map((m, idx) => (
            <div key={idx} className={`flex ${m.sender === 'USER' ? 'justify-end' : 'justify-start'}`}>
              <div
                className={`max-w-[82%] rounded-xl px-4 py-3 text-sm ${
                  m.sender === 'USER'
                    ? 'bg-red-600 text-white'
                    : 'bg-slate-100 text-slate-800 border border-slate-200'
                }`}
              >
                <p className="whitespace-pre-wrap">{m.text}</p>
                {m.sender === 'BOT' && (
                  <div className="mt-2 pt-1.5 border-t border-slate-200/80 text-[10px] text-slate-500 space-y-0.5">
                    <div>
                      Source: <strong>{m.sourceMode}</strong>
                      {m.kbArticleCode ? ` (${m.kbArticleCode})` : ''}
                      {m.confidenceScore != null ? ` • Confidence: ${m.confidenceScore}` : ''}
                    </div>
                    {m.disclaimer && <div className="text-amber-800">{m.disclaimer}</div>}
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>

        {inputError && <p className="px-4 pt-2 text-xs text-red-600 font-medium">{inputError}</p>}

        <form
          onSubmit={(e) => {
            e.preventDefault();
            send();
          }}
          className="p-3 border-t border-slate-200 flex gap-2"
        >
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask a blood donation question..."
            className="flex-1 px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-red-500"
          />
          <button
            type="submit"
            disabled={sending}
            className="px-4 py-2 rounded-lg bg-slate-900 hover:bg-slate-800 text-white text-sm font-semibold inline-flex items-center gap-1.5 disabled:opacity-60"
          >
            <Send className="w-4 h-4" /> Send
          </button>
        </form>
      </div>
    </div>
  );
}
