import api from '../api/axiosConfig';

export const ticketService = {
    getAllTickets: async () => {
        const response = await api.get('/ticket/get');
        return response.data;
    },
    
    getTicketById: async (id) => {
        const response = await api.get(`/ticket/get/${id}`);
        return response.data;
    },

    createTicket: async (ticketData) => {
        const response = await api.post('/ticket', ticketData);
        return response.data;
    },

    updateTicket: async (id, ticketData) => {
        const response = await api.post(`/ticket/update/${id}`, ticketData);
        return response.data;
    },

    assignTicket: async (id) => {
        const response = await api.post(`/ticket/assign/${id}`);
        return response.data;
    },

    setStatus: async (id, newStatus) => {
        const response = await api.post(`/ticket/setstatus/${id}`, newStatus);
        return response.data;
    },

    deleteTicket: async (id) => {
        const response = await api.delete(`/ticket/${id}`);
        return response.data;
    }
};
