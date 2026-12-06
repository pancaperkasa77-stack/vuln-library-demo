# 06 — Troubleshooting

## Aplikasi lokal

| Masalah | Solusi |
|---|---|
| `docker` tidak dikenal / `cannot connect to the Docker daemon` | Buka **Docker Desktop** dan tunggu *Engine running*. Kalau perintah `docker` belum dikenal setelah install, tutup lalu buka lagi PowerShell |
| `localhost:8000` / `8001` tidak bisa dibuka | `docker ps` → gateway harus *Up*. Kalau gateway *Exited*: `docker compose -p pustakaku-vuln up -d --force-recreate gateway` (untuk 8001: dari `.worktrees\fixed`, `$env:APP_PORT="8001"; $env:IMAGE_TAG="fixed"; docker compose -p pustakaku-fixed up -d --force-recreate gateway`) |
| Tampilan masih versi lama | Hard refresh **Ctrl+F5** |
| Build Java lama / gagal `SSL peer shut down` | Koneksi ke Maven Central putus-putus. Ulangi `docker compose build core-java` — cache Maven tersimpan, tiap percobaan melanjutkan unduhan |
| Data review/upload hasil latihan masih ada | `docker compose up -d --force-recreate` |
| Login gagal | Pastikan kolom **Username** terisi (bukan hanya placeholder). Akun: `admin`/`admin123` |

## Flow 1 — Direct Integration

| Masalah | Solusi |
|---|---|
| Push ke `main` tidak memicu scan | **Normal** — Scan Trigger sengaja OFF. Jalankan scan manual dengan **Run Scan** |
| Push ke `main` malah memicu scan | Scan Trigger masih ON → matikan di setting project/integrasi Checkmarx |
| Run Scan gagal mengambil code | Cek koneksi GitHub di Checkmarx (authorize ulang GitHub App/OAuth) & branch `main` terpilih |
| Satu push ke `develop` memicu 2 scan | Scan Trigger Flow 1 ON dan `develop` ikut dipilih. Matikan trigger / hapus `develop` |

## Flow 2 — GitHub Actions

| Masalah | Solusi |
|---|---|
| Run hijau tapi tidak ada scan | Secrets belum diisi → lihat warning di run. Isi secret (lihat 01 §3) |
| Error autentikasi pakai API Key | Pastikan key milik akun kamu & belum expired; `CX_BASE_URI` & `CX_TENANT` sesuai |
| Project pipeline tidak terlihat di akun kamu (OAuth) | OAuth client belum masuk group yang sama dengan akun kamu → atur **Groups** atau pindah ke API Key |
| Error autentikasi (401/invalid client) | Cek `CX_BASE_URI` sesuai region, `CX_TENANT` benar, OAuth client punya role scanner |
| Error input action tidak dikenal | Cek README https://github.com/Checkmarx/ast-github-action, sesuaikan input di `security-scan.yml` |
| Upload SARIF gagal | Tidak fatal (`continue-on-error`). Pastikan repo public atau GitHub Advanced Security aktif |
| Komentar PR tidak muncul | Pastikan permission `pull-requests: write` & PR berasal dari repo yang sama (bukan fork) |

Melihat log run yang gagal dari terminal:

```bash
gh run list -R pancaperkasa77-stack/vuln-library-demo --limit 5
gh run view <RUN_ID> -R pancaperkasa77-stack/vuln-library-demo --log-failed
```

## Membuka project di VS Code

Repo ada langsung di Windows, tidak perlu WSL: **File → Open Folder** →
`D:\prp-ai\checkmarx_lab`, atau dari PowerShell: `code D:\prp-ai\checkmarx_lab`.

## Git / GitHub

| Masalah | Solusi |
|---|---|
| `gnutls_handshake() failed` saat push | Jaringan putus-putus, ulangi `git push` |
| Ingin mengembalikan `develop` seperti `main` | Lihat 03 §D |
| Contributors menampilkan "claude" | Commit berisi trailer `Co-Authored-By: Claude`. Commit baru dari kamu sendiri tidak akan menampilkannya |
