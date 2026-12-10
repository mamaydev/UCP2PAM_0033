const HewanService = require('../services/hewan.service');

const PESAN_TIDAK_DITEMUKAN = 'Hewan tidak ditemukan';
const PESAN_DATA_TIDAK_VALID = 'Data hewan tidak valid';
const FIELD_HEWAN = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];

// Hanya field yang dikenal yang diteruskan ke service; user_id tidak pernah
// diambil dari body agar kepemilikan selalu mengikuti token JWT.
const ambilFieldHewan = (body) => {
  const hasil = {};
  for (const field of FIELD_HEWAN) {
    if (body[field] !== undefined) hasil[field] = body[field];
  }
  return hasil;
};

const kodeError = (err) =>
  err && err.message === PESAN_TIDAK_DITEMUKAN ? 404 : 400;

const pesanError = (err) =>
  err && err.message === PESAN_TIDAK_DITEMUKAN
    ? PESAN_TIDAK_DITEMUKAN
    : PESAN_DATA_TIDAK_VALID;

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll(req.user.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    console.error('Gagal mengambil daftar hewan:', err);
    res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id, req.user.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(kodeError(err)).json({ success: false, message: pesanError(err) });
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.user.id, ambilFieldHewan(req.body));
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    console.error('Gagal menambah hewan:', err);
    res.status(400).json({ success: false, message: PESAN_DATA_TIDAK_VALID });
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(
      req.params.id,
      req.user.id,
      ambilFieldHewan(req.body)
    );
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    res.status(kodeError(err)).json({ success: false, message: pesanError(err) });
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id, req.user.id);
    res.json({ success: true, ...result });
  } catch (err) {
    res.status(kodeError(err)).json({ success: false, message: pesanError(err) });
  }
};
