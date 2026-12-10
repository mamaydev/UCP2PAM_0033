const { body } = require('express-validator');
const {
  DOMAIN_EMAIL,
  EMAIL_MAX,
  PASSWORD_MAX_BYTE,
  PASSWORD_MIN,
  USERNAME_MAX,
  USERNAME_MIN,
} = require('../config/constants');

const passwordMaksimal72Byte = (nilai) =>
  Buffer.byteLength(String(nilai), 'utf8') <= PASSWORD_MAX_BYTE;

const passwordBukanSpasi = (nilai) => /\S/.test(String(nilai));

const domainEmailDiizinkan = (nilai) => {
  const domain = String(nilai).trim().toLowerCase().split('@').pop();
  return DOMAIN_EMAIL.includes(domain);
};

const aturanEmail = (wajibDomain) => {
  let rantai = body('email')
    .trim()
    .notEmpty().withMessage('Email wajib diisi').bail()
    .isLength({ max: EMAIL_MAX })
    .withMessage(`Email maksimal ${EMAIL_MAX} karakter`).bail()
    .isEmail().withMessage('Format email salah').bail();

  if (wajibDomain) {
    rantai = rantai
      .custom(domainEmailDiizinkan)
      .withMessage('Email harus menggunakan Gmail, Yahoo, atau iCloud');
  }

  return rantai.normalizeEmail();
};

exports.register = [
  body('username')
    .trim()
    .notEmpty().withMessage('Username wajib diisi').bail()
    .isLength({ min: USERNAME_MIN, max: USERNAME_MAX })
    .withMessage(`Username harus ${USERNAME_MIN}-${USERNAME_MAX} karakter`).bail()
    .matches(/^[\p{L}\p{N}]+$/u)
    .withMessage('Username hanya boleh huruf dan angka'),
  aturanEmail(true),
  body('password')
    .isLength({ min: PASSWORD_MIN })
    .withMessage(`Password minimal ${PASSWORD_MIN} karakter`).bail()
    .custom(passwordMaksimal72Byte)
    .withMessage(`Password maksimal ${PASSWORD_MAX_BYTE} byte`).bail()
    .custom(passwordBukanSpasi)
    .withMessage('Password tidak boleh hanya berisi spasi'),
];

exports.login = [
  aturanEmail(false),
  body('password')
    .notEmpty().withMessage('Password wajib diisi').bail()
    .custom(passwordMaksimal72Byte)
    .withMessage(`Password maksimal ${PASSWORD_MAX_BYTE} byte`),
];
