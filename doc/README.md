# 📘 Panduan Demo Checkmarx One — PustakaKu

## Urutan baca

| File | Isi | Kapan dipakai |
|---|---|---|
| [01-persiapan.md](01-persiapan.md) | Setup Checkmarx One, OAuth client, GitHub secrets, cek aplikasi lokal | H-1 / sebelum demo |
| [02-flow-1-direct-integration.md](02-flow-1-direct-integration.md) | Flow 1: Checkmarx terhubung langsung ke repo GitHub, scan **manual** dari branch `main` | Setup + saat demo |
| [03-flow-2-cicd-github-actions.md](03-flow-2-cicd-github-actions.md) | Flow 2: scan lewat GitHub Actions saat merge ke `develop` | Setup + saat demo |
| [04-skenario-demo.md](04-skenario-demo.md) | **Skrip demo live** urut kriteria 1–14 (apa yang diklik & diucapkan) | Saat demo |
| [05-cara-test-kerentanan.md](05-cara-test-kerentanan.md) | Daftar celah + cara membuktikannya di aplikasi | Saat demo / Q&A |
| [06-troubleshooting.md](06-troubleshooting.md) | Masalah umum & solusinya | Kalau ada kendala |

## Gambaran besar

```
                         ┌──────────────── FLOW 1: DIRECT (manual) ───────┐
                         │                                                │
 Run Scan di Checkmarx ──► ambil code GitHub ──► Checkmarx One            │
 (push ke main TIDAK     │  branch main          project: vuln-library-   │
  memicu scan)           │                                demo          │
                         └────────────────────────────────────────────────┘

                         ┌──────────────── FLOW 2: CI/CD (otomatis) ──────┐
                         │                                                │
 merge / PR ke develop ──► GitHub Actions ──► Checkmarx CLI (action)      │
                         │  security-scan.yml  project: vuln-library-     │
                         │                              demo-cicd         │
                         └────────────────────────────────────────────────┘
```

## Kondisi repo saat ini

| Item | Nilai |
|---|---|
| Repo | https://github.com/pancaperkasa77-stack/vuln-library-demo (public) |
| `main` | Baseline aplikasi + workflow. Dipakai **Flow 1** (scan manual, push tidak memicu scan) |
| `develop` | Sama dengan `main`. Dipakai **Flow 2** (scan otomatis saat merge/PR ke sini) |
| `fix/sql-injection` | Branch untuk demo Flow 2: **4 SQL Injection diperbaiki** + 1 celah baru (Insecure Randomness) |
| Workflow | `.github/workflows/security-scan.yml` — trigger: push & PR ke `develop`, manual |

## File pendukung

| File | Kegunaan |
|---|---|
| [files/xxe.xml](files/xxe.xml) | Upload di menu **Import** untuk membuktikan XXE |
| [files/books.xml](files/books.xml) | File import normal (contoh fitur berjalan wajar) |

## Akun aplikasi

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | Admin |
| `budi` | `budi123` | Member |

Aplikasi lokal:
- http://localhost:8000 — versi **rentan** (`develop`)
- http://localhost:8001 — versi **fix** (`fix/sql-injection`)

Cara menjalankan keduanya: [03 §E](03-flow-2-cicd-github-actions.md#e-menjalankan-2-versi-aplikasi-lokal-port-8000--8001)
