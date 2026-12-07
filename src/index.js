const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');
require('dotenv').config();

const app = express();
app.use(express.json());

app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();

    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch (error) {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString(),
      error: error.message
    });
  }
});

app.use('/api/v1', routes);

// Fallback route tidak dikenal.
app.use((req, res) => {
  res.status(404).json({ success: false, message: 'Endpoint tidak ditemukan' });
});

// Global error handler (termasuk body JSON tidak valid).
app.use((err, req, res, next) => {
  if (err && err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Body JSON tidak valid' });
  }
  console.error('Unhandled error:', err);
  res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
});

const mulai = async () => {
  // Tunggu koneksi + sync tabel selesai sebelum menerima request,
  // sehingga seed dan healthcheck tidak berjalan terlalu cepat.
  await connectDB();

  const PORT = process.env.PORT;
  app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
  });
};

mulai();
