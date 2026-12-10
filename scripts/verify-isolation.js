const assert = require('node:assert/strict');

const API = process.env.API_BASE_URL || 'http://localhost:3000/api/v1';
const stamp = Date.now();

const akunA = {
  username: `isolasia${stamp}`,
  email: `isolasi.a.${stamp}@gmail.com`,
  password: 'Isolasi123',
};
const akunB = {
  username: `isolasib${stamp}`,
  email: `isolasi.b.${stamp}@gmail.com`,
  password: 'Isolasi123',
};

async function request(path, { method = 'GET', token, body } = {}) {
  const res = await fetch(`${API}${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    ...(body ? { body: JSON.stringify(body) } : {}),
  });
  const teks = await res.text();
  let hasil;
  try {
    hasil = JSON.parse(teks);
  } catch {
    hasil = teks;
  }
  return { status: res.status, ok: res.ok, body: hasil };
}

async function daftar(akun) {
  const hasil = await request('/auth/register', { method: 'POST', body: akun });
  assert.equal(hasil.status, 201, `registrasi ${akun.username}: ${JSON.stringify(hasil.body)}`);
  console.log(`PASS registrasi ${akun.username}`);
}

async function masuk(akun) {
  const hasil = await request('/auth/login', {
    method: 'POST',
    body: { email: akun.email, password: akun.password },
  });
  assert.equal(hasil.status, 200, `login ${akun.email}: ${JSON.stringify(hasil.body)}`);
  assert.ok(hasil.body.token, 'token login harus ada');
  return hasil.body.token;
}

async function main() {
  await daftar(akunA);
  await daftar(akunB);
  const tokenA = await masuk(akunA);
  const tokenB = await masuk(akunB);

  const tambah = await request('/hewan', {
    method: 'POST',
    token: tokenA,
    body: {
      nama: 'Sapi Isolasi A',
      jenis: 'Sapi',
      tanggal_lahir: '2024-01-01',
      harga: 1000000,
      status: 'tersedia',
    },
  });
  assert.equal(tambah.status, 201, `tambah hewan A: ${JSON.stringify(tambah.body)}`);
  const id = tambah.body.data.id;
  console.log(`PASS user A membuat hewan id=${id}`);

  const daftarB = await request('/hewan', { token: tokenB });
  assert.equal(daftarB.status, 200);
  assert.equal(
    daftarB.body.data.some((hewan) => hewan.id === id),
    false,
    'hewan user A tidak boleh muncul di daftar user B'
  );
  console.log('PASS daftar hewan user B tidak memuat hewan user A');

  const detailB = await request(`/hewan/${id}`, { token: tokenB });
  assert.equal(detailB.status, 404, 'detail lintas pemilik harus 404');
  console.log('PASS user B tidak bisa membaca detail hewan user A');

  const ubahB = await request(`/hewan/${id}`, {
    method: 'PUT',
    token: tokenB,
    body: { harga: 2000000 },
  });
  assert.equal(ubahB.status, 404, 'update lintas pemilik harus 404');
  console.log('PASS user B tidak bisa mengubah hewan user A');

  const hapusB = await request(`/hewan/${id}`, { method: 'DELETE', token: tokenB });
  assert.equal(hapusB.status, 404, 'hapus lintas pemilik harus 404');
  console.log('PASS user B tidak bisa menghapus hewan user A');

  const daftarA = await request('/hewan', { token: tokenA });
  assert.equal(daftarA.body.data.some((hewan) => hewan.id === id), true);
  const detailA = await request(`/hewan/${id}`, { token: tokenA });
  assert.equal(detailA.status, 200);
  const ubahA = await request(`/hewan/${id}`, {
    method: 'PUT',
    token: tokenA,
    body: { harga: 1500000 },
  });
  assert.equal(ubahA.status, 200);
  console.log('PASS user A tetap bisa melihat dan mengubah hewan miliknya');

  const hapusA = await request(`/hewan/${id}`, { method: 'DELETE', token: tokenA });
  assert.equal(hapusA.status, 200);
  console.log('PASS hewan uji dibersihkan oleh user A');

  console.log('\nSemua pemeriksaan isolasi lulus.');
  console.log(`Akun uji yang tersisa: ${akunA.email}, ${akunB.email}`);
}

main().catch((err) => {
  console.error('GAGAL:', err.message);
  process.exit(1);
});
