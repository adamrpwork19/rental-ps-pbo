import type {
  CsvExportResponse,
  RentalListResponse,
  RentalPayload,
  RentalSingleResponse,
  RentalTransaction,
} from '../types/rental';

const API_BASE = '/api/v1/rentals';

async function parseError(response: Response): Promise<string> {
  try {
    const body = (await response.json()) as { error?: string };
    return body.error ?? `Permintaan gagal (HTTP ${response.status})`;
  } catch {
    return `Permintaan gagal (HTTP ${response.status})`;
  }
}

export async function fetchRentals(): Promise<RentalListResponse> {
  const res = await fetch(API_BASE);
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  return (await res.json()) as RentalListResponse;
}

export async function createRental(payload: RentalPayload): Promise<RentalTransaction> {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  const body = (await res.json()) as RentalSingleResponse;
  return body.data;
}

export async function updateRental(
  id: number,
  payload: RentalPayload
): Promise<RentalTransaction> {
  const res = await fetch(`${API_BASE}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  const body = (await res.json()) as RentalSingleResponse;
  return body.data;
}

export async function deleteRental(id: number): Promise<void> {
  const res = await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
}

export async function exportRentalsCsv(): Promise<CsvExportResponse> {
  const res = await fetch(`${API_BASE}/export-csv`, { method: 'POST' });
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  return (await res.json()) as CsvExportResponse;
}
