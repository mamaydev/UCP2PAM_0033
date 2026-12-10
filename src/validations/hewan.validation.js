const { body, param } = require('express-validator');
const { JENIS_HEWAN, HARGA_MAKS, NAMA_MAKS } = require('../config/constants');

const ZONA_WAKTU = process.env.APP_TIMEZONE || 'Asia/Jakarta';

const formatTanggal = new Intl.DateTimeFormat('en-CA', {
  timeZone: ZONA_WAKTU,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
});

const hariIni = () => formatTanggal.format(new Date());

const tidakMasaDepan = (nilai) => {
  if (nilai === undefined || nilai === null || nilai === '') return true;
  return String(nilai) <= hariIni();
};

const aturanNama = (wajib) => {
  const rantai = body('nama');
  if (!wajib) rantai.optional();
  return rantai
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi').bail()
    .isLength({ max: NAMA_MAKS })
    .withMessage(`Nama hewan maksimal ${NAMA_MAKS} karakter`).bail()
    .matches(/^[\p{L}\p{N} ]+$/u)
    .withMessage('Nama hewan hanya boleh huruf, angka, dan spasi');
};

const aturanJenis = (wajib) => {
  const rantai = body('jenis');
  if (!wajib) rantai.optional();
  return rantai
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi').bail()
    .isIn(JENIS_HEWAN)
    .withMessage('Jenis hewan tidak valid');
};

const aturanHarga = (wajib) => {
  const rantai = body('harga');
  if (!wajib) rantai.optional();
  return rantai
    .isInt({ min: 1, max: HARGA_MAKS })
    .withMessage(`Harga harus bilangan bulat 1 sampai ${HARGA_MAKS}`);
};

const aturanTanggal = () =>
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)').bail()
    .custom(tidakMasaDepan)
    .withMessage('Tanggal lahir tidak boleh di masa depan');

const aturanStatus = () =>
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status tidak valid');

exports.createHewan = [
  aturanNama(true),
  aturanJenis(true),
  aturanHarga(true),
  aturanTanggal(),
  aturanStatus(),
];

exports.updateHewan = [
  aturanNama(false),
  aturanJenis(false),
  aturanHarga(false),
  aturanTanggal(),
  aturanStatus(),
];

exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan tidak valid'),
];

exports.JENIS_HEWAN = JENIS_HEWAN;
exports.HARGA_MAKS = HARGA_MAKS;
