# PaySync Android App

Automated Notification/SMS forwarder for bKash, Nagad, Rocket, and Upay payment gateway verification.

## How to Build APK via GitHub Actions
1. Push all files (including `.github/workflows/build-apk.yml`) to a new GitHub repository.
2. Go to the **Actions** tab on GitHub.
3. Wait 1-2 minutes for **Build Signed PaySync APK** to complete.
4. Download `PaySync-Release-APK` from the **Artifacts** section, unzip it, upload `app-release.apk` to Cloudflare R2, and set `APK_DOWNLOAD_URL` in your Cloudflare Pages environment variables.
