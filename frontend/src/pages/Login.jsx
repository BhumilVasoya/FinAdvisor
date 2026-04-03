import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { Button, Input, Card } from '../components/UI';
import { useAuth } from '../context/AuthContext';
import { MdAccountBalance } from 'react-icons/md';
import '../styles/pages.css';

const Login = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await login(email, password);
      toast.success('Logged in');
      navigate('/');
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Login failed');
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
        <Card title="Welcome back" className="auth-card">
          <form onSubmit={onSubmit}>
            <Input label="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
            <Input label="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
            <div className="auth-forgot-wrap">
              <Link className="auth-forgot-link" to="/forgot-password">Forgot password?</Link>
            </div>
            <div className="auth-footer">
              New here? <Link to="/signup">Create an account</Link>
            </div>
            <div className="form-actions">
              <Button type="submit" loading={loading}>Login</Button>
            </div>
          </form>
        </Card>
      </div>
    </div>
  );
};

export default Login;

