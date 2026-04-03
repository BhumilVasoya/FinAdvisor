import api from './axios';

export const insightsApi = {
  getMonthly: () => api.get('/ai-insights/monthly').then((res) => res.data),
};

