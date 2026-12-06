# 02 — Flow 1: Direct Integration (Checkmarx ⇄ GitHub)

Checkmarx One terhubung langsung ke repo lewat **GitHub App / OAuth**, lalu mengambil
source code dari branch `main` **langsung dari GitHub**. Tidak perlu pipeline / YAML.

Di demo ini **Scan Trigger (push/PR) sengaja dimatikan**:

| | Flow 1 — Direct | Flow 2 — CI/CD |
|---|---|---|
| Cara memicu scan | **Manual** dari Checkmarx One (Run Scan dari repo) | **Otomatis** saat merge / PR ke `develop` |
| Branch | `main` | `develop` |
| Push ke `main` | ❌ tidak memicu scan | – |
| Project | `pancaperkasa77-stack/vuln-library-demo` (hasil import) | `vuln-library-demo-cicd` |

Dengan begitu, **satu-satunya scan otomatis berasal dari GitHub Actions** (Flow 2), dan
penonton bisa melihat perbedaan jelas antara scan on-demand dan scan di pipeline.

Dipakai untuk kriteria: **1** (scan dari repository & upload ZIP), dan sebagai
**baseline** untuk kriteria 2–8, 11, 13, 14.

```
Checkmarx One ── Run Scan (manual) ──► ambil code dari GitHub (branch main)
                                         └─ project: vuln-library-demo
```

---

## A. Setup (sekali saja, sebelum demo)

Checkmarx One → **Projects** → **Create Project** / **Import** → pilih **GitHub**.

### Step 1 — Select Service
Pilih **GitHub** (cloud). Login/authorize akun `pancaperkasa77-stack` bila diminta.

### Step 2 — Select Organization
Pilih akun personal **`pancaperkasa77-stack`**.

### Step 3 — Select Repositories
Centang hanya **`vuln-library-demo`**.

### Step 4 — Repositories Settings

| Setting | Nilai | Alasan |
|---|---|---|
| **Scan Trigger: Push, Pull request** | ⬜ **OFF** | Push ke `main` tidak memicu scan. Scan otomatis hanya dari GitHub Actions di `develop` |
| **Add Git commit ID to scan tags** | ✅ ON | Tiap scan terlihat berasal dari commit mana |
| **Pull Request Decoration** | ⬜ OFF | Komentar PR sudah ditangani GitHub Actions (Flow 2) |
| **AI Triage & Remediation** | ⬜ OFF (opsional) | Nyalakan hanya kalau tenant punya lisensinya & ingin dipamerkan |
| **Checkmarx Fusion / Rule & LLM based analysis** | ⬜ OFF (opsional) | Sama seperti di atas |
| **SAST** | ✅ ON | Kriteria 3–7 |
| **Incremental Scan** | ⬜ OFF | Full scan agar semua temuan muncul |
| **SCA** | ✅ ON | Kriteria 14 |
| **IaC Security / KICS** | ✅ ON (jika ada) | Temuan docker-compose, k8s, terraform |
| **Container Security** | ✅ ON (jika ada) | Temuan base image Dockerfile |
| **Secret Detection** | ✅ ON (jika ada) | Temuan `.env`, password hardcoded |
| **API Security** | ✅ ON (jika ada) | Bonus |
| **Scorecard / Repository Health** | ✅ ON (jika ada) | Bonus |

> Scroll panel kanan sampai bawah — engine lain (IaC, Container, Secrets) biasanya ada
> di bawah SCA. Nyalakan semua yang tersedia di lisensi kamu.

### Step 5 — Select Branches
Pilih **`main` saja** (branch yang akan di-scan saat Run Scan).

### Step 6 — Scan Upon Creation
✅ **ON** → scan pertama langsung berjalan begitu project dibuat. Ini menjadi baseline.

Klik **Finish/Import**. Project akan bernama mirip `pancaperkasa77-stack/vuln-library-demo`.

### Verifikasi
1. Checkmarx One → **Projects** → buka project hasil import.
2. Tab **Scans** → scan pertama berstatus *Running* lalu *Completed*.
3. Uji bahwa push **tidak** memicu scan: push satu commit kecil ke `main` → setelah
   1 menit tidak ada scan baru di project ini. ✅

> Kalau scan tetap muncul setelah push, buka **Project Settings → Repository/Integration**
> di Checkmarx One dan pastikan Scan Trigger OFF.

---

## B. Saat demo (live)

### B1. Tunjukkan koneksi ke GitHub
- Checkmarx One → project → **Settings** / **Repository** → tunjukkan repo GitHub dan branch `main`.
- 🗣️ *"Checkmarx terhubung langsung ke repository. Tim security bisa scan kapan saja
  tanpa mengubah pipeline developer."*

### B2. Jalankan scan dari repository
1. Checkmarx One → project hasil import → **Run Scan** / **New Scan**.
2. Pastikan sumber **Git repository** dengan branch **`main`** → pilih engine → **Run**.
3. Tab **Scans** → scan baru *Running* dengan tag commit ID.

> Scan butuh beberapa menit. Saat menunggu, buka hasil scan baseline yang sudah
> selesai untuk lanjut ke kriteria 2–8.

### B3. Upload ZIP (bagian kedua kriteria 1)
1. Buat ZIP dari source code:
   ```bash
   cd ~/prp-lab/checkmarx-lab
   git archive --format=zip -o ~/vuln-library-demo.zip main
   ```
   File ZIP ada di `~/vuln-library-demo.zip` (bisa dibuka dari Windows lewat
   `\\wsl$\Ubuntu\home\panca\`).
2. Checkmarx One → **Projects** → **Create Project** → nama `vuln-library-demo-zip`.
3. **New Scan** → **Upload File** → pilih ZIP → pilih semua engine → **Run Scan**.

> Tip: lakukan upload ZIP **sebelum demo** juga, sehingga saat demo cukup
> menunjukkan caranya dan membuka hasil yang sudah selesai.
