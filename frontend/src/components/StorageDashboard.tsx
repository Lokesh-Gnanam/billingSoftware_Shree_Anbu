import React, { useState, useEffect } from 'react';
import {
  HardDrive,
  Database,
  Camera,
  FileText,
  Archive,
  AlertTriangle,
  CheckCircle2,
  XCircle,
  RefreshCw,
  Usb,
  ShieldCheck,
  Disc,
} from 'lucide-react';
import { StorageDashboardResponse, BackupResponse } from '../types';
import { api } from '../services/api';

export const StorageDashboard: React.FC = () => {
  const [dashboard, setDashboard] = useState<StorageDashboardResponse | null>(null);
  const [drives, setDrives] = useState<string[]>([]);
  const [selectedUsb, setSelectedUsb] = useState<string>('');
  const [loading, setLoading] = useState(false);
  const [backingUp, setBackingUp] = useState(false);
  const [backupResult, setBackupResult] = useState<BackupResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [dash, drv] = await Promise.all([
        api.getStorageDashboard(),
        api.getRemovableDrives(),
      ]);
      setDashboard(dash);
      setDrives(drv);
      if (drv.length > 0 && !selectedUsb) {
        setSelectedUsb(drv[0]);
      }
    } catch (err: any) {
      setError('சேமிப்பு விவரங்களைப் பெறுவதில் பிழை: ' + (err.message || 'Error fetching storage details'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleRunBackup = async () => {
    setBackingUp(true);
    setBackupResult(null);
    setError(null);
    try {
      const res = await api.runBackup(selectedUsb);
      setBackupResult(res);
      await loadData();
    } catch (err: any) {
      setError('காப்புநகல் எடுப்பதில் பிழை: ' + (err.message || 'Backup failed'));
    } finally {
      setBackingUp(false);
    }
  };

  const formatBytes = (bytes: number): string => {
    if (!bytes || bytes === 0) return '0 B';
    const k = 1024;
    const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      {/* Title Header */}
      <div className="bg-gradient-to-r from-brand-mint/45 via-brand-surface to-brand-gold/15 border border-brand-border p-5 rounded-2xl shadow-card flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="font-title text-xl sm:text-2xl font-bold text-brand-text flex items-center gap-2">
            <HardDrive className="w-6 h-6 text-brand-primary" />
            <span>சேமிப்பு & காப்புநகல் மேலாண்மை (Storage & Backup Dashboard)</span>
          </h2>
          <p className="text-xs text-brand-secondary mt-1">
            SQLite தரவுத்தளம், வாடிக்கையாளர் புகைப்படங்கள் & வெளிப்புற USB காப்புநகல் கண்காணிப்பு
          </p>
        </div>

        <button
          type="button"
          onClick={loadData}
          className="flex items-center gap-1.5 px-3.5 py-2 bg-white hover:bg-brand-border text-brand-primary font-bold text-xs rounded-xl border border-brand-border transition shadow-sm"
        >
          <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
          <span>புதுப்பி (Refresh)</span>
        </button>
      </div>

      {error && (
        <div className="p-4 bg-red-50 border border-red-200 text-red-800 text-xs sm:text-sm rounded-xl flex items-center gap-3">
          <AlertTriangle className="w-5 h-5 text-red-600 flex-shrink-0" />
          <span className="font-semibold">{error}</span>
        </div>
      )}

      {/* Low Disk Space Alert Banner */}
      {dashboard?.lowDiskSpaceWarning && (
        <div className="p-4 bg-amber-50 border-2 border-amber-400 rounded-xl text-amber-900 text-xs sm:text-sm flex items-center gap-3 shadow-sm">
          <AlertTriangle className="w-6 h-6 text-amber-600 flex-shrink-0 animate-bounce" />
          <div>
            <div className="font-bold text-sm">எச்சரிக்கை: கணினியில் சேமிப்பு இடம் குறைவாக உள்ளது!</div>
            <div className="text-xs text-amber-800 mt-0.5">{dashboard.warningMessage}</div>
          </div>
        </div>
      )}

      {/* Storage Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Database */}
        <div className="bg-white p-5 rounded-2xl border border-brand-border shadow-card flex items-center gap-4">
          <div className="p-3 rounded-xl bg-brand-surface border border-brand-border text-brand-primary">
            <Database className="w-6 h-6" />
          </div>
          <div>
            <div className="text-xs font-bold text-brand-secondary">SQLite தரவுத்தளம்</div>
            <div className="text-lg font-black text-brand-text">
              {formatBytes(dashboard?.databaseSizeBytes || 0)}
            </div>
            <div className="text-[10px] text-brand-secondary">saj_billing.db (WAL)</div>
          </div>
        </div>

        {/* Photos */}
        <div className="bg-white p-5 rounded-2xl border border-brand-border shadow-card flex items-center gap-4">
          <div className="p-3 rounded-xl bg-brand-mint/50 border border-brand-primary/20 text-brand-indigo">
            <Camera className="w-6 h-6" />
          </div>
          <div>
            <div className="text-xs font-bold text-brand-secondary">வாடிக்கையாளர் படம்</div>
            <div className="text-lg font-black text-brand-text">
              {formatBytes(dashboard?.customerPhotosSizeBytes || 0)}
            </div>
            <div className="text-[10px] text-brand-secondary">~300-500 KB / புகைப்படம்</div>
          </div>
        </div>

        {/* Generated Bills */}
        <div className="bg-white p-5 rounded-2xl border border-brand-border shadow-card flex items-center gap-4">
          <div className="p-3 rounded-xl bg-brand-gold/25 border border-brand-gold/50 text-brand-umber">
            <FileText className="w-6 h-6" />
          </div>
          <div>
            <div className="text-xs font-bold text-brand-secondary">ரசீது ஆவணங்கள்</div>
            <div className="text-lg font-black text-brand-text">
              {formatBytes(dashboard?.generatedPdfsSizeBytes || 0)}
            </div>
            <div className="text-[10px] text-brand-secondary">PDF / HTML காப்பகம்</div>
          </div>
        </div>

        {/* Backups */}
        <div className="bg-white p-5 rounded-2xl border border-brand-border shadow-card flex items-center gap-4">
          <div className="p-3 rounded-xl bg-brand-surface border border-brand-border text-brand-primary">
            <Archive className="w-6 h-6" />
          </div>
          <div>
            <div className="text-xs font-bold text-brand-secondary">காப்புநகல் சேமிப்பு</div>
            <div className="text-lg font-black text-brand-text">
              {formatBytes(dashboard?.backupsSizeBytes || 0)}
            </div>
            <div className="text-[10px] text-brand-secondary">SHA-256 சரிபார்க்கப்பட்டது</div>
          </div>
        </div>
      </div>

      {/* Disk Space Usage Bar */}
      <div className="bg-white p-6 rounded-2xl border border-brand-border shadow-card space-y-3">
        <h3 className="font-title text-xs font-bold text-brand-text uppercase tracking-wider flex items-center gap-2">
          <HardDrive className="w-4 h-4 text-brand-primary" />
          <span>கணினி வட்டு இடம் (Disk Space Status)</span>
        </h3>

        <div className="space-y-2">
          <div className="flex justify-between text-xs text-brand-secondary">
            <span>
              பயன்பாட்டில் உள்ள செயலி சேமிப்பு: <strong>{formatBytes(dashboard?.totalApplicationStorageBytes || 0)}</strong>
            </span>
            <span>
              கிடைக்கும் இடம்: <strong>{formatBytes(dashboard?.availableDiskSpaceBytes || 0)}</strong> / {formatBytes(dashboard?.totalDiskSpaceBytes || 0)}
            </span>
          </div>

          <div className="w-full bg-brand-surface h-3 rounded-full overflow-hidden border border-brand-border">
            <div
              className={`h-full transition-all ${
                dashboard?.lowDiskSpaceWarning ? 'bg-red-500' : 'bg-brand-primary'
              }`}
              style={{
                width: `${Math.min(
                  100,
                  (((dashboard?.totalDiskSpaceBytes || 1) - (dashboard?.availableDiskSpaceBytes || 0)) /
                    (dashboard?.totalDiskSpaceBytes || 1)) *
                    100
                )}%`,
              }}
            />
          </div>
        </div>
      </div>

      {/* Dual Backup Panel: Local Computer + External USB Drive */}
      <div className="bg-white p-6 rounded-2xl border border-brand-border shadow-card space-y-5">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between pb-3 border-b border-brand-border gap-3">
          <div>
            <h3 className="font-title text-base font-bold text-brand-text flex items-center gap-2">
              <ShieldCheck className="w-5 h-5 text-brand-primary" />
              <span>காப்புநகல் எடு (Execute Backup: Local Computer & USB)</span>
            </h3>
            <p className="text-xs text-brand-secondary mt-0.5">
              SQLite Online Snapshot + SHA-256 சரிபார்ப்பு + 12 மாத பராமரிப்பு நகல்
            </p>
          </div>

          <button
            type="button"
            onClick={handleRunBackup}
            disabled={backingUp}
            className="flex items-center justify-center gap-2 px-6 py-2.5 bg-brand-primary hover:bg-brand-primary-hover text-white font-bold text-xs sm:text-sm rounded-xl shadow-sm transition disabled:opacity-50"
          >
            <Archive className="w-4 h-4 text-brand-gold" />
            <span>{backingUp ? 'காப்புநகல் எடுக்கப்படுகிறது...' : 'காப்புநகல் எடு (Run Backup)'}</span>
          </button>
        </div>

        {/* USB Target Selection */}
        <div className="p-4 bg-brand-surface rounded-xl border border-brand-border space-y-2">
          <label className="block text-xs font-bold text-brand-text flex items-center gap-1.5">
            <Usb className="w-4 h-4 text-brand-primary" />
            <span>வெளிப்புற USB இயக்கி (External USB Drive Destination):</span>
          </label>
          <div className="flex flex-col sm:flex-row gap-3">
            <select
              value={selectedUsb}
              onChange={(e) => setSelectedUsb(e.target.value)}
              className="flex-1 px-3.5 py-2.5 bg-white border border-brand-border rounded-xl text-xs font-semibold text-brand-text focus:outline-none focus:ring-1 focus:ring-brand-primary"
            >
              <option value="">-- தானாகக் கண்டறி (Auto-detect Removable Drive) --</option>
              {drives.map((d) => (
                <option key={d} value={d}>
                  {d} (வெளிப்புற இயக்கி)
                </option>
              ))}
            </select>
            <input
              type="text"
              value={selectedUsb}
              onChange={(e) => setSelectedUsb(e.target.value)}
              placeholder="தனிப்பயன் பாதை (Custom path, e.g. E:\SAJ_Backups)"
              className="flex-1 px-3.5 py-2.5 bg-white border border-brand-border rounded-xl text-xs text-brand-text focus:outline-none focus:ring-1 focus:ring-brand-primary"
            />
          </div>
          {drives.length === 0 && (
            <p className="text-[11px] text-brand-secondary">
              வெளிப்புற USB எதுவும் தற்போது இணைக்கப்படவில்லை. உள்ளூர் காப்புநகல் மட்டுமே உருவாக்கப்படும்.
            </p>
          )}
        </div>

        {/* Backup Results Display */}
        {backupResult && (
          <div className="p-4 bg-brand-surface rounded-xl border border-brand-border space-y-3">
            <div className="text-xs font-bold text-brand-text">காப்புநகல் முடிவு (Backup Result):</div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
              {/* Local computer status */}
              <div className="p-3 bg-white rounded-xl border border-brand-border shadow-sm">
                <div className="flex items-center gap-2 font-bold">
                  {backupResult.localStatus === 'LOCAL_BACKUP_SUCCESSFUL' ? (
                    <>
                      <CheckCircle2 className="w-4 h-4 text-brand-primary" />
                      <span className="text-brand-primary">உள்ளூர் கணினி காப்புநகல் வெற்றி</span>
                    </>
                  ) : (
                    <>
                      <XCircle className="w-4 h-4 text-red-600" />
                      <span className="text-red-700">உள்ளூர் காப்புநகல் தோல்வி</span>
                    </>
                  )}
                </div>
                {backupResult.localChecksumSha256 && (
                  <div className="mt-2 text-[10px] text-brand-secondary break-all font-mono">
                    SHA-256: {backupResult.localChecksumSha256}
                  </div>
                )}
              </div>

              {/* USB status */}
              <div className="p-3 bg-white rounded-xl border border-brand-border shadow-sm">
                <div className="flex items-center gap-2 font-bold">
                  {backupResult.usbStatus === 'USB_BACKUP_SUCCESSFUL' ? (
                    <>
                      <CheckCircle2 className="w-4 h-4 text-brand-primary" />
                      <span className="text-brand-primary">USB வெளிப்புற காப்புநகல் வெற்றி</span>
                    </>
                  ) : backupResult.usbStatus === 'USB_UNAVAILABLE' ? (
                    <>
                      <Disc className="w-4 h-4 text-brand-umber" />
                      <span className="text-brand-umber">USB இயக்கி கிடைக்கவில்லை (USB Unavailable)</span>
                    </>
                  ) : (
                    <>
                      <XCircle className="w-4 h-4 text-red-600" />
                      <span className="text-red-700">USB காப்புநகல் தோல்வி</span>
                    </>
                  )}
                </div>
                {backupResult.usbChecksumSha256 && (
                  <div className="mt-2 text-[10px] text-brand-secondary break-all font-mono">
                    USB SHA-256: {backupResult.usbChecksumSha256}
                  </div>
                )}
              </div>
            </div>

            <div className="text-xs text-brand-secondary">{backupResult.message}</div>
          </div>
        )}
      </div>
    </div>
  );
};
