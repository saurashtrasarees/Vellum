# 👑 Saurashtra Sarees — Vellum Android App

**Architecture & Engineering by Shakti Develops**

Standalone Android Mobile Showroom App (`com.saurashtrasarees.vellum`) powered by **Capacitor**, **Google Sheets (`Catalog_Master`)**, and **20–30 KB WebP Google Drive Visuals**.

---

## 📱 App Architecture

- **Android APK (`android/`)**: Native Capacitor Android wrapper (`app-debug.apk`, ~4.1 MB) with native `tel:`, `mailto:`, `wa.me`, and `drive.google.com` intent handling.
- **Zero Domain Dependency**: Runs 100% standalone inside the app (`www/index.html`) without relying on any external website domain.
- **20–30 KB WebP Visuals**: Catalog covers & swatches load at `=w280-rw` (~27 KB WebP) and Product Detail views + 2x Zoom Lightbox load at `=w600-rw` (~90 KB WebP).
- **Live Google Sheet Sync**:
  - Master Spreadsheet ID: `1YcrvrrgwikEFkST8VEPf-XRjj8vWd0F750kauK1PU1o`
  - Apps Script ID: `1GtHVuvZfc0gDvlKL96seelUHj-gbet-367Go30RrzY8LFjwWfIdV6u42`
- **Python K-Means + HSV Color Extractor**: `scripts/extract_saree_colors_cv.py` & `scripts/Run_Color_Extractor.bat`

---

## 🛠️ Build & Install Android APK

```powershell
npm run apk:debug
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```
