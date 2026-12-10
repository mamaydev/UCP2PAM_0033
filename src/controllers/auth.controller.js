const AuthService = require('../services/auth.service');

const PESAN_REGISTER_DIKENAL = ['Email sudah digunakan', 'Username sudah digunakan'];
const PESAN_LOGIN_DIKENAL = ['User tidak ditemukan', 'Password salah'];

exports.register = async (req, res) => {
  try {
    const user = await AuthService.register(req.body);
    res.status(201).json({ message: 'Registrasi Berhasil', data: user });
  } catch (error) {
    const pesan = PESAN_REGISTER_DIKENAL.includes(error.message)
      ? error.message
      : 'Registrasi gagal';
    if (pesan === 'Registrasi gagal') {
      console.error('Gagal registrasi:', error);
    }
    res.status(400).json({ message: pesan });
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;
    const result = await AuthService.login(email, password);
    res.status(200).json({ message: 'Login Berhasil', ...result });
  } catch (error) {
    const pesan = PESAN_LOGIN_DIKENAL.includes(error.message)
      ? error.message
      : 'Email atau password salah';
    res.status(401).json({ message: pesan });
  }
};
