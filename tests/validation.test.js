const { test } = require('node:test');
const assert = require('node:assert/strict');
const { validationResult, matchedData } = require('express-validator');

const {
  createHewan,
  updateHewan,
  idParam,
  JENIS_HEWAN,
  HARGA_MAKS,
} = require('../src/validations/hewan.validation');
const {
  register,
  login,
} = require('../src/validations/auth.validation');

async function jalankan(rantai, { body = {}, params = {} } = {}) {
  const req = { body, params };
  for (const aturan of rantai) {
    await aturan.run(req);
  }
  return {
    data: matchedData(req),
    errors: validationResult(req).array().map((e) => ({
      path: e.path,
      msg: e.msg,
    })),
  };
}

const hewanValid = {
  nama: 'Sapi Limousin',
  jenis: 'Sapi',
  tanggal_lahir: '2023-05-20',
  harga: 25000000,
  status: 'tersedia',
};

test('create hewan menyimpan teks valid apa adanya', async () => {
  const hasil = await jalankan(createHewan, {
    body: { ...hewanValid, nama: 'Sapi Limousin 2' },
  });

  assert.deepEqual(hasil.errors, []);
  assert.equal(hasil.data.nama, 'Sapi Limousin 2');
});

test('create hewan menolak nama dengan simbol', async () => {
  for (const nama of ['Sapi & Domba', 'Sapi <b>', 'Sapi@Rumah', 'Sapi_Rumah']) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, nama },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'nama'), `nama ${nama} harus ditolak`);
  }
});

test('create hewan menolak harga desimal, nol, negatif, dan di atas batas', async () => {
  for (const harga of ['1000.50', 1000.5, '0', 0, -5, HARGA_MAKS + 1, '2147483647']) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, harga },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'harga'), `harga ${harga} harus ditolak`);
  }
});

test('create hewan menerima harga bilangan bulat 1 sampai batas', async () => {
  for (const harga of ['1', 1, '1000000000', HARGA_MAKS]) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, harga },
    });
    assert.deepEqual(hasil.errors, []);
  }
});

test('create hewan menolak tanggal masa depan', async () => {
  const hasil = await jalankan(createHewan, {
    body: { ...hewanValid, tanggal_lahir: '2999-01-01' },
  });
  assert.ok(hasil.errors.some((e) => e.path === 'tanggal_lahir'));
});

test('create hewan menerima tanggal null dan tanggal masa lalu', async () => {
  const nullHasil = await jalankan(createHewan, {
    body: { ...hewanValid, tanggal_lahir: null },
  });
  const laluHasil = await jalankan(createHewan, {
    body: { ...hewanValid, tanggal_lahir: '2000-01-01' },
  });
  assert.deepEqual(nullHasil.errors, []);
  assert.deepEqual(laluHasil.errors, []);
});

test('create hewan menolak tanggal yang tidak valid', async () => {
  for (const tanggal of ['2026-02-30', '2023-05-20T10:00:00Z', '20-05-2023']) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, tanggal_lahir: tanggal },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'tanggal_lahir'), `tanggal ${tanggal}`);
  }
});

test('create hewan menolak nama melebihi batas', async () => {
  const tepat = await jalankan(createHewan, {
    body: { ...hewanValid, nama: 'a'.repeat(100) },
  });
  const lebih = await jalankan(createHewan, {
    body: { ...hewanValid, nama: 'a'.repeat(101) },
  });
  assert.deepEqual(tepat.errors, []);
  assert.ok(lebih.errors.some((e) => e.path === 'nama'));
});

test('create hewan hanya menerima jenis dari daftar', async () => {
  for (const jenis of JENIS_HEWAN) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, jenis },
    });
    assert.deepEqual(hasil.errors, [], `jenis ${jenis} harus diterima`);
  }
  for (const jenis of ['Kucing', 'Manusia', 'kambing', '']) {
    const hasil = await jalankan(createHewan, {
      body: { ...hewanValid, jenis },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'jenis'), `jenis ${jenis} harus ditolak`);
  }
});

test('create hewan menolak status di luar enum', async () => {
  const hasil = await jalankan(createHewan, {
    body: { ...hewanValid, status: 'hilang' },
  });
  assert.ok(hasil.errors.some((e) => e.path === 'status'));
});

test('update hewan tetap memvalidasi field yang dikirim', async () => {
  const hasil = await jalankan(updateHewan, {
    body: { harga: '1000.50', tanggal_lahir: '2999-01-01', jenis: 'Kucing' },
  });
  assert.ok(hasil.errors.some((e) => e.path === 'harga'));
  assert.ok(hasil.errors.some((e) => e.path === 'tanggal_lahir'));
  assert.ok(hasil.errors.some((e) => e.path === 'jenis'));
});

test('update hewan menerima tanggal null untuk mengosongkan', async () => {
  const hasil = await jalankan(updateHewan, {
    body: { tanggal_lahir: null },
  });
  assert.deepEqual(hasil.errors, []);
});

test('id hewan harus bilangan bulat positif', async () => {
  const salah = await jalankan(idParam, { params: { id: 'abc' } });
  const nol = await jalankan(idParam, { params: { id: '0' } });
  const benar = await jalankan(idParam, { params: { id: '12' } });
  assert.ok(salah.errors.some((e) => e.path === 'id'));
  assert.ok(nol.errors.some((e) => e.path === 'id'));
  assert.deepEqual(benar.errors, []);
});

test('register menerima data valid dan menormalisasi email', async () => {
  const hasil = await jalankan(register, {
    body: {
      username: 'demoternak2',
      email: '  Demo@Gmail.com  ',
      password: 'Rahasia123',
    },
  });
  assert.deepEqual(hasil.errors, []);
  assert.equal(hasil.data.email, 'demo@gmail.com');
});

test('register hanya menerima domain email yang diizinkan', async () => {
  for (const email of [
    'toko@gmail.com',
    'toko@yahoo.com',
    'toko@yahoo.co.id',
    'toko@icloud.com',
  ]) {
    const hasil = await jalankan(register, {
      body: { username: 'tokoternak', email, password: '12345678' },
    });
    assert.deepEqual(hasil.errors, [], `email ${email} harus diterima`);
  }

  for (const email of [
    'demo@ternakku.local',
    'toko@gmai.com',
    'toko@outlook.com',
    'toko@proton.me',
  ]) {
    const hasil = await jalankan(register, {
      body: { username: 'tokoternak', email, password: '12345678' },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'email'), `email ${email} harus ditolak`);
  }
});

test('register menolak username tidak alfanumerik dan terlalu panjang', async () => {
  for (const username of ['dua kata', 'user_1', 'user-1', '%$#@', 'a'.repeat(51)]) {
    const hasil = await jalankan(register, {
      body: { username, email: 'a@b.local', password: '12345678' },
    });
    assert.ok(hasil.errors.some((e) => e.path === 'username'), `username ${username}`);
  }
  const benar = await jalankan(register, {
    body: { username: 'Peternak01', email: 'a@gmail.com', password: '12345678' },
  });
  assert.deepEqual(benar.errors, []);
});

test('register menolak email tidak valid dan email terlalu panjang', async () => {
  const tidakValid = await jalankan(register, {
    body: { username: 'demoternak', email: 'a@b..c', password: '12345678' },
  });
  const panjang = await jalankan(register, {
    body: {
      username: 'demoternak',
      email: `${'a'.repeat(64)}@${'b'.repeat(63)}.${'c'.repeat(63)}.${'d'.repeat(63)}.local`,
      password: '12345678',
    },
  });
  assert.ok(tidakValid.errors.some((e) => e.path === 'email'));
  assert.ok(panjang.errors.some((e) => e.path === 'email'));
});

test('register menolak password kurang dari 6, hanya spasi, dan lebih dari 72 byte', async () => {
  const pendek = await jalankan(register, {
    body: { username: 'demoternak', email: 'a@gmail.com', password: '12345' },
  });
  const spasi = await jalankan(register, {
    body: { username: 'demoternak', email: 'a@gmail.com', password: '      ' },
  });
  const panjang = await jalankan(register, {
    body: { username: 'demoternak', email: 'a@gmail.com', password: 'a'.repeat(73) },
  });
  assert.ok(pendek.errors.some((e) => e.path === 'password'));
  assert.ok(spasi.errors.some((e) => e.path === 'password'));
  assert.ok(panjang.errors.some((e) => e.path === 'password'));
});

test('register menerima password tepat 6 karakter', async () => {
  const hasil = await jalankan(register, {
    body: { username: 'demoternak', email: 'a@gmail.com', password: '123456' },
  });
  assert.deepEqual(hasil.errors, []);
});

test('login menerima email format valid termasuk domain lama', async () => {
  for (const email of ['demo@gmail.com', 'demo@ternakku.local', 'demo@outlook.com']) {
    const hasil = await jalankan(login, {
      body: { email, password: 'DemoTernak123' },
    });
    assert.deepEqual(hasil.errors, [], `email ${email}`);
  }
});

test('login menolak field kosong tanpa meneruskan ke service', async () => {
  const hasil = await jalankan(login, { body: {} });
  assert.ok(hasil.errors.some((e) => e.path === 'email'));
  assert.ok(hasil.errors.some((e) => e.path === 'password'));
});

test('login tidak menerapkan batas minimal password', async () => {
  const hasil = await jalankan(login, {
    body: { email: 'demo@gmail.com', password: '12345' },
  });
  assert.deepEqual(hasil.errors, []);
});

test('login menolak password melebihi 72 byte', async () => {
  const hasil = await jalankan(login, {
    body: { email: 'demo@gmail.com', password: 'a'.repeat(73) },
  });
  assert.ok(hasil.errors.some((e) => e.path === 'password'));
});
