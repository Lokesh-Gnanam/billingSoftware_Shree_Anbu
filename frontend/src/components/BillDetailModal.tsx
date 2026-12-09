import React, { useState, useEffect } from 'react';
import { X, Printer, Copy, AlertOctagon, CheckCircle2, User, Image as ImageIcon } from 'lucide-react';
import { BillResponse } from '../types';
import { api } from '../services/api';
import sajLogo from '../assets/saj-logo.png';

interface BillDetailModalProps {
  bill: BillResponse;
  onClose: () => void;
  onBillUpdated?: (updated: BillResponse) => void;
}

export const BillDetailModal: React.FC<BillDetailModalProps> = ({
  bill: initialBill,
  onClose,
  onBillUpdated,
}) => {
  const [bill, setBill] = useState<BillResponse>(initialBill);
  const [reprinting, setReprinting] = useState(false);
  const [voiding, setVoiding] = useState(false);
  const [voidReason, setVoidReason] = useState('');
  const [showVoidDialog, setShowVoidDialog] = useState(false);
  const [photoError, setPhotoError] = useState(false);
  const [logoError, setLogoError] = useState(false);

  // Determine photo URL
  const photoSrc = React.useMemo(() => {
    if (photoError) return null;
    if (bill.customerPhotoPath && bill.customerPhotoPath.startsWith('data:image')) {
      return bill.customerPhotoPath;
    }
    if (bill.customerId) {
      return api.getCustomerPhotoUrl(bill.customerId);
    }
    return null;
  }, [bill, photoError]);

  const handlePrint = () => {
    const printArea = document.getElementById('printable-bill-area');
    if (printArea) {
      const images = printArea.querySelectorAll('img');
      const promises: Promise<void>[] = [];
      images.forEach((img) => {
        if (!img.complete) {
          promises.push(
            new Promise((resolve) => {
              img.onload = () => resolve();
              img.onerror = () => resolve();
            })
          );
        }
      });

      if (promises.length > 0) {
        Promise.all(promises).then(() => {
          setTimeout(() => window.print(), 100);
        });
        return;
      }
    }
    window.print();
  };

  const handleReprint = async () => {
    setReprinting(true);
    try {
      const updated = await api.reprintBill(bill.billId);
      setBill(updated);
      if (onBillUpdated) onBillUpdated(updated);
      setTimeout(() => handlePrint(), 200);
    } catch (err: any) {
      alert('Reprint failed: ' + err.message);
    } finally {
      setReprinting(false);
    }
  };

  const handleVoid = async () => {
    if (!voidReason.trim()) {
      alert('ரத்து செய்வதற்கான காரணத்தை உள்ளிடவும் (Please provide a reason to void)');
      return;
    }
    setVoiding(true);
    try {
      const updated = await api.voidBill(bill.billId, voidReason.trim());
      setBill(updated);
      if (onBillUpdated) onBillUpdated(updated);
      setShowVoidDialog(false);
    } catch (err: any) {
      alert('Void failed: ' + err.message);
    } finally {
      setVoiding(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-3 sm:p-5 overflow-y-auto print:static print:inset-auto print:bg-white print:backdrop-blur-none print:p-0 print:block print:overflow-visible">
      <div className="bg-white border border-brand-border rounded-2xl w-full max-w-4xl max-h-[94vh] flex flex-col shadow-2xl overflow-hidden print:max-w-none print:max-h-none print:border-0 print:rounded-none print:shadow-none print:overflow-visible print:block">
        {/* Modal Action Header (Excluded from Print) */}
        <div className="px-6 py-4 border-b border-brand-border flex items-center justify-between bg-white no-print">
          <div className="flex items-center gap-3">
            <h3 className="font-title text-base font-bold text-brand-text">
              ரசீது முன்னோட்டம் (Pawn Bill Preview)
            </h3>
            {bill.isDuplicate && (
              <span className="px-2.5 py-0.5 bg-red-100 border border-red-300 text-red-800 text-xs font-bold rounded-full">
                மறுபிரதி (DUPLICATE)
              </span>
            )}
            {bill.status === 'VOIDED' && (
              <span className="px-2.5 py-0.5 bg-gray-100 border border-gray-300 text-gray-700 text-xs font-bold rounded-full">
                ரத்து செய்யப்பட்டது (VOIDED)
              </span>
            )}
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={handlePrint}
              className="flex items-center gap-1.5 px-4 py-2 bg-brand-primary hover:bg-brand-primary-hover text-white font-bold text-xs rounded-xl shadow-sm transition"
            >
              <Printer className="w-4 h-4 text-brand-gold" />
              <span>அச்சிடு (Print A4)</span>
            </button>

            <button
              type="button"
              onClick={handleReprint}
              disabled={reprinting}
              className="flex items-center gap-1.5 px-3.5 py-2 bg-brand-surface hover:bg-brand-border text-brand-primary font-bold text-xs rounded-xl border border-brand-border transition shadow-sm"
            >
              <Copy className="w-4 h-4" />
              <span>{reprinting ? 'மறுபிரதி...' : 'மறுபிரதி அச்சிடு (Reprint Duplicate)'}</span>
            </button>

            {bill.status !== 'VOIDED' && (
              <button
                type="button"
                onClick={() => setShowVoidDialog(true)}
                className="flex items-center gap-1 px-3 py-2 bg-red-50 hover:bg-red-100 text-red-700 text-xs font-semibold rounded-xl border border-red-200 transition"
              >
                <AlertOctagon className="w-3.5 h-3.5" />
                <span>ரத்து செய் (Void)</span>
              </button>
            )}

            <button
              type="button"
              onClick={onClose}
              className="p-1.5 text-brand-secondary hover:text-brand-text rounded-xl transition hover:bg-brand-surface"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Void confirmation popover (No-print) */}
        {showVoidDialog && (
          <div className="p-4 bg-red-50 border-b border-red-200 flex items-center gap-3 no-print">
            <input
              type="text"
              value={voidReason}
              onChange={(e) => setVoidReason(e.target.value)}
              placeholder="ரத்து செய்வதற்கான காரணம் (Reason for voiding)..."
              className="flex-1 px-3.5 py-2 bg-white border border-red-300 rounded-xl text-xs text-red-950 focus:outline-none focus:ring-1 focus:ring-red-500"
            />
            <button
              onClick={handleVoid}
              disabled={voiding}
              className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white font-bold text-xs rounded-xl transition"
            >
              உறுதி செய் (Confirm Void)
            </button>
            <button
              onClick={() => setShowVoidDialog(false)}
              className="px-3.5 py-2 bg-white text-gray-700 text-xs font-medium rounded-xl border border-gray-300 transition"
            >
              ரத்து (Cancel)
            </button>
          </div>
        )}

        {/* Printable Bill Paper View (A4 dimensions, pure white, crisp typography) */}
        <div
          id="printable-bill-area"
          className="p-8 sm:p-10 overflow-y-auto bg-white text-slate-900 space-y-6 print:p-0 print:space-y-4 print:text-black print:overflow-visible font-body"
        >
          {/* Business Header with Official Logo & Bilingual Titles */}
          <div className="text-center border-b-2 border-slate-900 pb-4 relative avoid-break">
            <div className="flex flex-col items-center justify-center gap-2">
              <div className="h-16 sm:h-20 w-auto max-w-[300px] flex items-center justify-center overflow-hidden flex-shrink-0">
                {!logoError ? (
                  <img
                    src={sajLogo}
                    alt="Sree Anbu Jewellers Logo"
                    className="h-full w-auto max-h-20 object-contain"
                    onError={() => setLogoError(true)}
                  />
                ) : (
                  <div className="w-16 h-12 rounded-lg bg-brand-indigo text-white flex items-center justify-center font-title font-bold text-sm">
                    SAJ
                  </div>
                )}
              </div>
              <div className="text-center">
                <h1 className="font-title text-xl sm:text-2xl font-bold text-slate-950 tracking-tight">
                  ஸ்ரீ அன்பு ஜூவல்லர்ஸ் & பைனான்ஸ்
                </h1>
                <p className="font-title text-xs font-extrabold text-slate-800 uppercase tracking-widest mt-0.5">
                  SREE ANBU JEWELLERS & FINANCE • GOVT APPROVED PAWN BROKERS
                </p>
                <p className="font-title text-[11px] text-slate-600 font-medium mt-0.5">
                  அடகு ரசீது / PAWN BILL
                </p>
              </div>
            </div>

            {/* DUPLICATE Watermark Badge */}
            {bill.isDuplicate && (
              <div className="inline-block mt-2 px-3 py-1 bg-red-600 text-white text-xs font-black rounded tracking-widest uppercase">
                மறுபிரதி / DUPLICATE
              </div>
            )}
          </div>

          {/* Bill Meta & Customer Info Section with REQUIRED Customer Photograph */}
          <div className="grid grid-cols-12 gap-4 text-xs border border-slate-300 rounded-xl p-4 avoid-break bg-white">
            {/* Left: Bill Identification */}
            <div className="col-span-5 space-y-2 border-r border-slate-200 pr-3">
              <div>
                <span className="font-semibold text-slate-600">ரசீது எண் (Bill ID): </span>
                <span className="font-extrabold text-sm text-slate-950">{bill.billId}</span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">அடகு எண் (Pawn No): </span>
                <span className="font-black text-base text-brand-indigo print:text-black block mt-0.5">
                  {bill.pawnNumber}
                </span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">அடகு தேதி (Pawn Date): </span>
                <span className="font-bold text-slate-900">{bill.pawnDate}</span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">நிலை (Status): </span>
                <span className="font-bold uppercase text-slate-800">{bill.status}</span>
              </div>
            </div>

            {/* Center: Customer Details */}
            <div className="col-span-4 space-y-1.5 pl-2">
              <div>
                <span className="font-semibold text-slate-600 block text-[11px]">
                  வாடிக்கையாளர் பெயர் (Customer Name):
                </span>
                <span className="font-bold text-slate-950 text-sm">{bill.customerName}</span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">அலைபேசி: </span>
                <span className="font-medium text-slate-800">{bill.customerPhone || '-'}</span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">ஊர் & பின்கோடு: </span>
                <span className="font-medium text-slate-800">
                  {bill.village} - {bill.pinCode}
                </span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">முழு முகவரி: </span>
                <span className="font-medium text-slate-800 block text-[11px] leading-tight">
                  {bill.customerAddress}
                </span>
              </div>
            </div>

            {/* Right: Mandatory Customer Photograph Box */}
            <div className="col-span-3 flex flex-col items-center justify-center pl-2">
              <div className="w-[110px] h-[130px] rounded-lg border-2 border-slate-400 bg-slate-50 overflow-hidden flex items-center justify-center shadow-sm relative">
                {photoSrc ? (
                  <img
                    src={photoSrc}
                    alt={bill.customerName}
                    className="w-full h-full object-cover"
                    onError={() => setPhotoError(true)}
                  />
                ) : (
                  <div className="flex flex-col items-center justify-center p-2 text-center text-slate-400">
                    <User className="w-8 h-8 mb-1 text-slate-400" />
                    <span className="text-[10px] font-medium leading-tight">
                      புகைப்படம் இல்லை
                      <br />
                      (No Photo)
                    </span>
                  </div>
                )}
              </div>
              <span className="text-[10px] text-slate-500 font-semibold mt-1">
                வாடிக்கையாளர் படம்
              </span>
            </div>
          </div>

          {/* Pledged Items Table */}
          <div className="avoid-break">
            <table className="w-full text-left text-xs border-collapse border border-slate-300">
              <thead>
                <tr className="bg-slate-100 border-b border-slate-300 text-slate-900 font-bold uppercase">
                  <th className="p-2.5 w-10 text-center border-r border-slate-300">#</th>
                  <th className="p-2.5 border-r border-slate-300">வகை (Type)</th>
                  <th className="p-2.5 border-r border-slate-300">பொருள் விவரம் (Description)</th>
                  <th className="p-2.5 border-r border-slate-300 text-center">தரம்</th>
                  <th className="p-2.5 border-r border-slate-300 text-right">எண்ணிக்கை</th>
                  <th className="p-2.5 border-r border-slate-300 text-right">மொத்த எடை (Gross)</th>
                  <th className="p-2.5 text-right">நிகர எடை (Net)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200">
                {bill.items?.map((it, idx) => (
                  <tr key={idx} className="avoid-break">
                    <td className="p-2 text-center font-medium border-r border-slate-300">
                      {idx + 1}
                    </td>
                    <td className="p-2 font-bold border-r border-slate-300">{it.itemType}</td>
                    <td className="p-2 border-r border-slate-300 font-medium">{it.description}</td>
                    <td className="p-2 text-center border-r border-slate-300">{it.purity || '-'}</td>
                    <td className="p-2 text-right border-r border-slate-300">{it.itemCount}</td>
                    <td className="p-2 text-right border-r border-slate-300 font-semibold">
                      {it.grossWeight} g
                    </td>
                    <td className="p-2 text-right font-semibold">{it.netWeight} g</td>
                  </tr>
                ))}
              </tbody>
              <tfoot className="bg-slate-50 font-black border-t-2 border-slate-400">
                <tr>
                  <td colSpan={4} className="p-2.5 text-right border-r border-slate-300">
                    மொத்தம் (TOTAL):
                  </td>
                  <td className="p-2.5 text-right border-r border-slate-300 font-black">
                    {bill.totalItemCount}
                  </td>
                  <td className="p-2.5 text-right border-r border-slate-300 font-black">
                    {bill.grossWeightGrams} g
                  </td>
                  <td className="p-2.5 text-right font-black">
                    {bill.netWeightGrams} g
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>

          {/* Financials & Tamil Words Card */}
          <div className="border border-slate-300 rounded-xl p-4 space-y-3 avoid-break bg-slate-50/60 text-xs">
            <div className="flex justify-between items-center pb-2 border-b border-slate-200">
              <div>
                <span className="font-semibold text-slate-600">பொருட்களின் மதிப்பீடு (Valuation): </span>
                <span className="font-extrabold text-sm text-slate-900">
                  ₹ {bill.valuation?.toLocaleString('en-IN')}
                </span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">வழங்கப்பட்ட அடகுத் தொகை: </span>
                <span className="font-black text-base text-brand-indigo print:text-black">
                  ₹ {bill.pawnAmount?.toLocaleString('en-IN')}
                </span>
              </div>
            </div>

            <div>
              <span className="font-bold text-slate-700">தொகை தமிழில் (Pawn Amount in Words): </span>
              <span className="font-extrabold text-slate-950 text-xs sm:text-sm block sm:inline mt-0.5 sm:mt-0">
                {bill.pawnAmountWordsTamil}
              </span>
            </div>
          </div>

          {/* Strict Rule Notice: Strictly NO signature lines or fingerprint boxes */}
          <div className="text-center text-[10px] text-slate-500 pt-3 border-t border-slate-200 avoid-break leading-tight">
            இது கணினி மூலம் உருவாக்கப்பட்ட அதிகாரப்பூர்வ அடகு ரசீது ஆகும். கையொப்பம் தேவையில்லை.
            <br />
            (Official computer-generated pawn transaction receipt • Sree Anbu Jewellers & Finance)
          </div>
        </div>
      </div>
    </div>
  );
};
