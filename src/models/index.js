const mysql = require('mysql2/promise');
const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

const db = {};
db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

const connectDB = async () => {
  try {
    const connection = await mysql.createConnection({
      host: process.env.DB_HOST || 'localhost',
      port: process.env.DB_PORT || 3306,
      user: process.env.DB_USER || 'root',
      password: process.env.DB_PASSWORD || ''
    });
    await connection.query(`CREATE DATABASE IF NOT EXISTS \`${process.env.DB_NAME || 'ternak'}\`;`);
    await connection.end();

    await sequelize.authenticate();
    console.log('Database Connected...');
    
    await sequelize.sync();
    console.log('Database Syncronized!');
  } catch (error) {
    console.error('Connection Error:', error.message || error.code || 'Pastikan MySQL (XAMPP/Laragon) sudah dijalankan di port 3306');
  }
};

module.exports = { db, connectDB };