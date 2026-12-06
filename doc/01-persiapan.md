# 01 — Persiapan (H-1)

Checklist singkat — centang semua sebelum hari demo:

- [ ] Login Checkmarx One berhasil & tahu **tenant** + **region**
- [ ] OAuth Client dibuat (Client ID + Secret disimpan)
- [ ] 4 secret sudah diisi di GitHub repo
- [ ] Flow 1 (GitHub Import) sudah di-setup & scan pertama selesai
- [ ] Flow 2 (GitHub Actions) sudah dites sekali & scan masuk ke Checkmarx
- [ ] Aplikasi lokal jalan di http://localhost:8000
- [ ] Laporan PDF sudah pernah dicoba generate
- [ ] Data aplikasi di-reset (`docker compose up -d --force-recreate`)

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

## 2. Buat OAuth Client (untuk GitHub Actions)

1. Checkmarx One → ikon **Settings** (gear) → **Identity and Access Management**.
2. Menu **OAuth Clients** → **Create Client**.
3. Isi:
   - **Client ID**: `github-actions-vuln-library-demo`
   - **Roles**: pilih `ast-scanner` (minimal), atau `ast-admin` kalau tenant trial dan ingin praktis.
4. **Create** → salin **Client Secret** (hanya tampil sekali!).

> Nama menu bisa sedikit berbeda antar versi. Kalau tidak ketemu, cari "OAuth" di menu Settings.

## 3. Isi GitHub Secrets

GitHub repo → **Settings** → **Secrets and variables** → **Actions** → **New repository secret**

| Name | Value |
|---|---|
| `CX_BASE_URI` | mis. `https://sng.ast.checkmarx.net` |
| `CX_TENANT` | nama tenant |
| `CX_CLIENT_ID` | `github-actions-vuln-library-demo` |
| `CX_CLIENT_SECRET` | secret dari langkah 2 |

> Token GitHub yang dipakai Claude tidak punya izin mengelola secrets, jadi langkah ini
> **harus kamu lakukan sendiri** lewat UI GitHub.

## 4. Jalankan aplikasi lokal

```bash
cd ~/prp-lab/checkmarx-lab
git checkout develop
docker compose up -d --build
```

Buka http://localhost:8000 → login `admin` / `admin123` → pastikan katalog tampil 6 buku.

Reset data (hapus review/upload hasil latihan):

```bash
docker compose up -d --force-recreate
```

## 5. Gladi resik

Lakukan satu putaran penuh [04-skenario-demo.md](04-skenario-demo.md) tanpa penonton.
Catat berapa lama scan berjalan (biasanya 3–10 menit) supaya tahu kapan harus mulai
scan saat demo — **disarankan semua scan utama sudah selesai sebelum demo dimulai**,
dan saat demo hanya memicu 1 scan baru (Flow 2) sebagai bukti live.
