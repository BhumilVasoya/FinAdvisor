import React, { useEffect, useMemo, useRef, useState } from 'react';
import toast from 'react-hot-toast';
import { MdPieChart, MdWarning } from 'react-icons/md';
import { Button, Card, Input } from '../components/UI';
import { useAuth } from '../context/AuthContext';
import api from '../api/axios';
import '../styles/pages.css';

const Budget = () => {
  const { user } = useAuth();
  const email = user?.email;

  const [category, setCategory] = useState('food');
  const [amount, setAmount] = useState('');
  const [status, setStatus] = useState(null);
  const [compare, setCompare] = useState(null);
  const [loading, setLoading] = useState(false);

  const exceeded = !!status?.exceeded;

  const load = async (cat) => {
    if (!cat) return;
    setLoading(true);
    try {
      const [statusRes, compareRes] = await Promise.all([
        api.get('/budget/status', { params: { category: cat } }),
        api.get('/budget/compare', { params: { category: cat } }),
      ]);
      setStatus(statusRes.data || null);
      setCompare(compareRes.data || null);
    } catch (_) {
      setStatus(null);
      setCompare(null);
    } finally {
      setLoading(false);
    }
  };

  const debounceRef = useRef(null);

  // Debounce: only call load() 500ms after user stops typing category
  useEffect(() => {
    clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      load(category);
    }, 500);
    return () => clearTimeout(debounceRef.current);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [category]);

  const remainingLabel = useMemo(() => {
    if (!status) return '—';
    const v = Number(status.remaining || 0);
    return `₹${v.toFixed(2)}`;
  }, [status]);

  const onSetBudget = async (e) => {
    e.preventDefault();
    if (!email) return;
    try {
      await api.post('/budget/set', {
        userEmail: email,
        category,
        amount: Number(amount),
      });
      toast.success('Budget saved');
      setAmount('');
      await load(category);
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Failed to set budget');
    }
  };

  return (
    <div className="budget-page">
      <div>
        <h1 className="page-title">Budget</h1>
      </div>
      <div className="budget-grid">
        <Card className="budget-card">
          <div className="card-content">
            <div className="section-header">
              <div className="section-icon primary"><MdPieChart /></div>
              <div>
                <div className="section-title">Set monthly budget</div>
                <div className="section-subtitle">Choose category and set your limit</div>
              </div>
            </div>

            <form className="budget-form" onSubmit={onSetBudget}>
              <Input label="Category" value={category} onChange={(e) => setCategory(e.target.value)} />
              <Input label="Amount" type="number" value={amount} onChange={(e) => setAmount(e.target.value)} />
              <Button type="submit">Save budget</Button>
            </form>
          </div>
        </Card>

        <Card className="budget-card">
          <div className="card-content">
            <div className="section-header">
              <div className={`section-icon ${exceeded ? 'danger' : 'primary'}`}>
                <MdWarning />
              </div>
              <div>
                <div className="section-title">Current status</div>
                <div className="section-subtitle">Budget vs spending this month</div>
              </div>
            </div>

            {loading ? (
              <div className="text-muted">Loading…</div>
            ) : status?.message ? (
              <div className="text-muted">{status.message}</div>
            ) : status ? (
              <>
                <div className="status-list">
                  <div className="status-row">
                    <span className="label">Budget</span>
                    <span className="value">₹{Number(status.budget || 0).toFixed(2)}</span>
                  </div>
                  <div className="status-row">
                    <span className="label">Spent</span>
                    <span className={`value ${exceeded ? 'danger' : 'success'}`}>₹{Number(status.spent || 0).toFixed(2)}</span>
                  </div>
                  <div className="status-row">
                    <span className="label">Remaining</span>
                    <span className={`value ${exceeded ? 'danger' : 'success'}`}>{remainingLabel}</span>
                  </div>
                </div>
                {exceeded && <div className="budget-alert">You have exceeded your budget for this category.</div>}
              </>
            ) : (
              <div className="text-muted">Select a category and set a budget to see status.</div>
            )}
          </div>
        </Card>
      </div>

      <Card title="Budget vs Actual" className="budget-card">
        {compare && compare.budget != null ? (
          <div className="compare-grid">
            <div className="compare-item">
              <div className="label">Budget</div>
              <div className="value primary">₹{Number(compare.budget || 0).toFixed(2)}</div>
            </div>
            <div className="compare-item">
              <div className="label">Actual</div>
              <div className="value danger">₹{Number(compare.actual || 0).toFixed(2)}</div>
            </div>
          </div>
        ) : (
          <div className="text-muted">No comparison data yet.</div>
        )}
      </Card>
    </div>
  );
};

export default Budget;

