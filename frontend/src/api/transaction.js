import api from './axios';

export const incomeApi = {
    getAll: () => api.get('/incomes'),
    create: (data) => api.post('/incomes', data),
    update: (id, data) => api.put(`/incomes/${id}`, data),
    delete: (id) => api.delete(`/incomes/${id}`),
    getByDate: (startDate, endDate) =>
        api.get('/incomes/byDate', { params: { startDate, endDate } }),
};

export const expenseApi = {
    getAll: () => api.get('/expenses'),
    create: (data) => api.post('/expenses', data),
    update: (id, data) => api.put(`/expenses/${id}`, data),
    delete: (id) => api.delete(`/expenses/${id}`),
    getByDate: (startDate, endDate) =>
        api.get('/expenses/byDate', { params: { startDate, endDate } }),
    getByCategory: (category) => api.get(`/expenses/byCategory?category=${category}`),
    getByCategoryAndDate: (category, startDate, endDate) =>
        api.get('/expenses/byCategoryAndDate', { params: { category, startDate, endDate } }),
};
