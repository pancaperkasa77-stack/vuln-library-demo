# 06 — Troubleshooting

## Aplikasi lokal

| Masalah | Solusi |
|---|---|
| `localhost:8000` tidak bisa dibuka | `docker compose ps` → semua harus *Up*. Kalau tidak: `docker compose up -d` |
| Tampilan masih versi lama | Hard refresh **Ctrl+F5** |
| Build Java lama / gagal `SSL peer shut down` | Koneksi ke Maven Central putus-putus. Ulangi `docker compose build core-java` — cache Maven tersimpan, tiap percobaan melanjutkan unduhan |
| Data review/upload hasil latihan masih ada | `docker compose up -d --force-recreate` |
| Login gagal | Pastikan kolom **Username** terisi (bukan hanya placeholder). Akun: `admin`/`admin123` |

## Flow 1 — Direct Integration

| Masalah | Solusi |
|---|---|
| Push tidak memicu scan | GitHub → Settings → Webhooks → cek *Recent Deliveries*. Pastikan branch `main` dipilih di setting project Checkmarx |
| Satu push memicu 2 scan | `develop` ikut dipilih di Flow 1. Hapus `develop` dari branch list project Flow 1 |
| PR tidak dikomentari | Pull Request Decoration harus ON; PR decoration Flow 1 hanya untuk PR ke branch yang dipantau (`main`) |

## Flow 2 — GitHub Actions

| Masalah | Solusi |
|---|---|
| Run hijau tapi tidak ada scan | Secrets belum diisi → lihat warning di run. Isi 4 secret (lihat 01 §3) |
| Error autentikasi (401/invalid client) | Cek `CX_BASE_URI` sesuai region, `CX_TENANT` benar, OAuth client punya role scanner |
| Error input action tidak dikenal | Cek README https://github.com/Checkmarx/ast-github-action, sesuaikan input di `security-scan.yml` |
| Upload SARIF gagal | Tidak fatal (`continue-on-error`). Pastikan repo public atau GitHub Advanced Security aktif |
| Komentar PR tidak muncul | Pastikan permission `pull-requests: write` & PR berasal dari repo yang sama (bukan fork) |

Melihat log run yang gagal dari terminal:

```bash
gh run list -R pancaperkasa77-stack/vuln-library-demo --limit 5
gh run view <RUN_ID> -R pancaperkasa77-stack/vuln-library-demo --log-failed
```

## VS Code tidak bisa connect ke WSL (error 1006)

1. Klik **Update** di VS Code → restart.
2. Terminal Ubuntu: `rm -rf ~/.vscode-server/bin`
3. `cd ~/prp-lab/checkmarx-lab && code .`
4. Masih gagal → PowerShell: `wsl --shutdown`, lalu ulangi langkah 3.

## Git / GitHub

| Masalah | Solusi |
|---|---|
| `gnutls_handshake() failed` saat push | Jaringan putus-putus, ulangi `git push` |
| Ingin mengembalikan `develop` seperti `main` | Lihat 03 §D |
| Contributors menampilkan "claude" | Commit berisi trailer `Co-Authored-By: Claude`. Commit baru dari kamu sendiri tidak akan menampilkannya |
