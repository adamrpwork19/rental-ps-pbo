import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { estimateRentalCost, formatRupiah, getSatuanPaket } from '../../../shared/lib/format';
import type { ConsoleType, PaketType, RentalPayload, RentalTransaction } from '../types/rental';

interface RentalFormProps {
  editingItem: RentalTransaction | null;
  submitting: boolean;
  onSubmit: (payload: RentalPayload) => Promise<void>;
  onCancelEdit: () => void;
}

export function RentalForm({
  editingItem,
  submitting,
  onSubmit,
  onCancelEdit,
}: RentalFormProps) {
  const [namaPenyewa, setNamaPenyewa] = useState('');
  const [jenisKonsol, setJenisKonsol] = useState<ConsoleType>('PS4');
  const [kodeKonsol, setKodeKonsol] = useState('');
  const [paket, setPaket] = useState<PaketType>('Harian');
  const [durasi, setDurasi] = useState('1');

  useEffect(() => {
    if (editingItem) {
      setNamaPenyewa(editingItem.namaPenyewa);
      setJenisKonsol(editingItem.jenisKonsol);
      setKodeKonsol(editingItem.kodeKonsol);
      setPaket(editingItem.paket);
      setDurasi(String(editingItem.durasi));
    } else {
      setNamaPenyewa('');
      setJenisKonsol('PS4');
      setKodeKonsol('');
      setPaket('Harian');
      setDurasi('1');
    }
  }, [editingItem]);

  const parsedDurasi = Number.parseInt(durasi, 10);
  const estimasi = estimateRentalCost(jenisKonsol, paket, parsedDurasi);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    await onSubmit({
      namaPenyewa: namaPenyewa.trim(),
      jenisKonsol,
      kodeKonsol: kodeKonsol.trim(),
      paket,
      durasi: Number.isNaN(parsedDurasi) ? 0 : parsedDurasi,
    });
    if (!editingItem) {
      setNamaPenyewa('');
      setKodeKonsol('');
      setDurasi('1');
    }
  }

  return (
    <section className="card">
      <h2>{editingItem ? `Ubah Transaksi #${editingItem.id}` : 'Tambah Transaksi Sewa'}</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          <div className="field">
            <label htmlFor="namaPenyewa">Nama Penyewa</label>
            <input
              id="namaPenyewa"
              type="text"
              value={namaPenyewa}
              onChange={(e) => setNamaPenyewa(e.target.value)}
              placeholder="Contoh: Budi Santoso"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="jenisKonsol">Jenis Konsol</label>
            <select
              id="jenisKonsol"
              value={jenisKonsol}
              onChange={(e) => setJenisKonsol(e.target.value as ConsoleType)}
            >
              <option value="PS4">PS4 (Rp50.000/hari)</option>
              <option value="PS5">PS5 (Rp80.000/hari + Rp10.000)</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="kodeKonsol">Kode Unit</label>
            <input
              id="kodeKonsol"
              type="text"
              value={kodeKonsol}
              onChange={(e) => setKodeKonsol(e.target.value)}
              placeholder="Contoh: PS5-01"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="paket">Paket Sewa</label>
            <select
              id="paket"
              value={paket}
              onChange={(e) => setPaket(e.target.value as PaketType)}
            >
              <option value="Harian">Harian (Normal)</option>
              <option value="Mingguan">Mingguan (7 hari, diskon 10%)</option>
              <option value="Bulanan">Bulanan (30 hari, diskon 20%)</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="durasi">Durasi ({getSatuanPaket(paket)})</label>
            <input
              id="durasi"
              type="number"
              min={1}
              step={1}
              value={durasi}
              onChange={(e) => setDurasi(e.target.value)}
              required
            />
          </div>
        </div>

        <div className="form-footer">
          <div className="estimate">
            Estimasi biaya:
            <strong className="estimate-value">{formatRupiah(estimasi)}</strong>
          </div>
          <div className="btn-group">
            {editingItem && (
              <button
                type="button"
                className="secondary"
                onClick={onCancelEdit}
                disabled={submitting}
              >
                Batal
              </button>
            )}
            <button type="submit" disabled={submitting}>
              {submitting
                ? 'Menyimpan...'
                : editingItem
                  ? 'Simpan Perubahan'
                  : 'Simpan Sewa'}
            </button>
          </div>
        </div>
      </form>
    </section>
  );
}
