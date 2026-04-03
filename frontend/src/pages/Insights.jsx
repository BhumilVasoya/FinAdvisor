import React, { useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import { MdStar } from 'react-icons/md';
import { insightsApi } from '../api/insights';
import { Card } from '../components/UI';
import '../styles/pages.css';

const Insights = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const score = Number(data?.healthScore ?? 0);
  const scoreClass = useMemo(() => {
    if (score >= 75) return 'good';
    if (score >= 45) return 'warn';
    return 'bad';
  }, [score]);

  useEffect(() => {
    const run = async () => {
      setLoading(true);
      try {
        const res = await insightsApi.getMonthly();
        setData(res);
      } catch (err) {
        toast.error(err?.response?.data?.message || 'Failed to load insights');
      } finally {
        setLoading(false);
      }
    };
    run();
  }, []);

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner-page" />
      </div>
    );
  }

  return (
    <div className="insights-page">
      <div>
      <h1 className="page-title">AI Insights</h1>
      </div>
      <Card title="Financial health score" className="insights-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', flexWrap: 'wrap' }}>
          <div className={`insights-score ${scoreClass}`}>{score}</div>
          <div className="text-muted">
            <div style={{ fontWeight: 700, color: 'var(--text-main)' }}>
              <MdStar style={{ verticalAlign: 'middle', marginRight: 6 }} />
              Summary
            </div>
            <div>Based on your recent income, expenses, and patterns.</div>
          </div>
        </div>
      </Card>

      <Card title="Saving tips" className="insights-card">
        <ul className="insights-list success">
          {(data?.savingTips || []).map((t, i) => <li key={i}>{t}</li>)}
        </ul>
      </Card>

      <Card title="Expense reduction suggestions" className="insights-card">
        <ul className="insights-list">
          {(data?.reductionSuggestions || []).map((t, i) => <li key={i}>{t}</li>)}
        </ul>
      </Card>

      <Card title="Budget optimization" className="insights-card">
        <ul className="insights-list">
          {(data?.budgetOptimization || []).map((t, i) => <li key={i}>{t}</li>)}
        </ul>
      </Card>

      <Card title="Unusual spending alerts" className="insights-card danger">
        <ul className="insights-list danger">
          {(data?.unusualSpendingAlerts || []).map((t, i) => <li key={i}>{t}</li>)}
        </ul>
      </Card>
    </div>
  );
};

export default Insights;

