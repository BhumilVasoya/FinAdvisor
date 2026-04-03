import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { FileDown, FileText } from 'lucide-react';
import { Button, Card, Input } from '../components/UI';
import { getMonthlySummary } from '../api/report';
import { formatCurrency } from '../utils/format';
import '../styles/pages.css';

const getCurrentMonth = () => new Date().toISOString().slice(0, 7); // YYYY-MM

const Reports = () => {
  const [month, setMonth] = useState(getCurrentMonth);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);

  // Call once on mount for current month
  useEffect(() => {
    load(month);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const load = async (m) => {
    const safeMonth = m || getCurrentMonth();
    setLoading(true);
    try {
      const res = await getMonthlySummary(`${safeMonth}-01`);
      setData(res || null);
    } catch (err) {
      toast.error(err?.response?.data?.message || 'Failed to load report');
    } finally {
      setLoading(false);
    }
  };

  const handleMonthChange = (e) => {
    const value = e.target.value;
    setMonth(value);
    if (value) load(value);
  };

  const download = async (type) => {
    try {
      const token = localStorage.getItem('token');
      const safeMonth = month || getCurrentMonth();
      const url = `/api/report/download/${type}?date=${safeMonth}-01`;
      const res = await fetch(url, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      const blob = await res.blob();
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = `FinAdvisor_${safeMonth}_Report.${type}`;
      a.click();
      URL.revokeObjectURL(a.href);
    } catch (_) {
      toast.error('Download failed');
    }
  };

  return (
    <div className="reports-page">
      <div className="page-header">
        <h1 className="page-title">Financial Reports</h1>
      </div>

      <div className="reports-toolbar">
        <div className="month-picker-wrap">
          <Input
            label="Select Month"
            type="month"
            value={month}
            max={getCurrentMonth()}
            onChange={handleMonthChange}
          />
        </div>

        <div className="toolbar-actions-right">
          <Button
            variant="secondary"
            className="btn-creative"
            onClick={() => download('pdf')}
            disabled={loading || !data}
          >
            <FileText size={16} className="btn-icon" /> PDF
          </Button>
          <Button
            variant="secondary"
            className="btn-creative"
            onClick={() => download('csv')}
            disabled={loading || !data}
          >
            <FileDown size={16} className="btn-icon" /> CSV
          </Button>
        </div>
      </div>

      <Card title="Monthly Summary">
        {loading ? (
          <div className="loading-container">
            <div className="spinner-page" />
          </div>
        ) : !data ? (
          <div className="text-muted" style={{ padding: '2rem', textAlign: 'center' }}>
            No transaction data found for {month}.
          </div>
        ) : (
          <>
            <div className="summary-grid">
              <div className="summary-item">
                <div className="label">Period</div>
                <div className="value">{data.monthName}</div>
              </div>
              <div className="summary-item income">
                <div className="label">Total Income</div>
                <div className="value mono">{formatCurrency(data.totalIncome)}</div>
              </div>
              <div className="summary-item expense">
                <div className="label">Total Expense</div>
                <div className="value mono">{formatCurrency(data.totalExpenses)}</div>
              </div>
              <div className="summary-item savings">
                <div className="label">Net Savings</div>
                <div className="value mono">{formatCurrency(data.netSavings)}</div>
              </div>
              <div className="summary-item percentage">
                <div className="label">Savings %</div>
                <div className="value mono">{Number(data.savingsPercentage || 0).toFixed(2)}%</div>
              </div>
            </div>

            
          </>
        )}
      </Card>
    </div >
  );
};

export default Reports;