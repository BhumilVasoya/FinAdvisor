import api from './axios';

export const getMonthlySummary = (date) =>
  api.get('/report/monthly-summary', { params: { date } }).then((res) => res.data);

export const getIncomeVsExpenseTrend = (months = 6) =>
  api.get('/report/income-expense-trend', { params: { months } }).then((res) => res.data);

