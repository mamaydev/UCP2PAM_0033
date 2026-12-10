const { DataTypes, QueryTypes } = require('sequelize');
const { JENIS_HEWAN } = require('./constants');

const NAMA_VALID = /^[\p{L}\p{N} ]+$/u;

const jenisNormal = (nilai) => {
  const teks = String(nilai || '').trim();
  const cocok = JENIS_HEWAN.find((jenis) => jenis.toLowerCase() === teks.toLowerCase());
  return cocok || teks;
};

const adaForeignKey = async (sequelize) => {
  const baris = await sequelize.query(
    `SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'Hewans'
       AND COLUMN_NAME = 'user_id' AND REFERENCED_TABLE_NAME = 'Accounts'`,
    { type: QueryTypes.SELECT }
  );
  return baris.length > 0;
};

/**
 * Migrasi idempoten untuk volume database yang sudah ada.
 * Database baru sudah dibuat lengkap oleh sequelize.sync(), jadi fungsi ini
 * hanya menambah kolom/relasi yang belum ada dan merapikan data lama.
 */
module.exports = async function migrate(db) {
  const sequelize = db.sequelize;
  const qi = sequelize.getQueryInterface();

  let kolom = await qi.describeTable('Hewans');
  if (!kolom.user_id) {
    await qi.addColumn('Hewans', 'user_id', { type: DataTypes.UUID, allowNull: true });
    console.log('[migrasi] Kolom Hewans.user_id ditambahkan.');
  }

  const jumlahHewan = await db.Hewan.count();
  if (jumlahHewan > 0) {
    let pemilik = await db.Account.findOne({ where: { username: 'demoternak' } });
    if (!pemilik) pemilik = await db.Account.findOne({ order: [['createdAt', 'ASC']] });
    if (!pemilik) throw new Error('[migrasi] Tidak ada akun untuk memiliki data hewan lama.');

    const [diisi] = await db.Hewan.update(
      { user_id: pemilik.id },
      { where: { user_id: null } }
    );
    if (diisi > 0) {
      console.log(`[migrasi] ${diisi} hewan lama diberikan ke akun ${pemilik.username}.`);
    }

    // Normalisasi jenis yang hanya beda kapitalisasi (mis. "kambing").
    const semua = await db.Hewan.findAll({ attributes: ['id', 'nama', 'jenis'] });
    for (const hewan of semua) {
      const normal = jenisNormal(hewan.jenis);
      if (normal !== hewan.jenis) {
        await hewan.update({ jenis: normal });
      }
    }

    const tidakValid = semua.filter((hewan) => {
      const nama = String(hewan.nama || '').trim();
      return !JENIS_HEWAN.includes(hewan.jenis) || !NAMA_VALID.test(nama);
    });
    if (tidakValid.length > 0) {
      const daftar = tidakValid.map((h) => `${h.id}:${h.nama} (${h.jenis})`).join(', ');
      await db.Hewan.destroy({ where: { id: tidakValid.map((h) => h.id) } });
      console.log(`[migrasi] ${tidakValid.length} data uji tidak valid dihapus: ${daftar}`);
    }
  }

  const tanpaPemilik = await db.Hewan.count({ where: { user_id: null } });
  if (tanpaPemilik > 0) {
    throw new Error(`[migrasi] ${tanpaPemilik} hewan belum punya pemilik; migrasi dihentikan.`);
  }

  kolom = await qi.describeTable('Hewans');
  if (kolom.user_id.allowNull) {
    await qi.changeColumn('Hewans', 'user_id', { type: DataTypes.UUID, allowNull: false });
    console.log('[migrasi] Hewans.user_id diubah menjadi NOT NULL.');
  }

  if (!(await adaForeignKey(sequelize))) {
    await qi.addConstraint('Hewans', {
      fields: ['user_id'],
      type: 'foreign key',
      name: 'hewan_user_fk',
      references: { table: 'Accounts', field: 'id' },
      onDelete: 'CASCADE',
      onUpdate: 'CASCADE',
    });
    console.log('[migrasi] Foreign key Hewans.user_id -> Accounts.id ditambahkan.');
  }

  // Akun demo lama memakai @ternakku.local yang tidak lolos whitelist registrasi.
  const demo = await db.Account.findOne({ where: { username: 'demoternak' } });
  if (demo && demo.email === 'demo@ternakku.local') {
    const bentrok = await db.Account.findOne({ where: { email: 'demo@gmail.com' } });
    if (bentrok) {
      console.log('[migrasi] Email demo@gmail.com sudah dipakai; email demo tidak diubah.');
    } else {
      await demo.update({ email: 'demo@gmail.com' });
      console.log('[migrasi] Email akun demo diganti menjadi demo@gmail.com.');
    }
  }
};
