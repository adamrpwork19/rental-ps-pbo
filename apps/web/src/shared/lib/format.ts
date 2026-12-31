import type { ConsoleType, PaketType } from '../../features/rentals/types/rental';

const rupiahFormatter = new Intl.NumberFormat('id-ID');

export function formatRupiah(nominal: number): string {
  return `Rp${rupiahFormatter.format(nominal)}`;
}

export function getSatuanPaket(paket: PaketType): string {
  switch (paket) {
    case 'Harian':
      return 'hari';
    case 'Mingguan':
      return 'minggu';
    case 'Bulanan':
      return 'bulan';
  }
}

export function estimateRentalCost(
  jenisKonsol: ConsoleType,
  paket: PaketType,
  durasi: number
): number {
  if (!Number.isInteger(durasi) || durasi <= 0) {
    return 0;
  }
  const tarifHarian = jenisKonsol === 'PS5' ? 80_000 : 50_000;
  const biayaTambahan = jenisKonsol === 'PS5' ? 10_000 : 0;

  if (paket === 'Harian') {
    return tarifHarian * durasi + biayaTambahan;
  }
  if (paket === 'Mingguan') {
    return Math.round(tarifHarian * 7 * durasi * 0.9) + biayaTambahan;
  }
  return Math.round(tarifHarian * 30 * durasi * 0.8) + biayaTambahan;
}
