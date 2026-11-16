import {
  BillResponse,
  CreateBillRequest,
  StorageDashboardResponse,
  BackupResponse,
  HealthResponse,
} from '../types';

export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

export const api = {
  getCustomerPhotoUrl(customerId: string): string {
    return `${API_BASE_URL}/customers/${customerId}/photo`;
  },

  async getHealth(): Promise<HealthResponse> {
    const res = await fetch(`${API_BASE_URL}/health`);
    if (!res.ok) throw new Error('Backend offline');
    return res.json();
  },

  async createBill(data: CreateBillRequest): Promise<BillResponse> {
    const res = await fetch(`${API_BASE_URL}/bills`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      throw new Error(err.message || 'Failed to create bill');
    }
    return res.json();
  },

  async getBillById(billId: string): Promise<BillResponse> {
    const res = await fetch(`${API_BASE_URL}/bills/${billId}`);
    if (!res.ok) throw new Error(`Bill ${billId} not found`);
    return res.json();
  },

  async getBillByPawnNumber(pawnNumber: string): Promise<BillResponse> {
    const res = await fetch(`${API_BASE_URL}/bills/pawn/${pawnNumber}`);
    if (!res.ok) throw new Error(`Pawn record ${pawnNumber} not found`);
    return res.json();
  },

  async getRecentBills(): Promise<BillResponse[]> {
    const res = await fetch(`${API_BASE_URL}/bills/recent`);
    if (!res.ok) throw new Error('Failed to fetch recent bills');
    return res.json();
  },

  async reprintBill(billId: string): Promise<BillResponse> {
    const res = await fetch(`${API_BASE_URL}/bills/${billId}/reprint`, {
      method: 'POST',
    });
    if (!res.ok) throw new Error(`Failed to reprint bill ${billId}`);
    return res.json();
  },

  async voidBill(billId: string, reason: string): Promise<BillResponse> {
    const res = await fetch(`${API_BASE_URL}/bills/${billId}/void`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reason }),
    });
    if (!res.ok) throw new Error(`Failed to void bill ${billId}`);
    return res.json();
  },

  async getStorageDashboard(): Promise<StorageDashboardResponse> {
    const res = await fetch(`${API_BASE_URL}/storage/dashboard`);
    if (!res.ok) throw new Error('Failed to fetch storage dashboard');
    return res.json();
  },

  async runBackup(usbPath?: string): Promise<BackupResponse> {
    const res = await fetch(`${API_BASE_URL}/backup/run`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ usbPath: usbPath || '' }),
    });
    if (!res.ok) throw new Error('Backup failed to execute');
    return res.json();
  },

  async getRemovableDrives(): Promise<string[]> {
    const res = await fetch(`${API_BASE_URL}/backup/drives`);
    if (!res.ok) return [];
    return res.json();
  },
};
