const sequelize = require('../config/database');
const migrate = require('../config/migrate');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

Account.hasMany(Hewan, {
  foreignKey: 'user_id',
  as: 'hewan',
  onDelete: 'CASCADE',
  onUpdate: 'CASCADE',
});
Hewan.belongsTo(Account, {
  foreignKey: 'user_id',
  as: 'pemilik',
  onDelete: 'CASCADE',
  onUpdate: 'CASCADE',
});

const connectDB = async () => {
  try {
    await sequelize.authenticate();
    console.log('Database Connected...');

    await sequelize.sync();
    console.log('Database Syncronized!');

    await migrate(db);
  } catch (error) {
    console.error('Connection Error:', error);
    throw error;
  }
};

module.exports = { db, connectDB };
