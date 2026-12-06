# 03 — Flow 2: CI/CD dengan GitHub Actions

Scan dijalankan **dari dalam pipeline**. Setiap ada **Pull Request ke `develop`** atau
**merge/push ke `develop`**, workflow `Security Scan` berjalan dan memanggil Checkmarx
lewat action resmi `checkmarx/ast-github-action`.

Dipakai untuk kriteria: **9** (scan comparison), **11** (report sebagai artifact),
**12** (integrasi CI/CD + PR decoration).

```
feature/account-improvements ──PR──► develop ──merge──► develop
         │                              │                  │
         └──────── Actions: Security Scan (pull_request) ──┘── Actions: Security Scan (push)
                              │
                              ▼
                 Checkmarx One · project: vuln-library-demo-cicd
```

---

## A. Isi workflow

File: `.github/workflows/security-scan.yml` (sudah ada di `main` & `develop`)

| Bagian | Isi | Penjelasan |
|---|---|---|
| Trigger | `push` ke `develop`, `pull_request` ke `develop`, `workflow_dispatch` | Merge ke develop = push → scan |
| Cek kredensial | Kalau secret belum diisi → hanya warning, tidak gagal | Supaya pipeline tidak merah sebelum setup |
| Checkmarx One scan | `checkmarx/ast-github-action@main` | Scan semua engine yang aktif di lisensi |
| `project_name` | `vuln-library-demo-cicd` | Project terpisah dari Flow 1 → mudah dibedakan saat demo |
| `branch` | nama branch PR / develop | Scan tercatat per branch |
| PR decoration | `github_token`, `repo_name`, `namespace`, `pr_number` | Komentar hasil scan di PR |
| `--tags cicd,github-actions` | Tag scan | Terlihat jelas scan berasal dari pipeline |
| Upload SARIF | `github/codeql-action/upload-sarif` | Temuan juga tampil di tab **Security → Code scanning** GitHub |
| Upload artifact | `security-scan-report` | Report HTML/SARIF bisa diunduh dari halaman run |

> Workflow ini **sudah dites**: push ke `develop` memicu run *Security Scan* dan selesai
> hijau dengan warning "Scanner secrets are not configured" (karena secrets belum diisi).

---

## B. Setup (sekali saja)

1. Pastikan 4 secret sudah diisi — lihat [01-persiapan.md §3](01-persiapan.md#3-isi-github-secrets).
2. Jalankan workflow manual sekali untuk memastikan kredensial benar:
   - GitHub → tab **Actions** → **Security Scan** → **Run workflow** → branch `develop` → **Run**.
   - Atau terminal: `gh workflow run security-scan.yml --ref develop -R pancaperkasa77-stack/vuln-library-demo`
3. Tunggu run selesai → step **Checkmarx One scan** hijau.
4. Checkmarx One → **Projects** → project **`vuln-library-demo-cicd`** muncul otomatis
   dengan 1 scan di branch `develop`. **Ini baseline untuk scan comparison.**

> Kalau step scan gagal karena nama input action berbeda/berubah, cek README action di
> https://github.com/Checkmarx/ast-github-action dan sesuaikan; atau minta Claude
> membaca log run-nya (`gh run view --log-failed`).

### (Opsional) Lindungi branch `develop`
GitHub → **Settings** → **Branches** → **Add rule** → `develop`:
- ✅ Require a pull request before merging
- ✅ Require status checks to pass → pilih **scan**

Ini memperlihatkan konsep *security gate*: PR tidak bisa di-merge sebelum scan selesai.

---

## C. Saat demo (live) — PR → scan → merge → scan

Branch `feature/account-improvements` sudah disiapkan berisi:

| Perubahan | Efek di hasil scan |
|---|---|
| Query login diubah ke parameterized query | SQL Injection di login → **Resolved / Fixed** |
| `th:utext` → `th:text` di halaman hasil pencarian | Reflected XSS → **Resolved / Fixed** |
| Fitur baru **Reset password** (token `java.util.Random` + query digabung string) | **New**: Insecure Randomness & SQL Injection |
| Celah lain tidak disentuh | **Recurrent** |

### C1. Buat Pull Request
1. GitHub → **Pull requests** → **New pull request**.
2. **base: `develop`** ← **compare: `feature/account-improvements`**.
3. Judul: `Improve account security and add password reset` → **Create pull request**.

Atau terminal:

```bash
gh pr create -R pancaperkasa77-stack/vuln-library-demo \
  --base develop --head feature/account-improvements \
  --title "Improve account security and add password reset" \
  --body "Fix login query, escape search keyword, add password reset."
```

### C2. Tunjukkan pipeline berjalan
- Di halaman PR, bagian bawah → check **Security Scan / scan** sedang *in progress*.
- Klik **Details** → tampilkan log step **Checkmarx One scan** (CLI sedang upload & scan).

### C3. PR Decoration
- Setelah selesai, komentar Checkmarx muncul di tab **Conversation** PR berisi ringkasan
  temuan **New / Fixed** dan link ke Checkmarx One.
- *"Developer langsung melihat dampak keamanan perubahan kodenya sebelum merge."*

### C4. Merge ke develop
- Klik **Merge pull request** → **Confirm merge**.
- Tab **Actions** → run baru **Security Scan** dengan event **push** di `develop` berjalan.
- *"Begitu kode masuk ke develop, pipeline otomatis scan ulang."*

### C5. Lihat di Checkmarx One
- Project **`vuln-library-demo-cicd`** → **Scans** → ada scan baru bertag `cicd`, `github-actions`.
- Lanjut ke kriteria **9 (Scan Comparison)** di [04-skenario-demo.md](04-skenario-demo.md#9--scan-comparison).

### C6. Report dari pipeline
- Halaman run Actions → bagian **Artifacts** → unduh **security-scan-report**
  (berisi `cx_result.sarif` & ringkasan HTML).
- GitHub → tab **Security** → **Code scanning** → temuan dari SARIF tampil di GitHub.

---

## D. Mengulang demo

Setelah PR di-merge, `develop` sudah berisi perubahan. Untuk mengulang dari awal:

```bash
cd ~/prp-lab/checkmarx-lab
git fetch origin
git checkout develop && git reset --hard origin/main && git push --force-with-lease origin develop
```

Branch `feature/account-improvements` bisa dipakai lagi untuk PR baru.
(Atau minta Claude yang menyiapkannya.)
