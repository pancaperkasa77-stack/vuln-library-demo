# 01 — Persiapan (H-1)

Checklist singkat — centang semua sebelum hari demo:

- [ ] Login Checkmarx One berhasil & tahu **tenant** + **region**
- [ ] API Key (atau OAuth Client) milik sendiri dibuat & disimpan
- [ ] Secret sudah diisi di GitHub repo (3 untuk API Key / 4 untuk OAuth)
- [ ] Flow 1 (GitHub Import) sudah di-setup & scan pertama selesai
- [ ] Flow 2 (GitHub Actions) sudah dites sekali & scan masuk ke Checkmarx
- [ ] Aplikasi lokal jalan: http://localhost:8000 (rentan) & http://localhost:8001 (fix)
- [ ] Laporan PDF sudah pernah dicoba generate
- [ ] Data aplikasi di-reset (lihat [03 §E](03-flow-2-cicd-github-actions.md#e-menjalankan-2-versi-aplikasi-lokal-port-8000--8001))

---

## 1. Catat informasi tenant

Dari URL saat login Checkmarx One, contoh: `https://sng.ast.checkmarx.net/...`

| Region | Base URI (`CX_BASE_URI`) |
|---|---|
| US | `https://ast.checkmarx.net` |
| US2 | `https://us.ast.checkmarx.net` |
| EU | `https://eu.ast.checkmarx.net` |
| EU2 | `https://eu-2.ast.checkmarx.net` |
| Singapore | `https://sng.ast.checkmarx.net` |
| India | `https://ind.ast.checkmarx.net` |
| ANZ | `https://anz.ast.checkmarx.net` |

> Pakai bagian depan URL yang kamu lihat saat login — itu base URI kamu.
> **Tenant** = nama tenant yang kamu ketik di halaman login (`CX_TENANT`).

## 2. Buat kredensial untuk GitHub Actions

Pilih **salah satu**. Untuk tenant **NFR / dipakai bersama partner lain**, pakai **Opsi A (API Key)**.

### Opsi A — API Key (disarankan)
API Key otomatis memakai **hak akses akun user kamu**, jadi tidak perlu mengatur
Role Mapping / Groups, dan project hasil pipeline langsung terlihat di akun kamu.

1. Checkmarx One → ⚙️ **Settings** → **Identity and Access Management** → tab **API Keys**.
2. **Create API Key** → Note: `github-actions-vuln-library-demo` → isi email notifikasi kamu.
3. **Create** → **salin key** (hanya tampil sekali).

> ⚠️ **Jangan memakai API Key milik orang lain** yang sudah ada di daftar. Key terikat ke
> akun pembuatnya: kalau dicabut, pipeline kamu ikut mati, dan aktivitas tercatat atas nama mereka.

### Opsi B — OAuth Client
1. **Identity and Access Management** → tab **OAuth Clients** → **Create Client**.
2. **Client ID**: mis. `vuln-library-demo`.
3. **Role Mapping → CxONE roles**, minimal: `create-project`, `view-projects`, `update-project`,
   `view-project-params`, `create-scan`, `view-scans`, `view-results`, `view-preset`,
   (disarankan) `manage-reports`, `view-scm-configuration`. `access-iam` tidak diperlukan.
   Di tenant partner, cek apakah composite role **`partners_role`** sudah mencakup role tersebut.
4. **Groups**: masukkan **hanya** ke group perusahaan kamu (group yang sama dengan akun user kamu).
   Jangan ke group perusahaan lain / group umum seperti `TEST`.
5. Tab **Secret** → salin secret. Perhatikan **Expiration period** (mis. 100 hari).

## 3. Isi GitHub Secrets

1. Buka https://github.com/pancaperkasa77-stack/vuln-library-demo
2. Tab **Settings** (paling kanan di bar atas repo).
3. Sidebar kiri → **Secrets and variables** → **Actions**.
4. Tab **Secrets** → tombol hijau **New repository secret**.
5. Isi **Name** & **Secret** → **Add secret**. Ulangi untuk ke-4 secret:

| Name (harus persis) | Value | Opsi A (API Key) | Opsi B (OAuth) |
|---|---|---|---|
| `CX_BASE_URI` | mis. `https://sng.ast.checkmarx.net` (tanpa `/` di akhir) | ✅ | ✅ |
| `CX_TENANT` | nama tenant | ✅ | ✅ |
| `CX_API_KEY` | API Key dari langkah 2 | ✅ | – |
| `CX_CLIENT_ID` | Client ID dari langkah 2 | – | ✅ |
| `CX_CLIENT_SECRET` | Client Secret dari langkah 2 | – | ✅ |

6. Hasil akhir: 3 secret (Opsi A) atau 4 secret (Opsi B) tampil di daftar.

> Kalau `CX_API_KEY` terisi, workflow memakai API Key. Jangan isi keduanya sekaligus.

> Token GitHub yang dipakai Claude tidak punya izin mengelola secrets, jadi langkah ini
> **harus kamu lakukan sendiri** lewat UI GitHub.

### Tes kredensial
GitHub → **Actions** → **Security Scan** → **Run workflow** → branch `develop`.
Kalau step **Checkmarx One scan** berjalan (bukan warning "secrets are not configured")
dan project `vuln-library-demo-cicd` muncul di Checkmarx One → kredensial benar.

## 4. Jalankan aplikasi lokal

Jalankan 2 versi: **8000 = rentan**, **8001 = sudah fix**. Perintah lengkap ada di
[03 §E](03-flow-2-cicd-github-actions.md#e-menjalankan-2-versi-aplikasi-lokal-port-8000--8001).

Buka keduanya → login `admin` / `admin123` → pastikan katalog tampil 6 buku.

## 5. Gladi resik

Lakukan satu putaran penuh [04-skenario-demo.md](04-skenario-demo.md) tanpa penonton.
Catat berapa lama scan berjalan (biasanya 3–10 menit) supaya tahu kapan harus mulai
scan saat demo — **disarankan semua scan utama sudah selesai sebelum demo dimulai**,
dan saat demo hanya memicu 1 scan baru (Flow 2) sebagai bukti live.
