import api from './axios';

export const budgetApi = {
    setBudget: (data) => api.post('/budget/set', data),
    getStatus: () => api.get('/budget/status'),
    compare: () => api.get('/budget/compare'),
};

export const reportApi = {
    getMonthlySummary: () => api.get('/report/monthly-summary'),
    downloadPdf: () => api.get('/report/download/pdf', { responseType: 'blob' }),
    downloadCsv: () => api.get('/report/download/csv', { responseType: 'blob' }),
};

export const chatApi = {
    sendMessage: (message) => api.post('/chat', { message }),
    getInsights: () => api.get('/ai-insights/monthly'),
};
