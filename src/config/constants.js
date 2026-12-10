// Satu sumber aturan untuk validator, migrasi, dan seed backend.
const JENIS_HEWAN = ['Sapi', 'Kambing', 'Domba', 'Ayam', 'Bebek', 'Kerbau', 'Kuda'];

module.exports = {
  JENIS_HEWAN,
  HARGA_MAKS: 1000000000,
  DOMAIN_EMAIL: ['gmail.com', 'yahoo.com', 'yahoo.co.id', 'icloud.com'],
  USERNAME_MIN: 3,
  USERNAME_MAX: 50,
  EMAIL_MAX: 254,
  PASSWORD_MIN: 6,
  PASSWORD_MAX_BYTE: 72,
  NAMA_MAKS: 100,
};
