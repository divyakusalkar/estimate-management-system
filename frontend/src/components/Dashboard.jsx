import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import EstimateService from '../api/EstimateService';
import LoadingSpinner from './LoadingSpinner';
import AlertMessage from './AlertMessage';
import ConfirmDialog from './ConfirmDialog';
import { formatDate, formatCurrency, getErrorMessage } from '../utils/common';
import Pagination from './Pagination';

const Dashboard = () => {
    const navigate = useNavigate();
    const [estimates, setEstimates] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize] = useState(10);
    const [totalPages, setTotalPages] = useState(0);
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [deleteId, setDeleteId] = useState(null);
    const [showDeleteModal, setShowDeleteModal] = useState(false);

    useEffect(() => {
        fetchEstimates(0);
    }, []);

    const fetchEstimates = async (page) => {
        setLoading(true);
        setError(null);
        try {
            let response;
            if (searchTerm && startDate && endDate) {
                response = await EstimateService.filterByDateRange(
                    new Date(startDate),
                    new Date(endDate),
                    page,
                    pageSize
                );
            } else if (searchTerm) {
                response = await EstimateService.searchEstimates(searchTerm, page, pageSize);
            } else if (startDate && endDate) {
                response = await EstimateService.filterByDateRange(
                    new Date(startDate),
                    new Date(endDate),
                    page,
                    pageSize
                );
            } else {
                response = await EstimateService.getAllEstimates(page, pageSize);
            }

            if (response.success) {
                setEstimates(response.data.content);
                setCurrentPage(response.data.pageNumber);
                setTotalPages(response.data.totalPages);
            }
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = (e) => {
        e.preventDefault();
        setCurrentPage(0);
        fetchEstimates(0);
    };

    const handleReset = () => {
        setSearchTerm('');
        setStartDate('');
        setEndDate('');
        setCurrentPage(0);
        fetchEstimates(0);
    };

    const handleEdit = (id) => {
        navigate(`/estimate/edit/${id}`);
    };

    const handleDelete = (id) => {
        setDeleteId(id);
        setShowDeleteModal(true);
    };

    const confirmDelete = async () => {
        try {
            setLoading(true);
            await EstimateService.deleteEstimate(deleteId);
            setSuccess('Estimate deleted successfully');
            setShowDeleteModal(false);
            setDeleteId(null);
            fetchEstimates(currentPage);
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="py-6">
            <div className="mb-6">
                <h1 className="text-3xl font-bold text-gray-900 mb-4">Estimates</h1>
                <button
                    onClick={() => navigate('/estimate/create')}
                    className="btn btn-primary"
                >
                    + Create Estimate
                </button>
            </div>

            {error && (
                <AlertMessage
                    type="error"
                    message={error}
                    onClose={() => setError(null)}
                />
            )}
            {success && (
                <AlertMessage
                    type="success"
                    message={success}
                    onClose={() => setSuccess(null)}
                />
            )}

            {/* Search and Filter Section */}
            <div className="card mb-6">
                <h3 className="text-lg font-semibold mb-4">Search & Filter</h3>
                <form onSubmit={handleSearch} className="space-y-4">
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                        <div>
                            <label className="block text-sm font-medium mb-2">Search</label>
                            <input
                                type="text"
                                placeholder="Chain ID / Brand..."
                                className="form-control"
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">Start Date</label>
                            <input
                                type="datetime-local"
                                className="form-control"
                                value={startDate}
                                onChange={(e) => setStartDate(e.target.value)}
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">End Date</label>
                            <input
                                type="datetime-local"
                                className="form-control"
                                value={endDate}
                                onChange={(e) => setEndDate(e.target.value)}
                            />
                        </div>
                        <div className="flex gap-2 items-end">
                            <button type="submit" className="btn btn-primary w-full">
                                Search
                            </button>
                            <button
                                type="button"
                                onClick={handleReset}
                                className="btn btn-secondary w-full"
                            >
                                Reset
                            </button>
                        </div>
                    </div>
                </form>
            </div>

            {/* Estimates Table */}
            <div className="card">
                {loading && !estimates.length ? (
                    <LoadingSpinner />
                ) : estimates.length === 0 ? (
                    <p className="text-center text-gray-500 py-8">No estimates found</p>
                ) : (
                    <>
                        <div className="table-container">
                            <table className="table">
                                <thead>
                                    <tr>
                                        <th>Estimate ID</th>
                                        <th>Chain ID</th>
                                        <th>Brand</th>
                                        <th>Zone</th>
                                        <th>Total Cost</th>
                                        <th>Delivery Date</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {estimates.map((estimate) => (
                                        <tr key={estimate.estimateId}>
                                            <td className="font-semibold">#{estimate.estimateId}</td>
                                            <td>{estimate.chainId}</td>
                                            <td>{estimate.brandName}</td>
                                            <td>{estimate.zoneName}</td>
                                            <td className="font-semibold text-green-600">
                                                {formatCurrency(estimate.totalCost)}
                                            </td>
                                            <td>{formatDate(estimate.deliveryDate)}</td>
                                            <td>
                                                <div className="flex gap-2">
                                                    <button
                                                        onClick={() => handleEdit(estimate.estimateId)}
                                                        className="px-3 py-1 bg-blue-500 hover:bg-blue-600 text-white rounded text-sm font-semibold"
                                                    >
                                                        Edit
                                                    </button>
                                                    <button
                                                        onClick={() => handleDelete(estimate.estimateId)}
                                                        className="px-3 py-1 bg-red-500 hover:bg-red-600 text-white rounded text-sm font-semibold"
                                                    >
                                                        Delete
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <Pagination
                                currentPage={currentPage}
                                totalPages={totalPages}
                                onPageChange={(page) => {
                                    setCurrentPage(page);
                                    fetchEstimates(page);
                                }}
                            />
                        )}
                    </>
                )}
            </div>

            {/* Delete Confirmation Modal */}
            {showDeleteModal && (
                <ConfirmDialog
                    title="Delete Estimate"
                    message="Are you sure you want to delete this estimate? This action cannot be undone."
                    onConfirm={confirmDelete}
                    onCancel={() => {
                        setShowDeleteModal(false);
                        setDeleteId(null);
                    }}
                    confirmText="Delete"
                />
            )}
        </div>
    );
};

export default Dashboard;
