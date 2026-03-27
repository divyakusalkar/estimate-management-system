import React from 'react';
import { Link } from 'react-router-dom';

const Header = () => {
    return (
        <header className="bg-blue-700 text-white shadow-lg">
            <nav className="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
                <Link to="/" className="text-2xl font-bold">
                    Estimate Management System
                </Link>
                <ul className="flex gap-8">
                    <li>
                        <Link to="/" className="hover:text-blue-200 transition">
                            Dashboard
                        </Link>
                    </li>
                    <li>
                        <Link to="/estimate/create" className="hover:text-blue-200 transition">
                            Create Estimate
                        </Link>
                    </li>
                </ul>
            </nav>
        </header>
    );
};

export default Header;
