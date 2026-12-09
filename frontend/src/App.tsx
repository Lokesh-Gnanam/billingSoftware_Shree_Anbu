import React, { useState, useEffect } from 'react';
import { Navbar } from './components/Navbar';
import { BillForm } from './components/BillForm';
import { BillList } from './components/BillList';
import { StorageDashboard } from './components/StorageDashboard';
import { BillDetailModal } from './components/BillDetailModal';
import { BillResponse, HealthResponse } from './types';
import { api } from './services/api';

export const App: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'new-bill' | 'records' | 'storage'>('new-bill');
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [backendError, setBackendError] = useState(false);
  const [selectedBill, setSelectedBill] = useState<BillResponse | null>(null);

  const fetchHealth = async () => {
    try {
      const data = await api.getHealth();
      setHealth(data);
      setBackendError(false);
    } catch (err) {
      setBackendError(true);
    }
  };

  useEffect(() => {
    fetchHealth();
    const interval = setInterval(fetchHealth, 15000);
    return () => clearInterval(interval);
  }, []);

  const handleBillCreated = (bill: BillResponse) => {
    setSelectedBill(bill);
  };

  return (
    <div className="min-h-screen bg-white text-brand-text flex flex-col font-sans antialiased selection:bg-brand-accent selection:text-brand-text">
      {/* Redesigned Navigation Bar */}
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        health={health}
        backendError={backendError}
      />

      {/* Main Content Workspace */}
      <main className={`flex-1 max-w-7xl w-full mx-auto p-4 sm:p-6 lg:p-8${selectedBill ? ' no-print' : ''}`}>
        {activeTab === 'new-bill' && <BillForm onBillCreated={handleBillCreated} />}
        {activeTab === 'records' && <BillList onSelectBill={setSelectedBill} />}
        {activeTab === 'storage' && <StorageDashboard />}
      </main>

      {/* Bill Detail / Printing Modal */}
      {selectedBill && (
        <BillDetailModal
          bill={selectedBill}
          onClose={() => setSelectedBill(null)}
          onBillUpdated={(updated) => setSelectedBill(updated)}
        />
      )}
    </div>
  );
};

export default App;
