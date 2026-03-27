import React from 'react';

const AlertMessage = ({ type = 'info', message, onClose }) => {
    const bgColorMap = {
        success: 'bg-green-100 border border-green-400 text-green-700',
        error: 'bg-red-100 border border-red-400 text-red-700',
        warning: 'bg-yellow-100 border border-yellow-400 text-yellow-700',
        info: 'bg-blue-100 border border-blue-400 text-blue-700',
    };

    return (
        <div className={`p-4 rounded-md ${bgColorMap[type]} flex justify-between items-center`}>
            <span>{message}</span>
            {onClose && (
                <button
                    onClick={onClose}
                    className="ml-2 text-2xl leading-none focus:outline-none"
                >
                    ×
                </button>
            )}
        </div>
    );
};

export default AlertMessage;
