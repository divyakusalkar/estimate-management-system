import api from './api';

const EstimateService = {
    // Get all estimates
    getAllEstimates: async (page = 0, size = 10, sortBy = 'estimateId', direction = 'DESC') => {
        try {
            const response = await api.get('/estimates', {
                params: { page, size, sortBy, direction },
            });
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Search estimates
    searchEstimates: async (searchTerm, page = 0, size = 10) => {
        try {
            const response = await api.get('/estimates/search', {
                params: { searchTerm, page, size },
            });
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Filter by date range
    filterByDateRange: async (startDate, endDate, page = 0, size = 10) => {
        try {
            const response = await api.get('/estimates/filter', {
                params: {
                    startDate: startDate.toISOString(),
                    endDate: endDate.toISOString(),
                    page,
                    size,
                },
            });
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Get estimate by ID
    getEstimateById: async (id) => {
        try {
            const response = await api.get(`/estimates/${id}`);
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Create estimate
    createEstimate: async (estimateData) => {
        try {
            const response = await api.post('/estimates', estimateData);
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Update estimate
    updateEstimate: async (id, estimateData) => {
        try {
            const response = await api.put(`/estimates/${id}`, estimateData);
            return response.data;
        } catch (error) {
            throw error;
        }
    },

    // Delete estimate
    deleteEstimate: async (id) => {
        try {
            const response = await api.delete(`/estimates/${id}`);
            return response.data;
        } catch (error) {
            throw error;
        }
    },
};

export default EstimateService;
