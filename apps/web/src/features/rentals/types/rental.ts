export type ConsoleType = 'PS4' | 'PS5';
export type PaketType = 'Harian' | 'Mingguan' | 'Bulanan';

export interface RentalTransaction {
  id: number;
  namaPenyewa: string;
  jenisKonsol: ConsoleType;
  kodeKonsol: string;
  paket: PaketType;
  durasi: number;
  totalBiaya: number;
}

export interface RentalPayload {
  namaPenyewa: string;
  jenisKonsol: ConsoleType;
  kodeKonsol: string;
  paket: PaketType;
  durasi: number;
}

export interface RentalSummary {
  totalTransaksi: number;
  totalPendapatan: number;
}

export interface RentalListResponse {
  data: RentalTransaction[];
  summary: RentalSummary;
}

export interface RentalSingleResponse {
  data: RentalTransaction;
}

export interface CsvExportResponse {
  file: string;
  count: number;
}
