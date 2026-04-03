import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { Button, Input, Card } from '../components/UI';
import { authApi } from '../api/auth';
import { MdAccountBalance } from 'react-icons/md';
import '../styles/pages.css';

const Signup = () => {
  const navigate = useNavigate();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await authApi.register({ name, email, password });
      toast.success('Account created. Please log in.');
      navigate('/login');
    } catch (err) {
      const msg = err?.response?.data?.message || err?.response?.data || 'Signup failed';
      toast.error(msg);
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
        <Card title="Create your account" className="auth-card">
          <form onSubmit={onSubmit}>
            <Input label="Name" value={name} onChange={(e) => setName(e.target.value)} />
            <Input label="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
            <Input
              label="Password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
            <div className="auth-footer">
              Already have an account?{' '}
              <Link to="/login">Log in</Link>
            </div>
            <div className="form-actions">
              <Button type="submit" loading={loading}>Sign up</Button>
            </div>
          </form>
        </Card>
      </div>
    </div>
  );
};

export default Signup;

