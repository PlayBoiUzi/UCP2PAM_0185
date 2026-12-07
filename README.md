# TernakKU - Sistem Manajemen Katalog Hewan Ternak (UCP2PAM_0185)

Aplikasi mobile Android berbasis **Jetpack Compose** yang terhubung dengan **RESTful API Backend (Node.js & Express)** dan **Database MySQL** untuk mengelola katalog, stok, serta estimasi nilai hewan ternak.

---

## 📸 Bukti Tampilan Aplikasi (Screenshot)

![TernakKU App Screenshot](./docs/app_screenshot.png)

---

## ✨ Fitur Utama

- **Autentikasi Pengguna**: Pendaftaran akun dan Login berbasis **JWT (JSON Web Token)**.
- **Ringkasan & Statistik**: Menampilkan total estimasi nilai ternak, jumlah stok tersedia, dan hewan yang terisi/terjual.
- **Katalog Hewan Ternak**: Filter pencarian hewan berdasarkan nama, jenis, atau status (Tersedia / Terjual).
- **Tambah Ternak Baru**: Formulir input data ternak baru dengan kategori, usia, berat, dan harga.
- **Integrasi API Dynamic**: Penanganan state koneksi backend dengan alert & tombol muat ulang data real-time.

---

## 🛠️ Teknologi & Stack

- **Android App**:
  - Bahasa: **Kotlin**
  - UI Toolkit: **Jetpack Compose** (Material 3)
  - Arsitektur: MVVM / Clean State Management
- **Backend Service**:
  - Runtime: **Node.js**
  - Framework: **Express.js**
  - ORM: **Sequelize**
  - Database: **MySQL** (via XAMPP / Laragon)

---

## 🚀 Panduan Menjalankan Project

### 1. Prasyarat (Prerequisites)
Pastikan perangkat Anda sudah terinstall:
- **Node.js** (v18.x atau lebih baru)
- **XAMPP / Laragon** (untuk MySQL Database)
- **Android Studio** & Android Emulator (API 26+)

---

### 2. Jalankan Database MySQL (XAMPP)
1. Buka **XAMPP Control Panel**.
2. Klik tombol **Start** pada modul **MySQL**.
3. *(Catatan: Database `ternak` dan tabel-tabelnya akan otomatis dibuat oleh backend Sequelize pada langkah berikut).*

---

### 3. Menjalankan Backend Node.js
Buka Terminal di Android Studio atau Command Prompt / PowerShell:

```bash
# 1. Masuk ke direktori backend
cd ternak-be

# 2. Install dependensi (jika baru pertama kali)
npm install

# 3. Jalankan server backend
npm run dev
```

Jika berhasil, terminal akan menampilkan output:
```text
Server running on port 3000
Database Connected...
Database Syncronized!
```

---

### 4. Menjalankan Aplikasi Android
1. Buka folder utama project `UCP2PAM_0185` di **Android Studio**.
2. Biarkan Gradle Sync selesai secara otomatis.
3. Pilih perangkat **Android Emulator** (atau device fisik via USB Debugging).
4. Klik tombol **Run** (`Shift + F10`) di Android Studio.

---

## 📁 Struktur Direktori

```text
UCP2PAM_0185/
├── app/                  # Source code aplikasi Android (Jetpack Compose)
├── ternak-be/            # Source code REST API Backend (Node.js & Express)
├── docs/                 # File screenshot & aset dokumentasi
├── README.md             # Dokumentasi project
└── build.gradle.kts      # Konfigurasi Gradle utama
```
