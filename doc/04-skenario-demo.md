# 04 — Skrip Demo Live (Kriteria 1–14)

Urutan mengikuti form penilaian (nomor 9 dilanjutkan nomor 11).
Kolom 🗣️ = kalimat yang bisa diucapkan. Estimasi total: **35–45 menit**.

## Sebelum mulai (±10 menit sebelum demo)

| Tab browser | Isi |
|---|---|
| Tab 1 | Aplikasi http://localhost:8000 (sudah login `admin`) |
| Tab 2 | GitHub repo `vuln-library-demo` |
| Tab 3 | Checkmarx One → project **Flow 1** (`.../vuln-library-demo`) — scan terakhir sudah *Completed* |
| Tab 4 | Checkmarx One → project **Flow 2** (`vuln-library-demo-cicd`) — baseline `develop` sudah *Completed* |
| Terminal | `cd ~/prp-lab/checkmarx-lab` |

Pastikan juga: data aplikasi sudah di-reset, PR demo **belum** dibuat, ZIP sudah ada.

---

## Pembuka (2 menit) — perkenalkan aplikasi

1. Tab 1: tunjukkan **PustakaKu** — login, katalog, detail buku, review, covers, admin.
2. 🗣️ *"Ini aplikasi perpustakaan sederhana dengan dua service: Java Spring Boot dan
   Python Flask, di-deploy dengan Docker, Kubernetes, dan Terraform. Kita akan lihat
   bagaimana Checkmarx One menemukan risiko di kode, dependency, secrets, container,
   dan infrastruktur."*
3. Opsional: buktikan 1 celah secara live — Login dengan username `admin' --` →
   langsung masuk. 🗣️ *"Celah seperti ini yang akan kita temukan otomatis."*

---

## 1 — Source Code Scanning
**Flow 1 + ZIP** · detail: [02-flow-1-direct-integration.md](02-flow-1-direct-integration.md)

1. **Dari repository:** Tab 3 → **Run Scan** dari repository branch `main` → scan baru
   *Running*. 🗣️ *"Checkmarx mengambil code langsung dari GitHub — tanpa pipeline,
   bisa dijalankan tim security kapan saja."*
2. **Upload ZIP:** project `vuln-library-demo-zip` → tunjukkan **New Scan → Upload File**.
   Buka hasil scan ZIP yang sudah selesai.

## 2 — Language Support
1. Tab 3 → buka scan terakhir → **Overview / Scan summary**.
2. Tunjukkan bagian **Languages**: Java, Python, HTML/JavaScript, plus file IaC
   (Dockerfile, YAML, Terraform).
3. 🗣️ *"Satu scan mencakup multi-bahasa dalam satu repository."*

## 3 — Vulnerability Detection
1. Tab 3 → hasil scan → tab **SAST**.
2. Filter / group by **Query (Vulnerability type)**. Tunjukkan minimal:

| Jenis | Lokasi |
|---|---|
| SQL Injection | `AuthController.java`, `BookController.java`, `ReviewController.java` |
| XSS (Reflected & Stored) | `books.html`, `book.html` |
| Command Injection | `report-python/app.py` (`/admin/ping`) |
| Path Traversal | `report-python/app.py` (`/covers/download`) |
| Hardcoded Credentials | `AppSecrets.java`, `app.py`, `application.properties` |
| Lainnya | XXE, SSRF, SSTI, Open Redirect, Unsafe YAML, Weak Hash (MD5) |

3. Opsional: buka tab **Secrets / Secret Detection** → `.env`, password di config.

## 4 — Severity Classification
1. Masih di hasil scan → filter **Severity**: Critical → High → Medium → Low → Info.
2. Tunjukkan grafik/hitungan per severity di Overview.
3. 🗣️ *"Tim bisa fokus memperbaiki Critical dan High lebih dulu."*

## 5 — Vulnerability Details
1. Klik satu temuan **SQL Injection** di `BookController.java` (pencarian buku).
2. Tunjukkan:
   - **File & nomor baris**
   - **Attack Vector / Data Flow**: dari `@RequestParam q` (source) → `jdbc.queryForList(sql)` (sink)
   - **Description / Risk**
   - **Recommendation / Remediation** (tab *Learn More* / *Remediation Advice*) + contoh kode aman
3. Opsional: tab **Codebashing** (jika tersedia) — materi belajar developer.

## 6 — Best Fix Location
1. Di hasil SAST, buka tampilan **Best Fix Location** (ikon/menu di sebelah list temuan,
   atau grafik di Overview).
2. Tunjukkan satu titik kode yang bila diperbaiki menutup **beberapa temuan sekaligus**
   (mis. variabel `q`/`sql` di `BookController.search()`).
3. 🗣️ *"Developer tidak perlu memperbaiki 5 tempat — cukup 1 titik paling efektif."*

## 7 — False Positive Management
1. Cari temuan SQL Injection yang menunjuk ke parameter **`sort` / `orderBy`** di
   `BookController.search()`.
2. Jelaskan: nilai `sort` **sudah divalidasi whitelist** (`title`, `author`, `year`)
   sebelum digabung ke query → bukan celah nyata.
   ```java
   String orderBy = SORT_COLUMNS.contains(sort) ? sort : "title";
   ```
3. Ubah **State** → **Not Exploitable**, isi komentar:
   `Value validated against whitelist SORT_COLUMNS before concatenation.`
4. Tunjukkan temuan tidak lagi dihitung di total & histori perubahan tercatat.

> Kalau Checkmarx tidak melaporkan `sort` (karena engine sudah mengenali whitelist),
> pakai temuan lain yang kamu anggap tidak relevan, mis. *Hardcoded Password* di
> `data.sql` (hash data seed untuk testing).

## 8 — Vulnerability Triage
Demokan perubahan state pada beberapa temuan:

| Temuan | State | Komentar contoh |
|---|---|---|
| SQL Injection login (`AuthController`) | **Confirmed** | Reproduced with `admin' --` |
| Command Injection (`/admin/ping`) | **Urgent** | Remote code execution as root |
| Open Redirect (`next`) | **Proposed Not Exploitable** | Only internal links used — needs review |
| Temuan `sort` (dari no. 7) | **Not Exploitable** | Whitelisted |

Tunjukkan juga ubah **Severity** manual & assign/ comment (jika tersedia).

## 9 — Scan Comparison
**Flow 2** · detail: [03-flow-2-cicd-github-actions.md §C](03-flow-2-cicd-github-actions.md#c-saat-demo-live--pr--scan--merge--scan)

1. Buat PR `feature/account-improvements` → `develop` (Tab 2).
2. Tunjukkan Actions berjalan → tunggu selesai (sambil menjelaskan perubahan di PR).
3. Tab 4 → project `vuln-library-demo-cicd` → **Scans** → pilih scan baru →
   **Compare** dengan scan baseline `develop` (atau lihat kolom **Status** di hasil scan).
4. Tunjukkan:

| Status | Temuan |
|---|---|
| **New** | Insecure Randomness & SQL Injection di fitur Reset Password (`ProfileController`) |
| **Fixed / Resolved** | SQL Injection login, Reflected XSS pencarian |
| **Recurrent** | Sisanya (Command Injection, Path Traversal, dll.) |

> Saat menunggu scan, lanjutkan ke no. 11 atau 13 memakai project Flow 1 supaya tidak ada waktu kosong.

## 11 — Security Reporting
1. Tab 3 → scan → **Generate Report / Export** → pilih **PDF** → pilih section
   (Executive summary, SAST, SCA, dll.) → unduh & buka.
2. Tunjukkan format lain: CSV/JSON/SARIF (jika tersedia).
3. Dari Flow 2: halaman run GitHub Actions → **Artifacts → security-scan-report**.

## 12 — CI/CD Integration
1. Tab 2 → PR yang dibuat di no. 9 → tunjukkan:
   - Check **Security Scan** di PR
   - **Komentar PR decoration** Checkmarx
2. **Merge pull request** → tab **Actions** → run baru (event *push* ke `develop`).
3. Tunjukkan file `.github/workflows/security-scan.yml` singkat.
4. 🗣️ *"Dua pola integrasi: langsung ke repository (Flow 1) untuk scan on-demand tanpa
   mengubah pipeline, dan via CI/CD (Flow 2) yang otomatis scan setiap kali kode
   di-merge ke develop. Pola yang sama tersedia untuk GitLab."*

## 13 — Dashboard & Analytics
1. Checkmarx One → **Dashboard** / **Analytics**.
2. Tunjukkan: total vulnerability per severity, per engine, **tren** antar scan,
   status remediation (To verify / Confirmed / Not Exploitable / Fixed), MTTR jika ada.
3. Filter ke project demo.

## 14 — SCA
1. Tab 3 → scan → tab **SCA**.
2. Tunjukkan:

| Package | Ecosystem | Sorotan |
|---|---|---|
| `log4j-core 2.14.1` | Maven | **Log4Shell** CVE-2021-44228 (Critical) |
| `commons-text 1.9` | Maven | **Text4Shell** CVE-2022-42889 |
| `commons-collections 3.2.1` | Maven | Deserialization |
| `PyYAML 5.3` | PyPI | Arbitrary code execution |
| `Flask 0.12.2`, `Jinja2 2.10`, `Werkzeug 0.14.1` | PyPI | Beberapa CVE |

3. Klik `log4j-core` → tunjukkan **CVE detail, CVSS, versi aman yang direkomendasikan**,
   **direct vs transitive**, dan **License** info.
4. Opsional: **Exploitable Path** (apakah fungsi rentan benar-benar dipanggil kode) &
   **SBOM export**.
5. Bonus: tab **Container Security** (`python:3.6`, `openjdk:8u212`, `nginx:1.19`) &
   **IaC Security** (privileged container, S3 public, SSH 0.0.0.0/0).

---

## Penutup (2 menit)
🗣️ *"Dalam satu platform kita sudah lihat SAST, SCA, Secrets, Container, dan IaC —
terintegrasi langsung ke GitHub maupun lewat CI/CD, dengan triage, perbandingan scan,
reporting, dan dashboard untuk monitoring."*

## Setelah demo
```bash
docker compose up -d --force-recreate     # reset data aplikasi
```
Reset `develop` bila ingin mengulang: lihat [03 §D](03-flow-2-cicd-github-actions.md#d-mengulang-demo).
