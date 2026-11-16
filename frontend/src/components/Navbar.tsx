import React, { useState } from 'react';
import { ShieldCheck, HardDrive, PlusCircle, Search, AlertCircle, Calendar } from 'lucide-react';
import { HealthResponse } from '../types';
import sajLogo from '../assets/saj-logo.png';

interface NavbarProps {
  activeTab: 'new-bill' | 'records' | 'storage';
  setActiveTab: (tab: 'new-bill' | 'records' | 'storage') => void;
  health: HealthResponse | null;
  backendError: boolean;
}

export const Navbar: React.FC<NavbarProps> = ({
  activeTab,
  setActiveTab,
  health,
  backendError,
}) => {
  const [logoError, setLogoError] = useState(false);

  const isOnline = !backendError && health && health.status === 'UP';

  return (
    <header className="bg-white border-b border-brand-border shadow-soft sticky top-0 z-30">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-20">
          {/* Logo & Brand Name */}
          <div className="flex items-center gap-3.5">
            <div className="flex items-center justify-center h-12 w-12 rounded-xl bg-brand-surface border border-brand-border p-1.5 shadow-sm overflow-hidden flex-shrink-0">
              {!logoError ? (
                <img
                  src={sajLogo}
                  alt="Sree Anbu Jewellers & Finance Logo"
                  className="h-full w-full object-contain"
                  onError={() => setLogoError(true)}
                />
              ) : (
                <div className="w-full h-full rounded-lg bg-brand-primary text-white flex items-center justify-center font-bold text-xs">
                  SAJ
                </div>
              )}
            </div>

            <div className="flex flex-col">
              <span className="font-extrabold text-base sm:text-lg text-brand-text leading-tight tracking-tight">
                ஸ்ரீ அன்பு ஜூவல்லர்ஸ் & பைனான்ஸ்
              </span>
              <span className="text-[11px] font-bold text-brand-secondary tracking-wider uppercase mt-0.5">
                SREE ANBU JEWELLERS & FINANCE • BILLING DESKTOP
              </span>
            </div>
          </div>

          {/* Navigation Tabs */}
          <nav className="flex items-center gap-1.5 sm:gap-2">
            <button
              onClick={() => setActiveTab('new-bill')}
              className={`flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs sm:text-sm font-semibold transition-all ${
                activeTab === 'new-bill'
                  ? 'bg-brand-primary text-white shadow-sm'
                  : 'text-brand-text hover:bg-brand-surface hover:text-brand-primary'
              }`}
            >
              <PlusCircle className="w-4 h-4" />
              <span>புதிய அடகு (New Bill)</span>
            </button>

            <button
              onClick={() => setActiveTab('records')}
              className={`flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs sm:text-sm font-semibold transition-all ${
                activeTab === 'records'
                  ? 'bg-brand-primary text-white shadow-sm'
                  : 'text-brand-text hover:bg-brand-surface hover:text-brand-primary'
              }`}
            >
              <Search className="w-4 h-4" />
              <span>அடகு பதிவுகள் (Records)</span>
            </button>

            <button
              onClick={() => setActiveTab('storage')}
              className={`flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs sm:text-sm font-semibold transition-all ${
                activeTab === 'storage'
                  ? 'bg-brand-primary text-white shadow-sm'
                  : 'text-brand-text hover:bg-brand-surface hover:text-brand-primary'
              }`}
            >
              <HardDrive className="w-4 h-4" />
              <span>சேமிப்பு & காப்புநகல் (Storage & Backup)</span>
            </button>
          </nav>

          {/* Status Indicators: Business Date & Database Connection */}
          <div className="flex items-center gap-3">
            {/* Current Business Date */}
            <div className="hidden md:flex items-center gap-2 px-3 py-1.5 bg-brand-surface border border-brand-border rounded-xl text-xs">
              <Calendar className="w-3.5 h-3.5 text-brand-primary" />
              <div className="text-left">
                <div className="text-[10px] text-brand-secondary font-medium leading-none">வணிக தேதி (Date)</div>
                <div className="text-xs font-bold text-brand-text leading-tight mt-0.5">
                  {health?.businessDate || new Date().toISOString().split('T')[0]}
                </div>
              </div>
            </div>

            {/* Backend & DB Status */}
            {isOnline ? (
              <div className="flex items-center gap-1.5 px-3 py-1.5 bg-brand-surface border border-brand-border text-brand-text text-xs font-semibold rounded-xl shadow-sm">
                <ShieldCheck className="w-4 h-4 text-brand-primary" />
                <span>SQLite Online</span>
              </div>
            ) : (
              <div className="flex items-center gap-1.5 px-3 py-1.5 bg-red-50 border border-red-200 text-red-800 text-xs font-semibold rounded-xl shadow-sm">
                <AlertCircle className="w-4 h-4 text-red-600 animate-pulse" />
                <span>இணைப்பு இல்லை (Offline)</span>
              </div>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};
