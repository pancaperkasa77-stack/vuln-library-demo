# 02 — Flow 1: Direct Integration (Checkmarx ⇄ GitHub)

Checkmarx One terhubung langsung ke repo lewat **GitHub App / OAuth**. Setiap push
atau Pull Request ke branch yang dipilih otomatis mengirim webhook → Checkmarx
langsung scan. **Tidak perlu pipeline / YAML apa pun.**

Dipakai untuk kriteria: **1** (scan dari repository), **12** (integrasi GitHub),
dan sebagai **baseline** untuk kriteria 3–8, 11, 13, 14.

```
Developer push ke main ──► GitHub ──(webhook)──► Checkmarx One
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
| **Scan Trigger: Push, Pull request** | ✅ ON | Inti Flow 1: scan otomatis via webhook |
| **Add Git commit ID to scan tags** | ✅ ON | Tiap scan terlihat berasal dari commit mana (bagus untuk demo) |
| **Pull Request Decoration** | ✅ ON | Hasil scan muncul sebagai komentar di PR |
| **AI Triage & Remediation** | ⬜ OFF (opsional) | Nyalakan hanya kalau tenant punya lisensinya & ingin dipamerkan |
| **Rule & LLM based analysis** | ⬜ OFF (opsional) | Sama seperti di atas |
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
Pilih **`main` saja**.

> ⚠️ **Jangan pilih `develop`.** `develop` dipakai Flow 2 (GitHub Actions). Kalau dipilih
> di sini juga, satu push ke `develop` akan memicu **dua scan** sekaligus.

### Step 6 — Scan Upon Creation
✅ **ON** → scan pertama langsung berjalan begitu project dibuat. Ini menjadi baseline.

Klik **Finish/Import**. Project akan bernama mirip `pancaperkasa77-stack/vuln-library-demo`.

### Verifikasi
1. Checkmarx One → **Projects** → buka project hasil import.
2. Tab **Scans** → ada scan dengan status *Running* lalu *Completed*.
3. GitHub repo → **Settings** → **Webhooks** → harus ada webhook ke domain Checkmarx
   dengan centang hijau di *Recent Deliveries*.

---

## B. Saat demo (live)

### B1. Tunjukkan bahwa tidak ada pipeline
- Buka repo di GitHub → tunjukkan **Settings → Webhooks** (atau **GitHub Apps**).
- *"Checkmarx terhubung langsung ke repository. Developer cukup push — tidak perlu
  mengubah pipeline apa pun."*

### B2. Picu scan dengan push ke `main`
Buat perubahan kecil langsung dari GitHub web (paling cepat & terlihat penonton):

1. GitHub → buka `README.md` di branch `main` → ikon ✏️ **Edit**.
2. Tambahkan satu baris, mis. `Last updated: <tanggal hari ini>`.
3. **Commit changes** → *Commit directly to the main branch*.
4. Pindah ke Checkmarx One → project → **Scans** → scan baru muncul dalam ±10–30 detik,
   dengan tag commit ID.

Atau dari terminal:

```bash
cd ~/prp-lab/checkmarx-lab
git checkout main && git pull
echo "" >> README.md && git commit -am "Update README" && git push origin main
```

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
