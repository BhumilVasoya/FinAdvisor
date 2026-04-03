import React, { useEffect, useState } from 'react';
import { Chart as ChartJS, CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Legend, ArcElement } from 'chart.js';
import { Doughnut, Line } from 'react-chartjs-2';
import { incomeApi, expenseApi } from '../api/transaction';
import { getIncomeVsExpenseTrend } from '../api/report';
import { Card } from '../components/UI';
import { formatCurrency } from '../utils/format';
import { MdTrendingUp, MdTrendingDown, MdAccountBalanceWallet } from 'react-icons/md';
import '../styles/pages.css';
import { useTheme } from '../context/ThemeContext';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, ArcElement, Tooltip, Legend);

const Dashboard = () => {
  const { theme } = useTheme();
  const [incomes, setIncomes] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [trend, setTrend] = useState([]);
  const [loading, setLoading] = useState(true);

  // ... (fetch logic remains same)

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [incomeRes, expenseRes, trendRes] = await Promise.all([
          incomeApi.getAll(),
          expenseApi.getAll(),
          getIncomeVsExpenseTrend(6),
        ]);
        setIncomes(incomeRes.data || []);
        setExpenses(expenseRes.data || []);
        setTrend(Array.isArray(trendRes) ? trendRes : []);
      } catch (error) {
        console.error('Error fetching dashboard data', error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const totalIncome = incomes.reduce((acc, curr) => acc + (Number(curr.amount) || 0), 0);
  const totalExpense = expenses.reduce((acc, curr) => acc + (Number(curr.amount) || 0), 0);
  const balance = totalIncome - totalExpense;

  const recentTransactions = [
    ...incomes.map((i) => ({ ...i, type: 'income', title: i.source })),
    ...expenses.map((e) => ({ ...e, type: 'expense', title: e.category || e.description })),
  ]
    .sort((a, b) => new Date(b.date) - new Date(a.date))
    .slice(0, 5);

  const pieData = {
    labels: ['Income', 'Expense'],
    datasets: [
      {
        label: 'This month',
        data: [totalIncome, totalExpense],
        backgroundColor: ['rgba(16, 185, 129, 0.8)', 'rgba(239, 68, 68, 0.8)'],
        borderColor: ['rgba(16, 185, 129, 1)', 'rgba(239, 68, 68, 1)'],
        borderWidth: 1,
      },
    ],
  };

  const chartTextColor = theme === 'dark' ? '#f1f5f9' : '#334155';

  const pieOptions = {
    responsive: true,
    maintainAspectRatio: false,
    cutout: '70%',
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          color: chartTextColor,
        },
      },
      tooltip: {
        callbacks: {
          label: (ctx) => `${ctx.label}: ${formatCurrency(ctx.parsed || 0)}`,
        },
      },
    },
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner-page" />
      </div>
    );
  }

  return (
    <div className="dashboard-container">
      <div>
      <h1 className="page-title">Dashboard Overview</h1>
      </div>
      <div className="stats-grid">
        <Card className="stat-card income">
          <div className="stat-icon"><MdTrendingUp /></div>
          <div>
            <h3>Total Income</h3>
            <p className="stat-value">{formatCurrency(totalIncome)}</p>
          </div>
        </Card>
        <Card className="stat-card expense">
          <div className="stat-icon"><MdTrendingDown /></div>
          <div>
            <h3>Total Expenses</h3>
            <p className="stat-value">{formatCurrency(totalExpense)}</p>
          </div>
        </Card>
        <Card className="stat-card balance">
          <div className="stat-icon"><MdAccountBalanceWallet /></div>
          <div>
            <h3>Total Balance</h3>
            <p className="stat-value">{formatCurrency(balance)}</p>
          </div>
        </Card>
      </div>

      <div className="charts-grid">


        <Card title="Income vs Expense (Pie Chart)" className="chart-card">
          <div className="chart-placeholder chart-placeholder-donut">
            <Doughnut data={pieData} options={pieOptions} />
          </div>
        </Card>

        <Card title="Recent Transactions" className="transactions-card">
          <ul className="transaction-list">
            {recentTransactions.map((t) => (
              <li key={`${t.type}-${t.id}`} className={`transaction-item ${t.type}`}>
                <div className="transaction-info">
                  <span className="transaction-title">{t.title || t.source || t.category || '—'}</span>
                  <span className="transaction-date">{new Date(t.date).toLocaleDateString()}</span>
                </div>
                <span className="transaction-amount">
                  {t.type === 'income' ? '+' : '-'}{formatCurrency(t.amount)}
                </span>
              </li>
            ))}
            {recentTransactions.length === 0 && (
              <li className="text-muted" style={{ padding: '1rem', textAlign: 'center' }}>
                No recent transactions
              </li>
            )}
          </ul>
        </Card>
      </div>
    </div>
  );
};

export default Dashboard;

