import { useEffect, useState } from 'react';
import { RentalForm } from './features/rentals/components/RentalForm';
import { RentalTable } from './features/rentals/components/RentalTable';
import {
  createRental,
  deleteRental,
  exportRentalsCsv,
  fetchRentals,
  updateRental,
} from './features/rentals/services/rental-service';
import type {
  RentalPayload,
  RentalSummary,
  RentalTransaction,
} from './features/rentals/types/rental';
import { formatRupiah } from './shared/lib/format';

export function App() {
  const [items, setItems] = useState<RentalTransaction[]>([]);
  const [summary, setSummary] = useState<RentalSummary>({
    totalTransaksi: 0,
    totalPendapatan: 0,
  });
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [editingItem, setEditingItem] = useState<RentalTransaction | null>(null);
  const [message, setMessage] = useState<{ type: 'ok' | 'error'; text: string } | null>(null);

  async function loadRentals() {
    try {
      setLoading(true);
      const result = await fetchRentals();
      setItems(result.data);
      setSummary(result.summary);
    } catch (err) {
      setMessage({
        type: 'error',
        text: err instanceof Error ? err.message : 'Gagal memuat data transaksi.',
      });
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadRentals();
  }, []);

  async function handleSubmit(payload: RentalPayload) {
    setSubmitting(true);
    setMessage(null);
    try {
      if (editingItem) {
        const updated = await updateRental(editingItem.id, payload);
        setEditingItem(null);
        setMessage({
          type: 'ok',
          text: `Transaksi #${updated.id} berhasil diperbarui (${formatRupiah(updated.totalBiaya)}).`,
        });
      } else {
        const created = await createRental(payload);
        setMessage({
          type: 'ok',
          text: `Transaksi #${created.id} tersimpan (${formatRupiah(created.totalBiaya)}).`,
        });
      }
      await loadRentals();
    } catch (err) {
      setMessage({
        type: 'error',
        text: err instanceof Error ? err.message : 'Gagal menyimpan transaksi.',
      });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(item: RentalTransaction) {
    if (!window.confirm(`Hapus transaksi #${item.id} milik ${item.namaPenyewa}?`)) {
      return;
    }
    setMessage(null);
    try {
      await deleteRental(item.id);
      if (editingItem?.id === item.id) {
        setEditingItem(null);
      }
      setMessage({
        type: 'ok',
        text: `Transaksi #${item.id} berhasil dihapus.`,
      });
      await loadRentals();
    } catch (err) {
      setMessage({
        type: 'error',
        text: err instanceof Error ? err.message : 'Gagal menghapus transaksi.',
      });
    }
  }

  async function handleExportCsv() {
    setMessage(null);
    try {
      const res = await exportRentalsCsv();
      setMessage({
        type: 'ok',
        text: `Berhasil ekspor ${res.count} transaksi ke ${res.file}.`,
      });
    } catch (err) {
      setMessage({
        type: 'error',
        text: err instanceof Error ? err.message : 'Gagal mengekspor CSV.',
      });
    }
  }

  return (
    <main className="container">
      <header className="header">
        <div className="brand">
          <div className="brand-mark">PS</div>
          <h1>Rental PS</h1>
        </div>
        <button type="button" className="secondary" onClick={() => void loadRentals()}>
          Muat Ulang
        </button>
      </header>

      <section className="summary-grid">
        <div className="card summary-card">
          <div className="summary-label">Total Transaksi</div>
          <div className="summary-value">{summary.totalTransaksi}</div>
        </div>
        <div className="card summary-card">
          <div className="summary-label">Total Pendapatan</div>
          <div className="summary-value summary-value-accent">
            {formatRupiah(summary.totalPendapatan)}
          </div>
        </div>
      </section>

      {message && (
        <div className={`banner ${message.type}`} role="status">
          {message.text}
        </div>
      )}

      <RentalForm
        editingItem={editingItem}
        submitting={submitting}
        onSubmit={handleSubmit}
        onCancelEdit={() => setEditingItem(null)}
      />

      <RentalTable
        items={items}
        loading={loading}
        onEdit={(item) => setEditingItem(item)}
        onDelete={(item) => void handleDelete(item)}
        onExportCsv={() => void handleExportCsv()}
      />
    </main>
  );
}
