import { useMemo, useState } from 'react';
import { formatRupiah, getSatuanPaket } from '../../../shared/lib/format';
import type { RentalTransaction } from '../types/rental';

interface RentalTableProps {
  items: RentalTransaction[];
  loading: boolean;
  onEdit: (item: RentalTransaction) => void;
  onDelete: (item: RentalTransaction) => void;
  onExportCsv: () => void;
}

export function RentalTable({
  items,
  loading,
  onEdit,
  onDelete,
  onExportCsv,
}: RentalTableProps) {
  const [searchQuery, setSearchQuery] = useState('');

  const trimmedQuery = searchQuery.trim().toLowerCase();
  const filteredItems = useMemo(() => {
    if (!trimmedQuery) {
      return items;
    }
    return items.filter((item) => {
      return (
        String(item.id).includes(trimmedQuery) ||
        item.namaPenyewa.toLowerCase().includes(trimmedQuery) ||
        item.jenisKonsol.toLowerCase().includes(trimmedQuery) ||
        item.kodeKonsol.toLowerCase().includes(trimmedQuery) ||
        item.paket.toLowerCase().includes(trimmedQuery)
      );
    });
  }, [items, trimmedQuery]);

  return (
    <section className="card card-table">
      <div className="table-header">
        <h2>Daftar Transaksi Sewa</h2>
        <div className="table-controls">
          <input
            type="search"
            className="search-input"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Cari penyewa, konsol, kode, paket..."
            aria-label="Cari transaksi sewa"
          />
          <button type="button" className="secondary" onClick={onExportCsv} disabled={loading}>
            Ekspor CSV
          </button>
        </div>
      </div>

      {trimmedQuery && !loading && (
        <p className="search-meta">
          Menampilkan {filteredItems.length} dari {items.length} transaksi
        </p>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Penyewa</th>
              <th>Konsol</th>
              <th>Kode</th>
              <th>Paket</th>
              <th>Durasi</th>
              <th>Total Biaya</th>
              <th>Aksi</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={8} className="empty-state">
                  Memuat data dari server...
                </td>
              </tr>
            ) : filteredItems.length === 0 ? (
              <tr>
                <td colSpan={8} className="empty-state">
                  {trimmedQuery
                    ? 'Tidak ada transaksi yang cocok dengan pencarian.'
                    : 'Belum ada transaksi sewa.'}
                </td>
              </tr>
            ) : (
              filteredItems.map((item) => (
                <tr key={item.id}>
                  <td className="cell-id">{item.id}</td>
                  <td className="cell-name">{item.namaPenyewa}</td>
                  <td>{item.jenisKonsol}</td>
                  <td className="cell-code">{item.kodeKonsol}</td>
                  <td>{item.paket}</td>
                  <td>
                    {item.durasi} {getSatuanPaket(item.paket)}
                  </td>
                  <td className="cell-total">{formatRupiah(item.totalBiaya)}</td>
                  <td>
                    <div className="actions-cell">
                      <button
                        type="button"
                        className="secondary small"
                        onClick={() => onEdit(item)}
                      >
                        Ubah
                      </button>
                      <button
                        type="button"
                        className="danger small"
                        onClick={() => onDelete(item)}
                      >
                        Hapus
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {!loading && (
        <div className="table-footer">
          Menampilkan {filteredItems.length} dari {items.length} transaksi
        </div>
      )}
    </section>
  );
}
