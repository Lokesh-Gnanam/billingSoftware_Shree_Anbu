import React, { useState, useMemo } from 'react';
import { Plus, Trash2, CheckCircle2, AlertCircle, IndianRupee, User, Sparkles, Scale } from 'lucide-react';
import { CreateBillRequest, PawnItemDto, BillResponse } from '../types';
import { WebcamCapture } from './WebcamCapture';
import { api } from '../services/api';

interface BillFormProps {
  onBillCreated: (bill: BillResponse) => void;
}

export const BillForm: React.FC<BillFormProps> = ({ onBillCreated }) => {
  const [customerName, setCustomerName] = useState('');
  const [customerPhone, setCustomerPhone] = useState('');
  const [customerAddress, setCustomerAddress] = useState('');
  const [village, setVillage] = useState('');
  const [pinCode, setPinCode] = useState('');
  const [customerPhoto, setCustomerPhoto] = useState<string>('');

  const [items, setItems] = useState<PawnItemDto[]>([
    {
      itemType: 'GOLD',
      description: 'தங்கச் சங்கிலி (Gold Chain)',
      purity: '22K',
      itemCount: 1,
      grossWeight: 10.0,
      netWeight: 9.8,
    },
  ]);

  const [pawnAmount, setPawnAmount] = useState<number>(35000);
  const [valuation, setValuation] = useState<number>(45000);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  // Dynamic calculations: Total quantity, total gross weight, total net weight
  const totals = useMemo(() => {
    let gross = 0;
    let net = 0;
    let count = 0;
    for (const it of items) {
      gross += Number(it.grossWeight || 0);
      net += Number(it.netWeight || 0);
      count += Number(it.itemCount || 0);
    }
    return {
      grossWeight: Number(gross.toFixed(3)),
      netWeight: Number(net.toFixed(3)),
      itemCount: count,
    };
  }, [items]);

  const addItem = () => {
    setItems([
      ...items,
      {
        itemType: 'GOLD',
        description: '',
        purity: '22K',
        itemCount: 1,
        grossWeight: 0,
        netWeight: 0,
      },
    ]);
  };

  const removeItem = (idx: number) => {
    if (items.length <= 1) return;
    setItems(items.filter((_, i) => i !== idx));
  };

  const updateItem = (index: number, field: keyof PawnItemDto, val: any) => {
    const updated = [...items];
    updated[index] = { ...updated[index], [field]: val };
    setItems(updated);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isSubmitting) return; // Prevent double submission

    setErrorMessage(null);

    // Validation
    if (!customerName.trim()) {
      setErrorMessage('வாடிக்கையாளர் பெயர் உள்ளிடவும் (Customer Name is required).');
      return;
    }
    if (!customerAddress.trim()) {
      setErrorMessage('முழு முகவரி உள்ளிடவும் (Full Address is required).');
      return;
    }
    if (!village.trim()) {
      setErrorMessage('ஊர் / கிராமம் உள்ளிடவும் (Village/Town is required).');
      return;
    }
    if (!pinCode.trim()) {
      setErrorMessage('அஞ்சல் குறியீடு உள்ளிடவும் (PIN code is required).');
      return;
    }

    if (items.length === 0) {
      setErrorMessage('குறைந்தது ஒரு அடகு பொருள் சேர்க்கப்பட வேண்டும் (At least 1 item required).');
      return;
    }

    for (let i = 0; i < items.length; i++) {
      const it = items[i];
      if (!it.description.trim()) {
        setErrorMessage(`பொருள் #${i + 1} விவரம் உள்ளிடவும் (Item description required).`);
        return;
      }
      if (it.itemCount <= 0) {
        setErrorMessage(`பொருள் #${i + 1} எண்ணிக்கை 1 அல்லது அதற்கு மேல் இருக்க வேண்டும்.`);
        return;
      }
      if (it.grossWeight <= 0) {
        setErrorMessage(`பொருள் #${i + 1} மொத்த எடை சரியாக உள்ளிடவும்.`);
        return;
      }
      if (it.netWeight <= 0) {
        setErrorMessage(`பொருள் #${i + 1} நிகர எடை சரியாக உள்ளிடவும்.`);
        return;
      }
      if (it.netWeight > it.grossWeight) {
        setErrorMessage(`பொருள் #${i + 1} நிகர எடை மொத்த எடையை விட அதிகமாக இருக்க முடியாது.`);
        return;
      }
    }

    if (pawnAmount <= 0) {
      setErrorMessage('அடகுத் தொகை பூஜ்ஜியத்திற்கு மேல் இருக்க வேண்டும் (Pawn Amount must be > 0).');
      return;
    }
    if (valuation <= 0) {
      setErrorMessage('மதிப்பீடு தொகை பூஜ்ஜியத்திற்கு மேல் இருக்க வேண்டும் (Valuation must be > 0).');
      return;
    }

    setIsSubmitting(true);
    try {
      const payload: CreateBillRequest = {
        customerName: customerName.trim(),
        customerPhone: customerPhone.trim() || undefined,
        customerAddress: customerAddress.trim(),
        village: village.trim(),
        pinCode: pinCode.trim(),
        customerPhotoData: customerPhoto || undefined,
        pawnAmount: Number(pawnAmount),
        valuation: Number(valuation),
        items: items.map((it) => ({
          ...it,
          grossWeight: Number(it.grossWeight),
          netWeight: Number(it.netWeight),
          itemCount: Number(it.itemCount),
        })),
      };

      const createdBill = await api.createBill(payload);
      onBillCreated(createdBill);

      // Reset form on success
      setCustomerName('');
      setCustomerPhone('');
      setCustomerAddress('');
      setVillage('');
      setPinCode('');
      setCustomerPhoto('');
      setItems([
        {
          itemType: 'GOLD',
          description: '',
          purity: '22K',
          itemCount: 1,
          grossWeight: 0,
          netWeight: 0,
        },
      ]);
    } catch (err: any) {
      setErrorMessage(err.message || 'ரசீது உருவாக்குவதில் பிழை ஏற்பட்டது (Failed to generate bill).');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="max-w-5xl mx-auto space-y-6">
      {/* Header Banner */}
      <div className="bg-gradient-to-r from-brand-mint/45 via-brand-surface to-brand-gold/15 border border-brand-border p-5 rounded-2xl shadow-card flex items-center justify-between">
        <div>
          <h2 className="font-title text-xl sm:text-2xl font-bold text-brand-text flex items-center gap-2">
            <Sparkles className="w-6 h-6 text-brand-primary" />
            <span>புதிய அடகு ரசீது (New Pawn Bill)</span>
          </h2>
          <p className="text-xs text-brand-secondary mt-1">
            அடகு எண் & தினசரி ரசீது எண் தானாக உருவாக்கப்பட்டு சேமிக்கப்படும் (Atomic Transaction Engine)
          </p>
        </div>
      </div>

      {errorMessage && (
        <div className="p-4 bg-red-50 border border-red-200 text-red-800 text-xs sm:text-sm rounded-xl flex items-center gap-3 shadow-sm">
          <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0" />
          <span className="font-semibold">{errorMessage}</span>
        </div>
      )}

      {/* SECTION A: Customer Details & Photograph */}
      <div className="bg-white border border-brand-border p-6 rounded-2xl shadow-card">
        <div className="flex items-center gap-2 pb-4 mb-4 border-b border-brand-border">
          <User className="w-5 h-5 text-brand-primary" />
          <h3 className="font-title text-sm font-bold text-brand-text uppercase tracking-wider">
            பிரிவு 1: வாடிக்கையாளர் விவரங்கள் (Section A: Customer Details)
          </h3>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Customer Input Fields */}
          <div className="lg:col-span-2 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold text-brand-text mb-1">
                  வாடிக்கையாளர் பெயர் (Customer Name) <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                  placeholder="எ.கா: சுந்தரம்"
                  className="w-full px-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-brand-text mb-1">
                  அலைபேசி எண் (Phone Number)
                </label>
                <input
                  type="tel"
                  value={customerPhone}
                  onChange={(e) => setCustomerPhone(e.target.value)}
                  placeholder="எ.கா: 9876543210"
                  className="w-full px-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-bold text-brand-text mb-1">
                முழு முகவரி (Full Address) <span className="text-red-500">*</span>
              </label>
              <input
                type="text"
                required
                value={customerAddress}
                onChange={(e) => setCustomerAddress(e.target.value)}
                placeholder="கதவு எண், தெரு பெயர், பகுதி"
                className="w-full px-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold text-brand-text mb-1">
                  ஊர் / கிராமம் (Village / Town) <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={village}
                  onChange={(e) => setVillage(e.target.value)}
                  placeholder="எ.கா: வாணியம்பாடி"
                  className="w-full px-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
                />
              </div>

              <div>
                <label className="block text-xs font-bold text-brand-text mb-1">
                  அஞ்சல் குறியீடு (PIN Code) <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  maxLength={6}
                  value={pinCode}
                  onChange={(e) => setPinCode(e.target.value)}
                  placeholder="635751"
                  className="w-full px-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-xs sm:text-sm text-brand-text placeholder-brand-secondary/60 focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
                />
              </div>
            </div>
          </div>

          {/* Customer Photograph Component */}
          <div className="lg:col-span-1 flex justify-center">
            <WebcamCapture
              onPhotoCaptured={setCustomerPhoto}
              initialPhoto={customerPhoto}
            />
          </div>
        </div>
      </div>

      {/* SECTION B: Pledged Item Details */}
      <div className="bg-white border border-brand-border p-6 rounded-2xl shadow-card space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 border-b border-brand-border gap-2">
          <div className="flex items-center gap-2">
            <Scale className="w-5 h-5 text-brand-primary" />
            <h3 className="font-title text-sm font-bold text-brand-text uppercase tracking-wider">
              பிரிவு 2: அடகு பொருட்கள் விவரம் (Section B: Pledged Items)
            </h3>
          </div>
          <button
            type="button"
            onClick={addItem}
            className="flex items-center gap-1.5 px-3.5 py-1.5 bg-brand-surface hover:bg-brand-border text-brand-primary font-bold text-xs rounded-xl border border-brand-border transition shadow-sm"
          >
            <Plus className="w-4 h-4" />
            <span>பொருள் சேர் (Add Item)</span>
          </button>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="bg-brand-surface text-brand-text font-bold uppercase border-b border-brand-border">
                <th className="p-3 w-28">வகை (Type)</th>
                <th className="p-3">பொருள் விவரம் (Description) *</th>
                <th className="p-3 w-24">தரம் (Purity)</th>
                <th className="p-3 w-20">எண்ணிக்கை</th>
                <th className="p-3 w-28">மொத்த எடை (g) *</th>
                <th className="p-3 w-28">நிகர எடை (g) *</th>
                <th className="p-3 w-12 text-center">நீக்கு</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-brand-border">
              {items.map((it, idx) => (
                <tr key={idx} className="hover:bg-brand-surface/40 transition">
                  <td className="p-2">
                    <select
                      value={it.itemType}
                      onChange={(e) => updateItem(idx, 'itemType', e.target.value)}
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs font-semibold focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    >
                      <option value="GOLD">தங்கம் (GOLD)</option>
                      <option value="SILVER">வெள்ளி (SILVER)</option>
                    </select>
                  </td>
                  <td className="p-2">
                    <input
                      type="text"
                      required
                      value={it.description}
                      onChange={(e) => updateItem(idx, 'description', e.target.value)}
                      placeholder="எ.கா: தோடு 1 ஜோடி"
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs focus:bg-white focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    />
                  </td>
                  <td className="p-2">
                    <input
                      type="text"
                      value={it.purity}
                      onChange={(e) => updateItem(idx, 'purity', e.target.value)}
                      placeholder="22K"
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs focus:bg-white focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    />
                  </td>
                  <td className="p-2">
                    <input
                      type="number"
                      min={1}
                      required
                      value={it.itemCount}
                      onChange={(e) => updateItem(idx, 'itemCount', parseInt(e.target.value) || 1)}
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs text-right font-semibold focus:bg-white focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    />
                  </td>
                  <td className="p-2">
                    <input
                      type="number"
                      step="0.001"
                      min={0.001}
                      required
                      value={it.grossWeight}
                      onChange={(e) => updateItem(idx, 'grossWeight', parseFloat(e.target.value) || 0)}
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs text-right font-semibold focus:bg-white focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    />
                  </td>
                  <td className="p-2">
                    <input
                      type="number"
                      step="0.001"
                      min={0.001}
                      required
                      value={it.netWeight}
                      onChange={(e) => updateItem(idx, 'netWeight', parseFloat(e.target.value) || 0)}
                      className="w-full px-2.5 py-2 bg-brand-surface border border-brand-border rounded-lg text-brand-text text-xs text-right font-semibold focus:bg-white focus:outline-none focus:ring-1 focus:ring-brand-primary"
                    />
                  </td>
                  <td className="p-2 text-center">
                    <button
                      type="button"
                      disabled={items.length <= 1}
                      onClick={() => removeItem(idx)}
                      className="text-brand-secondary hover:text-red-600 disabled:opacity-20 transition p-1"
                      title="பொருளை நீக்கு"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
            {/* Auto-Calculated Totals */}
            <tfoot className="bg-brand-surface font-bold text-brand-text border-t-2 border-brand-border">
              <tr>
                <td colSpan={3} className="p-3 text-right">
                  மொத்த எடை & எண்ணிக்கை (Totals):
                </td>
                <td className="p-3 text-right">{totals.itemCount}</td>
                <td className="p-3 text-right">{totals.grossWeight.toFixed(3)} g</td>
                <td className="p-3 text-right">{totals.netWeight.toFixed(3)} g</td>
                <td></td>
              </tr>
            </tfoot>
          </table>
        </div>
      </div>

      {/* SECTION C: Financial Details */}
      <div className="bg-white border border-brand-border p-6 rounded-2xl shadow-card space-y-4">
        <div className="flex items-center gap-2 pb-3 border-b border-brand-border">
          <IndianRupee className="w-5 h-5 text-brand-primary" />
          <h3 className="font-title text-sm font-bold text-brand-text uppercase tracking-wider">
            பிரிவு 3: மதிப்பீடு & அடகுத் தொகை (Section C: Financials)
          </h3>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div>
            <label className="block text-xs font-bold text-brand-text mb-1">
              பொருட்களின் மதிப்பீடு (Valuation Rs.) <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-brand-secondary font-bold">
                ₹
              </span>
              <input
                type="number"
                step="0.01"
                min={1}
                required
                value={valuation}
                onChange={(e) => setValuation(parseFloat(e.target.value) || 0)}
                className="w-full pl-9 pr-3.5 py-2.5 bg-brand-surface border border-brand-border rounded-xl text-sm font-bold text-brand-text focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/30 focus:border-brand-primary transition"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-bold text-brand-text mb-1">
              வழங்கப்படும் அடகுத் தொகை (Pawn Amount Rs.) <span className="text-red-500">*</span>
            </label>
            <div className="relative">
              <span className="absolute inset-y-0 left-0 pl-3.5 flex items-center text-brand-primary font-bold">
                ₹
              </span>
              <input
                type="number"
                step="0.01"
                min={1}
                required
                value={pawnAmount}
                onChange={(e) => setPawnAmount(parseFloat(e.target.value) || 0)}
                className="w-full pl-9 pr-3.5 py-2.5 bg-brand-surface border-2 border-brand-primary rounded-xl text-base font-extrabold text-brand-primary focus:bg-white focus:outline-none focus:ring-2 focus:ring-brand-primary/40 transition"
              />
            </div>
          </div>
        </div>

        <div className="p-3 bg-brand-mint/45 border border-brand-primary/25 rounded-xl text-xs flex items-center gap-2 text-brand-text">
          <CheckCircle2 className="w-4 h-4 text-brand-primary flex-shrink-0" />
          <span>
            அடகுத் தொகை தமிழில் தானாக கணக்கிடப்பட்டு ரசீதில் பதிவு செய்யப்படும் (Pawn amount in Tamil words recorded on bill).
          </span>
        </div>
      </div>

      {/* SECTION D: Generate Bill Submit Action */}
      <div className="flex justify-end pt-2">
        <button
          type="submit"
          disabled={isSubmitting}
          className="flex items-center gap-2.5 px-8 py-3.5 bg-brand-primary hover:bg-brand-primary-hover text-white font-bold text-sm sm:text-base rounded-xl shadow-soft hover:shadow-lg transition-all disabled:opacity-50"
        >
          {isSubmitting ? (
            <span>ரசீது உருவாக்குகிறது (Generating Bill)...</span>
          ) : (
            <>
              <CheckCircle2 className="w-5 h-5 text-brand-gold" />
              <span>ரசீது உருவாக்கு (Generate Pawn Bill)</span>
            </>
          )}
        </button>
      </div>
    </form>
  );
};
