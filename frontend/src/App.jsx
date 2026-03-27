import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Header from './components/Header';
import Footer from './components/Footer';
import Dashboard from './components/Dashboard';
import EstimateForm from './components/EstimateForm';
import './styles/globals.css';

function App() {
    return (
        <Router future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
            <div className="flex flex-col min-h-screen">
                <Header />
                <main className="flex-grow max-w-7xl mx-auto w-full px-4">
                    <Routes>
                        <Route path="/" element={<Dashboard />} />
                        <Route path="/estimate/create" element={<EstimateForm />} />
                        <Route path="/estimate/edit/:id" element={<EstimateForm />} />
                    </Routes>
                </main>
                <Footer />
            </div>
        </Router>
    );
}

export default App;
