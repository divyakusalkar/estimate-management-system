import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import EstimateService from '../api/EstimateService';
import LoadingSpinner from './LoadingSpinner';
import AlertMessage from './AlertMessage';
import { getErrorMessage, formatCurrency } from '../utils/common';

const EstimateForm = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const isEdit = !!id;

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(null);
    const [formData, setFormData] = useState({
        chainId: '',
        groupName: '',
        brandName: '',
        zoneName: '',
        deliveryDate: '',
        deliveryDetails: '',
        services: [{ serviceName: '', quantity: '', costPerUnit: '', totalCost: 0 }],
    });

    useEffect(() => {
        if (isEdit) {
            fetchEstimate();
        }
    }, [id]);

    const fetchEstimate = async () => {
        setLoading(true);
        try {
            const response = await EstimateService.getEstimateById(id);
            if (response.success) {
                const estimate = response.data;
                setFormData({
                    chainId: estimate.chainId,
                    groupName: estimate.groupName,
                    brandName: estimate.brandName,
                    zoneName: estimate.zoneName,
                    deliveryDate: estimate.deliveryDate.slice(0, 16),
                    deliveryDetails: estimate.deliveryDetails || '',
                    services: estimate.services || [],
                });
            }
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const handleServiceChange = (index, field, value) => {
        const newServices = [...formData.services];
        newServices[index][field] = value;

        // Auto-calculate total cost
        if (field === 'quantity' || field === 'costPerUnit') {
            const qty = field === 'quantity' ? parseFloat(value) : parseFloat(newServices[index].quantity);
            const cost = field === 'costPerUnit' ? parseFloat(value) : parseFloat(newServices[index].costPerUnit);
            if (qty && cost) {
                newServices[index].totalCost = (qty * cost).toFixed(2);
            }
        }

        setFormData((prev) => ({ ...prev, services: newServices }));
    };

    const addService = () => {
        setFormData((prev) => ({
            ...prev,
            services: [
                ...prev.services,
                { serviceName: '', quantity: '', costPerUnit: '', totalCost: 0 },
            ],
        }));
    };

    const removeService = (index) => {
        setFormData((prev) => ({
            ...prev,
            services: prev.services.filter((_, i) => i !== index),
        }));
    };

    const calculateEstimateTotal = () => {
        return formData.services.reduce((sum, service) => sum + parseFloat(service.totalCost || 0), 0).toFixed(2);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError(null);

        try {
            // Validate form
            if (!formData.chainId || !formData.groupName || !formData.brandName || !formData.zoneName || !formData.deliveryDate) {
                setError('Please fill in all required fields');
                setLoading(false);
                return;
            }

            if (formData.services.length === 0) {
                setError('Please add at least one service');
                setLoading(false);
                return;
            }

            for (let service of formData.services) {
                if (!service.serviceName || !service.quantity || !service.costPerUnit) {
                    setError('Please fill in all service fields');
                    setLoading(false);
                    return;
                }
                if (service.quantity <= 0 || service.costPerUnit <= 0) {
                    setError('Service quantity and cost must be greater than 0');
                    setLoading(false);
                    return;
                }
            }

            const submitData = {
                ...formData,
                services: formData.services.map(s => ({
                    ...s,
                    quantity: parseInt(s.quantity),
                    costPerUnit: parseFloat(s.costPerUnit),
                    totalCost: parseFloat(s.totalCost)
                }))
            };

            if (isEdit) {
                await EstimateService.updateEstimate(id, submitData);
                setSuccess('Estimate updated successfully');
            } else {
                await EstimateService.createEstimate(submitData);
                setSuccess('Estimate created successfully');
            }

            setTimeout(() => navigate('/'), 1500);
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    if (loading && isEdit) {
        return <LoadingSpinner />;
    }

    return (
        <div className="py-6">
            <div className="mb-6">
                <h1 className="text-3xl font-bold text-gray-900">
                    {isEdit ? 'Edit Estimate' : 'Create Estimate'}
                </h1>
            </div>

            {error && <AlertMessage type="error" message={error} onClose={() => setError(null)} />}
            {success && <AlertMessage type="success" message={success} onClose={() => setSuccess(null)} />}

            <form onSubmit={handleSubmit} className="space-y-6">
                {/* Basic Information */}
                <div className="card">
                    <h3 className="text-xl font-semibold mb-4">Basic Information</h3>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                            <label className="block text-sm font-medium mb-2">
                                Chain ID <span className="text-red-600">*</span>
                            </label>
                            <input
                                type="text"
                                name="chainId"
                                placeholder="e.g., CHAIN001"
                                className="form-control"
                                value={formData.chainId}
                                onChange={handleInputChange}
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">
                                Group Name <span className="text-red-600">*</span>
                            </label>
                            <input
                                type="text"
                                name="groupName"
                                placeholder="e.g., Group A"
                                className="form-control"
                                value={formData.groupName}
                                onChange={handleInputChange}
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">
                                Brand Name <span className="text-red-600">*</span>
                            </label>
                            <input
                                type="text"
                                name="brandName"
                                placeholder="e.g., Brand X"
                                className="form-control"
                                value={formData.brandName}
                                onChange={handleInputChange}
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">
                                Zone Name <span className="text-red-600">*</span>
                            </label>
                            <input
                                type="text"
                                name="zoneName"
                                placeholder="e.g., Zone North"
                                className="form-control"
                                value={formData.zoneName}
                                onChange={handleInputChange}
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">
                                Delivery Date <span className="text-red-600">*</span>
                            </label>
                            <input
                                type="datetime-local"
                                name="deliveryDate"
                                className="form-control"
                                value={formData.deliveryDate}
                                onChange={handleInputChange}
                                required
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">Delivery Details</label>
                            <input
                                type="text"
                                name="deliveryDetails"
                                placeholder="Optional delivery notes"
                                className="form-control"
                                value={formData.deliveryDetails}
                                onChange={handleInputChange}
                            />
                        </div>
                    </div>
                </div>

                {/* Services */}
                <div className="card">
                    <h3 className="text-xl font-semibold mb-4">Services</h3>
                    <div className="space-y-4">
                        {formData.services.map((service, index) => (
                            <div key={index} className="border rounded-md p-4 bg-gray-50">
                                <div className="grid grid-cols-1 md:grid-cols-5 gap-4 mb-2">
                                    <div>
                                        <label className="block text-sm font-medium mb-2">
                                            Service Name <span className="text-red-600">*</span>
                                        </label>
                                        <input
                                            type="text"
                                            placeholder="e.g., Consulting"
                                            className="form-control"
                                            value={service.serviceName}
                                            onChange={(e) =>
                                                handleServiceChange(index, 'serviceName', e.target.value)
                                            }
                                            required
                                        />
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium mb-2">
                                            Quantity <span className="text-red-600">*</span>
                                        </label>
                                        <input
                                            type="number"
                                            placeholder="0"
                                            className="form-control"
                                            value={service.quantity}
                                            onChange={(e) =>
                                                handleServiceChange(index, 'quantity', e.target.value)
                                            }
                                            min="1"
                                            required
                                        />
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium mb-2">
                                            Cost per Unit <span className="text-red-600">*</span>
                                        </label>
                                        <input
                                            type="number"
                                            placeholder="0.00"
                                            className="form-control"
                                            value={service.costPerUnit}
                                            onChange={(e) =>
                                                handleServiceChange(index, 'costPerUnit', e.target.value)
                                            }
                                            min="0.01"
                                            step="0.01"
                                            required
                                        />
                                    </div>
                                    <div>
                                        <label className="block text-sm font-medium mb-2">Total Cost</label>
                                        <input
                                            type="text"
                                            className="form-control bg-gray-100"
                                            value={formatCurrency(service.totalCost)}
                                            disabled
                                        />
                                    </div>
                                    <div className="flex items-end">
                                        {formData.services.length > 1 && (
                                            <button
                                                type="button"
                                                onClick={() => removeService(index)}
                                                className="btn btn-danger w-full"
                                            >
                                                Remove
                                            </button>
                                        )}
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>

                    <button
                        type="button"
                        onClick={addService}
                        className="mt-4 btn btn-secondary"
                    >
                        + Add Service
                    </button>
                </div>

                {/* Estimate Summary */}
                <div className="card bg-blue-50 border-2 border-blue-200">
                    <div className="flex justify-between items-center">
                        <h3 className="text-xl font-semibold">Estimate Total</h3>
                        <p className="text-3xl font-bold text-blue-600">
                            {formatCurrency(calculateEstimateTotal())}
                        </p>
                    </div>
                </div>

                {/* Form Actions */}
                <div className="flex gap-4 justify-end">
                    <button
                        type="button"
                        onClick={() => navigate('/')}
                        className="btn btn-secondary"
                    >
                        Cancel
                    </button>
                    <button
                        type="submit"
                        disabled={loading}
                        className="btn btn-primary disabled:opacity-50"
                    >
                        {loading ? 'Saving...' : (isEdit ? 'Update Estimate' : 'Create Estimate')}
                    </button>
                </div>
            </form>
        </div>
    );
};

export default EstimateForm;
