import api from './axios';

export const statementsApi = {
  upload: (file) => {
    const form = new FormData();
    form.append('file', file);
    return api.post('/statements/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

