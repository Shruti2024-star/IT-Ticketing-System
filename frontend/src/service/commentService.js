import api from '../api/axiosConfig';

export const commentService = {
    getAllComments: async (ticketId) => {
        const response = await api.get(`/comment/get/${ticketId}`);
        return response.data;
    },
    
    createComment: async (ticketId, commentData) => {
        const response = await api.post(`/comment/add/${ticketId}`, commentData);
        return response.data;
    },

    deleteComment: async (commentId) => {
        const response = await api.delete(`/comment/delete/${commentId}`);
        return response.data;
    }
};
