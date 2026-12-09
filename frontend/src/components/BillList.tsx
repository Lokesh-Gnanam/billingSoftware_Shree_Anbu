import React, { useState, useEffect } from 'react';
import { Search, Eye, RefreshCw, AlertCircle, X, FileText, Calendar } from 'lucide-react';
import { BillResponse } from '../types';
import { api } from '../services/api';

interface BillListProps {
  onSelectBill: (bill: BillResponse) => void;
}

export const BillList: React.FC<BillListProps> = ({ onSelectBill }) => {
  const [bills, setBills] = useState<BillResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchError, setSearchError] = useState<string | null>(null);

  const loadRecentBills = async () => {
    setLoading(true);
    setSearchError(null);
    try {
      const data = await api.getRecentBills();
      setBills(data);
    } catch (err: any) {
      setSearchError('பதிவுகளைப் பெறுவதில் பிழை: ' + (err.message || 'Error fetching records'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRecentBills();
  }, []);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    const query = searchQuery.trim();
    if (!query) {
      loadRecentBills();
      return;
    }

    setLoading(true);
    setSearchError(null);
    const q = query.toUpperCase();

    try {
      let result: BillResponse;
      if (q.startsWith('SAJ-')) {
        result = await api.getBillById(q);
      } else {
        result = await api.getBillByPawnNumber(q);
      }
      setBills([result]);
    } catch (err: any) {
      setSearchError(`தேடல் முடிவு கிடைக்கவில்லை: "${query}" (${err.message})`);
      setBills([]);
    } finally {
      setLoading(false);
    }
  };

  const handleClearSearch = () => {
    setSearchQuery('');
    loadRecentBills();
  };

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      {/* Header & Search Container */}
      <div className="bg-white p-6 rounded-2xl border border-brand-border shadow-card space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <h2 className="font-title text-xl sm:text-2xl font-bold text-brand-text flex items-center gap-2">
              <FileText className="w-6 h-6 text-brand-primary" />
              <span>அடகு பதிவுகள் தேடல் (Pawn Records Search)</span>
            </h2>
            <p className="text-xs text-brand-secondary mt-0.5">
              அடகு எண் (எ.கா: A-000001) அல்லது ரசீது எண் (எ.கா: SAJ-2026-161101) உள்ளிட்டு தேடவும்
            </p>
          </div>

          <button
            type="button"
            onClick={loadRecentBills}
            className="flex items-center gap-1.5 px-3.5 py-2 bg-brand-surface hover:bg-brand-border text-brand-primary font-bold text-xs rounded-xl border border-brand-border transition shadow-sm"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
            <span>புதுப்பி (Refresh)</span>
          </button>
        </div>

        {/* Search Input Bar */}
        <form onSubmit={handleSearch} className="flex gap-2">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-brand-secondary absolute left-3.5 top-3" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="அடகு எண் (A-000001) அல்லது ரசீது எண் (SAJ-YYYY-DDMMNN) உள்ளிடவும்..."
              className="w-full pl-10 pr-9 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
            />
            {searchQuery && (
              <button
                type="button"
                onClick={handleClearSearch}
                className="absolute right-3 top-3 text-brand-secondary hover:text-brand-text"
              >
                <X className="w-4 h-4" />
              </button>
            )}
          </div>
          <button
            type="submit"
            className="px-6 py-2.5 bg-brand-primary hover:bg-brand-primary-hover text-white font-bold text-xs sm:text-sm rounded-xl shadow-sm transition"
          >
            தேடு (Search)
          </button>
        </form>

        {searchError && (
          <div className="p-3 bg-red-50 border border-red-200 text-red-800 text-xs rounded-xl flex items-center gap-2">
            <AlertCircle className="w-4 h-4 text-red-600 flex-shrink-0" />
            <span>{searchError}</span>
          </div>
        )}
      </div>

      {/* Records Table View */}
      <div className="bg-white rounded-2xl border border-brand-border shadow-card overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-brand-surface text-brand-text font-bold uppercase border-b border-brand-border">
              <tr>
                <th className="p-3.5">ரசீது எண் (Bill ID)</th>
                <th className="p-3.5">அடகு எண் (Pawn No)</th>
                <th className="p-3.5">வாடிக்கையாளர்</th>
                <th className="p-3.5">ஊர்</th>
                <th className="p-3.5">தேதி</th>
                <th className="p-3.5 text-right">மொத்த எடை</th>
                <th className="p-3.5 text-right">அடகுத் தொகை</th>
                <th className="p-3.5 text-center">நிலை (Status)</th>
                <th className="p-3.5 text-center">செயல்</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-brand-border">
              {loading && bills.length === 0 ? (
                <tr>
                  <td colSpan={9} className="p-8 text-center text-brand-secondary font-medium">
                    <RefreshCw className="w-5 h-5 animate-spin mx-auto mb-2 text-brand-primary" />
                    பதிவுகள் ஏற்றப்படுகின்றன (Loading records)...
                  </td>
                </tr>
              ) : bills.length === 0 ? (
                <tr>
                  <td colSpan={9} className="p-8 text-center text-brand-secondary font-medium">
                    பதிவுகள் எதுவும் கிடைக்கவில்லை (No records found).
                  </td>
                </tr>
              ) : (
                bills.map((b) => (
                  <tr key={b.id} className="hover:bg-brand-surface/40 transition">
                    <td className="p-3.5 font-bold text-brand-text">{b.billId}</td>
                    <td className="p-3.5 font-black text-brand-primary text-sm">
                      {b.pawnNumber}
                    </td>
                    <td className="p-3.5 font-medium text-brand-text">{b.customerName}</td>
                    <td className="p-3.5 text-brand-secondary">{b.village}</td>
                    <td className="p-3.5 text-brand-secondary">{b.pawnDate}</td>
                    <td className="p-3.5 text-right font-medium text-brand-text">
                      {b.grossWeightGrams} g
                    </td>
                    <td className="p-3.5 text-right font-bold text-brand-primary">
                      ₹ {b.pawnAmount?.toLocaleString('en-IN')}
                    </td>
                    <td className="p-3.5 text-center">
                      <div className="flex items-center justify-center gap-1">
                        {b.status === 'ACTIVE' ? (
                          <span className="px-2.5 py-0.5 bg-brand-mint border border-brand-primary/30 text-brand-text text-[10px] font-bold rounded-full">
                            ACTIVE
                          </span>
                        ) : (
                          <span className="px-2.5 py-0.5 bg-red-50 border border-red-200 text-red-700 text-[10px] font-bold rounded-full">
                            VOIDED
                          </span>
                        )}
                        {b.isDuplicate && (
                          <span className="px-2 py-0.5 bg-brand-gold/30 border border-brand-gold text-brand-umber text-[10px] font-bold rounded-full">
                            DUP
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="p-3.5 text-center">
                      <button
                        type="button"
                        onClick={() => onSelectBill(b)}
                        className="px-3 py-1.5 bg-brand-surface hover:bg-brand-border text-brand-primary font-bold rounded-lg border border-brand-border transition inline-flex items-center gap-1.5 text-xs shadow-sm"
                      >
                        <Eye className="w-3.5 h-3.5" />
                        <span>பார்வை (View)</span>
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
