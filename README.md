# UFL Entry

A small Android app for adding new accounts to the **Ashraf accounts** tab of the UFL Reports Google Sheet.

**Fields:** Name · New / UMA ticks · Product · Amount · Rate · Tenure

- Name is tidied (spacing and capitals) before saving.
- **New** writes `NTB` in Notes. **UMA** sets Payment to `UMA`, otherwise `Cheque`.
- Amount understands `150000`, `1.5 lac`, `2 crore`, `50k`.
- Rate is typed as a plain number (`9.5`) and saved as a percentage.

## Download
Open **Releases** (right side of this page) and download `UFL-Entry.apk` from the latest one.

## First launch
Paste the link Shara sends (it starts with `https://script.google.com/macros/s/…` and ends with `?k=…`).
The link is stored only on the phone. Tap **Link** at the top to change it.

Every push to `main` builds a new APK automatically (GitHub Actions).
