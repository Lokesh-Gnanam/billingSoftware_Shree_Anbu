export interface PawnItemDto {
  itemType: 'GOLD' | 'SILVER';
  description: string;
  purity: string;
  itemCount: number;
  grossWeight: number;
  netWeight: number;
}

export interface CreateBillRequest {
  customerName: string;
  customerPhone?: string;
  customerAddress: string;
  village: string;
  pinCode: string;
  customerPhotoData?: string;
  pawnDate?: string;
  pawnAmount: number;
  valuation: number;
  items: PawnItemDto[];
}

export interface BillResponse {
  id: string;
  billId: string;
  pawnNumber: string;
  customerId: string;
  customerName: string;
  customerPhone?: string;
  customerAddress: string;
  village: string;
  pinCode: string;
  customerPhotoPath?: string;
  pawnDate: string;
  pawnAmount: number;
  pawnAmountWordsTamil: string;
  grossWeightGrams: number;
  netWeightGrams: number;
  totalItemCount: number;
  valuation: number;
  status: string;
  pdfPath?: string;
  isDuplicate: boolean;
  items: PawnItemDto[];
  createdAt: string;
}

export interface StorageDashboardResponse {
  databaseSizeBytes: number;
  customerPhotosSizeBytes: number;
  generatedPdfsSizeBytes: number;
  backupsSizeBytes: number;
  totalApplicationStorageBytes: number;
  availableDiskSpaceBytes: number;
  totalDiskSpaceBytes: number;
  lowDiskSpaceWarning: boolean;
  warningMessage: string;
}

export interface BackupResponse {
  localStatus: 'LOCAL_BACKUP_SUCCESSFUL' | 'BACKUP_FAILED';
  usbStatus: 'USB_BACKUP_SUCCESSFUL' | 'USB_UNAVAILABLE' | 'BACKUP_FAILED';
  localBackupPath?: string;
  usbBackupPath?: string;
  localChecksumSha256?: string;
  usbChecksumSha256?: string;
  verified: boolean;
  message: string;
  timestamp: string;
}

export interface HealthResponse {
  status: string;
  application: string;
  businessDate: string;
  serverTime: string;
  version: string;
}

