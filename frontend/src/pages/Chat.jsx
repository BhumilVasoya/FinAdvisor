import React, { useEffect, useRef, useState } from 'react';
import { MdAccountBalance, MdPerson, MdSend } from 'react-icons/md';
import { useAuth } from '../context/AuthContext';
import { chatApi } from '../api/features';
import '../styles/pages.css';

const CHAT_STORAGE_KEY = (email) => `finadvisor_chat_${email || 'guest'}`;
const DEFAULT_WELCOME = [
  { role: 'system', content: 'Hello! I am your AI Financial Advisor. Ask me anything about your finances, budget, or saving tips.' },
];

function formatInline(text) {
  const nodes = [];
  const re = /(\*\*([^*]+)\*\*|\*([^*]+)\*)/g;
  let last = 0;
  let m;
  while ((m = re.exec(text)) !== null) {
    if (m.index > last) nodes.push(text.slice(last, m.index));
    if (m[2]) nodes.push(<strong key={`b-${m.index}`}>{m[2]}</strong>);
    else if (m[3]) nodes.push(<em key={`i-${m.index}`}>{m[3]}</em>);
    last = m.index + m[0].length;
  }
  if (last < text.length) nodes.push(text.slice(last));
  return nodes;
}

function formatBotMessage(text = '') {
  const lines = String(text).split('\n');
  const out = [];
  let list = null;

  const flushList = () => {
    if (!list) return;
    out.push(
      list.type === 'ol' ? (
        <ol key={`ol-${out.length}`} className="bot-list">
          {list.items.map((it, i) => <li key={i}>{formatInline(it)}</li>)}
        </ol>
      ) : (
        <ul key={`ul-${out.length}`} className="bot-list">
          {list.items.map((it, i) => <li key={i}>{formatInline(it)}</li>)}
        </ul>
      )
    );
    list = null;
  };

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const h3 = line.match(/^###\s+(.*)/);
    if (h3) {
      flushList();
      out.push(<h3 key={`h3-${i}`} className="bot-h3">{formatInline(h3[1])}</h3>);
      continue;
    }

    if (/^---\s*$/.test(line)) {
      flushList();
      out.push(<hr key={`hr-${i}`} className="bot-hr" />);
      continue;
    }

    const ul = line.match(/^\s*[-•]\s+(.*)/);
    const ol = line.match(/^\s*\d+\.\s+(.*)/);
    if (ul || ol) {
      const type = ol ? 'ol' : 'ul';
      if (!list || list.type !== type) {
        flushList();
        list = { type, items: [] };
      }
      list.items.push((ul?.[1] || ol?.[1] || '').trim());
      continue;
    }

    flushList();
    if (line.trim().length === 0) {
      out.push(<div key={`sp-${i}`} style={{ height: 10 }} />);
    } else {
      out.push(<p key={`p-${i}`} className="bot-p">{formatInline(line)}</p>);
    }
  }
  flushList();
  return <span className="bot-message-content">{out}</span>;
}

const Chat = () => {
  const { user } = useAuth();
  const email = user?.email;

  const [messages, setMessages] = useState(DEFAULT_WELCOME);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [hydrated, setHydrated] = useState(false);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    if (!email) return;
    try {
      const raw = localStorage.getItem(CHAT_STORAGE_KEY(email));
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed) && parsed.length > 0) setMessages(parsed);
      }
    } catch (_) { /* ignore */ }
    setHydrated(true);
  }, [email]);

  useEffect(() => {
    if (!email || !hydrated) return;
    try {
      localStorage.setItem(CHAT_STORAGE_KEY(email), JSON.stringify(messages));
    } catch (_) { /* ignore */ }
  }, [email, hydrated, messages]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, loading]);

  const handleSend = async (e) => {
    e.preventDefault();
    if (!input.trim()) return;

    const userMessage = { role: 'user', content: input };
    setMessages((prev) => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      const response = await chatApi.sendMessage(input);
      const content =
        typeof response?.data === 'string'
          ? response.data
          : (response?.data?.response ?? response?.data ?? 'No response.');
      setMessages((prev) => [...prev, { role: 'system', content }]);
    } catch (_) {
      setMessages((prev) => [...prev, { role: 'system', content: 'Sorry, I encountered an error. Please try again.' }]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="chat-page">
      <div className="chat-header">
        <div className="chat-header-icon">
          <MdAccountBalance size={28} />
        </div>
        <div>
          <h2 className="chat-header-title">AI Financial Advisor</h2>
          <p className="chat-header-subtitle">Ask about budgets, savings & investments</p>
        </div>
      </div>

      <div className="chat-box">
        <div className="chat-messages">
          {messages.map((msg, index) => (
            <div key={index} className={`message ${msg.role === 'user' ? 'user' : 'bot'}`}>
              <div className="message-avatar">
                {msg.role === 'user' ? <MdPerson size={20} /> : <MdAccountBalance size={20} />}
              </div>
              <div className="message-bubble">
                {msg.role === 'user' ? msg.content : formatBotMessage(msg.content)}
              </div>
            </div>
          ))}

          {loading && (
            <div className="message bot">
              <div className="message-avatar message-avatar-bot">
                <MdAccountBalance size={20} />
              </div>
              <div className="message-bubble message-bubble-typing">
                <span className="typing-dot" />
                <span className="typing-dot" />
                <span className="typing-dot" />
              </div>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>

        <div className="chat-input-area">
          <form onSubmit={handleSend} className="chat-form">
            <input
              className="chat-input"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Ask for savings advice, investment tips..."
              disabled={loading}
            />
            <button type="submit" className="send-btn" disabled={loading || !input.trim()} aria-label="Send">
              <MdSend size={22} />
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Chat;

