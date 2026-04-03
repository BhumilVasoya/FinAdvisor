import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Input, Card } from '../components/UI';
import { MdAccountBalance } from 'react-icons/md';
import '../styles/pages.css';

const ForgotPassword = () => {
  const [email, setEmail] = useState('');
  const [sent, setSent] = useState(false);
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      setSent(true);
    } catch (_) {
      setSent(true);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card-wrap">
        <div className="auth-logo">
          <div className="auth-logo-icon">
            <MdAccountBalance size={22} />
          </div>
          <span className="auth-logo-text">FinAdvisor</span>
        </div>
        <Card title="Forgot password" className="auth-card">
          {!sent ? (
            <form onSubmit={onSubmit}>
              <Input label="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
              <div className="form-actions">
                <Button type="submit" loading={loading}>Send reset link</Button>
              </div>
            </form>
          ) : (
            <div className="auth-footer">
              Check your email for next steps. <br />
              <Link to="/login">Back to login</Link>
            </div>
          )}
        </Card>
      </div>
    </div>
  );
};

export default ForgotPassword;

