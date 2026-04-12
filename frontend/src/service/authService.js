import api from '../api/axiosConfig';

export const authService = {
    login: async (credentials) => {
        const response = await api.post('/login', credentials);
        return response.data; // The backend returns a token string according to AuthController
    },
    
    register: async (userData) => {
        const response = await api.post('/register', userData);
        return response.data;
    },

    getAllUsers: async () => {
        const response = await api.get('/allUsers');
        return response.data;
    },

    deleteUser: async (id) => {
        const response = await api.delete(`/${id}`);
        return response.data;
    },

    updateUser: async (id, userData) => {
        const response = await api.put(`/${id}`, userData);
        return response.data;
    }
};
