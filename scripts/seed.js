const API = process.env.API_BASE_URL || 'http://localhost:3000/api/v1';
const email = process.env.SEED_EMAIL || 'demo@ternakku.local';
const username = process.env.SEED_USERNAME || 'demoternak';
const password = process.env.SEED_PASSWORD || 'DemoTernak123';

const dataAwal = [
  { nama: 'Sapi Limousin', jenis: 'Sapi', tanggal_lahir: '2023-05-20', harga: 25000000, status: 'tersedia' },
  { nama: 'Kambing Etawa', jenis: 'Kambing', tanggal_lahir: '2024-01-15', harga: 4500000, status: 'tersedia' },
  { nama: 'Ayam Kampung', jenis: 'Ayam', tanggal_lahir: '2024-06-01', harga: 150000, status: 'terjual' },
];

async function request(path, options = {}) {
  const res = await fetch(`${API}${path}`, {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
  });
  const text = await res.text();
  let body;
  try { body = JSON.parse(text); } catch { body = text; }
  return { res, body };
}

async function login() {
  return request('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });
}

async function main() {
  let hasil = await login();

  if (!hasil.res.ok) {
    console.log('Akun demo belum ada, registrasi...');
    await request('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, email, password }),
    });
    hasil = await login();
  }

  if (!hasil.res.ok) {
    throw new Error(`Login seed gagal: ${hasil.res.status} ${JSON.stringify(hasil.body)}`);
  }

  const token = hasil.body.token;
  const daftar = await request('/hewan', {
    headers: { Authorization: `Bearer ${token}` },
  });

  if (!daftar.res.ok) {
    throw new Error(`Ambil data gagal: ${daftar.res.status}`);
  }

  if (Array.isArray(daftar.body.data) && daftar.body.data.length > 0) {
    console.log(`Data sudah ada (${daftar.body.data.length}), seed dilewati.`);
    return;
  }

  for (const hewan of dataAwal) {
    const tambah = await request('/hewan', {
      method: 'POST',
      headers: { Authorization: `Bearer ${token}` },
      body: JSON.stringify(hewan),
    });
    if (!tambah.res.ok) {
      throw new Error(`Seed ${hewan.nama} gagal: ${tambah.res.status} ${JSON.stringify(tambah.body)}`);
    }
    console.log(`Seed: ${hewan.nama}`);
  }

  console.log('Seed selesai.');
}

main().catch((err) => {
  console.error(err.message);
  process.exit(1);
});
