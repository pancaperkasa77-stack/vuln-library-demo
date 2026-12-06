# 03 — Flow 2: CI/CD dengan GitHub Actions

Scan dijalankan **otomatis dari pipeline**. Setiap ada **Pull Request ke `develop`** atau
**merge/push ke `develop`**, workflow `Security Scan` berjalan dan memanggil Checkmarx
lewat action resmi `checkmarx/ast-github-action`.

Dipakai untuk kriteria: **9** (scan comparison), **11** (report sebagai artifact),
**12** (integrasi CI/CD + PR decoration).

## Alur demo

```
① develop (versi rentan) ── Run workflow ─────► Scan #1 (baseline) → temuan SQL Injection
② fix/sql-injection ── PR ke develop ─────────► Scan PR + komentar hasil scan di PR
③ Merge PR ke develop ────────────────────────► Scan #2 → comparison: Fixed / New / Recurrent
④ Bukti di aplikasi lokal:
     http://localhost:8000  = versi rentan (develop sebelum fix) → SQL Injection BERHASIL
     http://localhost:8001  = versi fix (fix/sql-injection)       → SQL Injection GAGAL
```

Semua scan Flow 2 masuk ke project Checkmarx **`vuln-library-demo-cicd`**.

---

## A. Isi workflow

File: `.github/workflows/security-scan.yml`

| Bagian | Isi | Penjelasan |
|---|---|---|
| Trigger | `push` ke `develop`, `pull_request` ke `develop`, `workflow_dispatch` | Merge ke develop = push → scan otomatis |
| Cek kredensial | `CX_API_KEY` **atau** `CX_CLIENT_ID`+`CX_CLIENT_SECRET`; kalau belum ada → hanya warning | Pipeline tidak merah sebelum setup |
| Checkmarx One scan | `checkmarx/ast-github-action@main` | Scan semua engine yang aktif di lisensi |
| `project_name` | `vuln-library-demo-cicd` | Project terpisah dari Flow 1 |
| `branch` | nama branch PR / develop | Scan tercatat per branch |
| PR decoration | `github_token`, `repo_name`, `namespace`, `pr_number` | Komentar hasil scan di PR |
| `--tags cicd,github-actions` | Tag scan | Terlihat jelas scan berasal dari pipeline |
| Upload SARIF | `github/codeql-action/upload-sarif` | Temuan juga tampil di tab **Security → Code scanning** GitHub |
| Upload artifact | `security-scan-report` | Report HTML/SARIF bisa diunduh dari halaman run |

## B. Isi branch `fix/sql-injection`

| File | Perubahan | Efek di comparison |
|---|---|---|
| `AuthController.java` | Login pakai parameterized query (`?`) | SQLi login → **Fixed** |
| `BookController.java` | Search pakai `LIKE ?`; detail pakai `id` bertipe `int` + `?` | SQLi search & detail → **Fixed** |
| `ReviewController.java` | Insert review pakai `?`, `id`/`rating` bertipe `int` | SQLi insert → **Fixed** |
| `ProfileController.java` | Fitur baru **Reset password** dengan `java.util.Random` | Insecure Randomness → **New** |
| Lainnya (XSS, Command Injection, Path Traversal, dll.) | Tidak diubah | **Recurrent** |

---

## C. Setup (sekali saja)

1. Buat API Key & isi secret GitHub — lihat [01-persiapan.md §2–3](01-persiapan.md#2-buat-kredensial-untuk-github-actions).
2. Jalankan kedua versi aplikasi lokal — lihat [§E](#e-menjalankan-2-versi-aplikasi-lokal-port-8000--8001).
3. **Gladi resik** satu kali seluruh langkah §D, lalu kembalikan `develop` ke kondisi awal (§F).

> Kalau step scan gagal karena nama input action berbeda/berubah, cek README action di
> https://github.com/Checkmarx/ast-github-action, atau minta Claude membaca log run-nya
> (`gh run view --log-failed`).

### (Opsional) Lindungi branch `develop`
GitHub → **Settings** → **Branches** → **Add rule** → `develop`:
- ✅ Require a pull request before merging
- ✅ Require status checks to pass → pilih **scan**

Ini memperlihatkan konsep *security gate*: PR tidak bisa di-merge sebelum scan selesai.

---

## D. Saat demo (live)

### D1. Scan #1 — baseline `develop` (versi rentan)
1. GitHub → tab **Actions** → **Security Scan** → **Run workflow** → branch **`develop`** → **Run workflow**.
   (Terminal: `gh workflow run security-scan.yml --ref develop -R pancaperkasa77-stack/vuln-library-demo`)
2. Klik run → tunjukkan log step **Checkmarx One scan**.
3. Setelah selesai → Checkmarx One → project **`vuln-library-demo-cicd`** → scan branch `develop`
   → tab **SAST** → filter **SQL Injection** → tunjukkan 4 lokasi:
   `AuthController`, `BookController` (search & detail), `ReviewController`.

> Scan butuh beberapa menit. **Disarankan Scan #1 dijalankan sebelum demo dimulai**, saat demo
> cukup tunjukkan run yang sudah selesai dan hasilnya.

### D2. Buktikan celahnya di aplikasi (port 8000)
Buka http://localhost:8000:

| Uji | Input | Hasil di :8000 |
|---|---|---|
| Login | Username `admin' --`, password bebas | ✅ Masuk tanpa password |
| Search | `' UNION SELECT id, username, password, 0, role FROM users --` | ✅ Hash password user tampil |
| Detail | `/books/0 OR id=3` | ✅ Buku #3 tampil |
| Review | Comment `test'` | ✅ Error 500 (query rusak) |

### D3. Buat Pull Request fix
1. GitHub → **Pull requests** → **New pull request**.
2. **base: `develop`** ← **compare: `fix/sql-injection`** → judul `Use parameterized queries and add password reset` → **Create pull request**.
3. Tunjukkan tab **Files changed** — query string diganti `?`.

Atau terminal:

```bash
gh pr create -R pancaperkasa77-stack/vuln-library-demo \
  --base develop --head fix/sql-injection \
  --title "Use parameterized queries and add password reset" \
  --body "Fix SQL injection in login, search, book detail and reviews. Add password reset."
```

### D4. Scan saat PR + PR decoration
- Halaman PR → check **Security Scan / scan** berjalan → klik **Details** untuk log.
- Setelah selesai, komentar Checkmarx muncul di tab **Conversation** PR berisi ringkasan
  temuan dan link ke Checkmarx One.
- 🗣️ *"Developer langsung melihat dampak keamanan perubahannya sebelum merge."*

### D5. Merge → Scan #2
- **Merge pull request** → **Confirm merge**.
- Tab **Actions** → run baru **Security Scan** (event **push** di `develop`) berjalan otomatis.
- 🗣️ *"Begitu kode masuk ke develop, pipeline otomatis scan ulang."*

### D6. Scan Comparison
Checkmarx One → project **`vuln-library-demo-cicd`** → **Scans** → pilih Scan #2 →
**Compare** dengan Scan #1 (atau lihat kolom **Status** pada hasil scan):

| Status | Temuan |
|---|---|
| **Fixed / Resolved** | SQL Injection di login, search, detail buku, insert review |
| **New** | Insecure Randomness di `ProfileController` (reset password) |
| **Recurrent** | XSS, Command Injection, Path Traversal, SSRF, XXE, dll. |

🗣️ *"Comparison menunjukkan apa yang berhasil diperbaiki, apa yang baru masuk, dan apa
yang masih tersisa — tanpa membandingkan manual."*

### D7. Buktikan fix di aplikasi (port 8001)
Ulangi uji D2 di http://localhost:8001:

| Uji | Hasil di :8000 (rentan) | Hasil di :8001 (fix) |
|---|---|---|
| Login `admin' --` | Masuk | ❌ "Invalid username or password" |
| Search UNION | Hash bocor | ❌ "0 results" |
| `/books/0 OR id=3` | Buku #3 tampil | ❌ Error 400 (ID harus angka) |
| Review `test'` | Error 500 | ✅ Tersimpan sebagai teks biasa |
| Login normal `admin`/`admin123` | Masuk | Masuk (fitur tetap jalan) |

Bonus: di :8001 buka **Profile** → tombol **Reset password** (fitur baru yang menjadi temuan **New**).

### D8. Report dari pipeline
- Halaman run Actions → **Artifacts** → unduh **security-scan-report**.
- GitHub → tab **Security** → **Code scanning** → temuan dari SARIF.

---

## E. Menjalankan 2 versi aplikasi lokal (port 8000 & 8001)

Prasyarat: **Docker Desktop** sudah jalan (status *Engine running*). Semua perintah
di bawah dijalankan di **PowerShell**. Repo lokal ada di `D:\prp-ai\checkmarx_lab`.

Versi fix dijalankan dari **git worktree** (`.worktrees/fixed`, tidak ikut ter-push).

Versi rentan (port 8000) — dibuild dari `main`, karena `develop` sudah berisi fix:

```powershell
cd D:\prp-ai\checkmarx_lab
git checkout main
docker compose -p pustakaku-vuln up -d --build
```

Versi fix (port 8001):

```powershell
cd D:\prp-ai\checkmarx_lab
git worktree add .worktrees/fixed fix/sql-injection     # sekali saja; lewati jika sudah ada
cd .worktrees\fixed
$env:APP_PORT="8001"; $env:IMAGE_TAG="fixed"
docker compose -p pustakaku-fixed up -d --build
Remove-Item Env:APP_PORT, Env:IMAGE_TAG
```

| URL | Versi | Compose project |
|---|---|---|
| http://localhost:8000 | Rentan (`main`) | `pustakaku-vuln` |
| http://localhost:8001 | Fix (`fix/sql-injection`) | `pustakaku-fixed` |

Setelah laptop restart: buka Docker Desktop dulu, lalu jalankan lagi perintah
`up -d` di atas **tanpa** `--build` (image sudah ada, start ±30 detik).

Reset data (setelah latihan):

```powershell
cd D:\prp-ai\checkmarx_lab; docker compose -p pustakaku-vuln up -d --force-recreate
cd D:\prp-ai\checkmarx_lab\.worktrees\fixed; $env:APP_PORT="8001"; $env:IMAGE_TAG="fixed"; docker compose -p pustakaku-fixed up -d --force-recreate; Remove-Item Env:APP_PORT, Env:IMAGE_TAG
```

Mematikan keduanya:

```powershell
cd D:\prp-ai\checkmarx_lab; docker compose -p pustakaku-vuln down
cd D:\prp-ai\checkmarx_lab\.worktrees\fixed; docker compose -p pustakaku-fixed down
```

> Port 8000 tetap menjalankan versi rentan walaupun `develop` di GitHub sudah di-merge —
> container lokal tidak otomatis ter-update. Jangan `git pull` + rebuild stack 8000 sebelum demo selesai.

---

## F. Mengulang demo (kembalikan `develop` ke versi rentan)

Setelah PR di-merge, `develop` berisi fix. Untuk gladi ulang:

```powershell
cd D:\prp-ai\checkmarx_lab
git fetch origin
git checkout develop; git reset --hard origin/main; git push --force-with-lease origin develop
git checkout main
```

`main` tetap versi rentan, jadi `develop` kembali sama dengan `main`. Branch
`fix/sql-injection` tidak berubah dan bisa dipakai untuk PR baru. (Atau minta Claude.)
