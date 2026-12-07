const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().escape().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().escape().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((val) => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status tidak valid'),
];

exports.updateHewan = [
  body('nama').optional().trim().escape().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').optional().trim().escape().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .optional()
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((val) => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status tidak valid'),
];
