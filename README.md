# PaySync

PaySync is a Kotlin Android project for mobile payment verification workflows in Bangladesh. The project handles payment notification or SMS events for bKash, Nagad, Rocket, and Upay.

## Repository guide

| Path | Purpose |
| --- | --- |
| [app/](./app/) | Android application source |
| [.github/workflows/](./.github/workflows/) | APK build automation |
| [build.gradle](./build.gradle) | Gradle build configuration |

## Build an APK

1. Open [Actions](https://github.com/alphalegionff007-lgtm/paysync/actions) and select the **Build Signed PaySync APK** workflow.
2. Open a successful run and download the `PaySync-Release-APK` artifact if available.
3. For a deployment that uses Cloudflare R2, upload the APK to the intended distribution bucket and configure `APK_DOWNLOAD_URL` in the corresponding Pages project.

An Actions artifact is a build output, not a supported public release. Review Android permissions and data handling before using the app with real payment notifications. Use test data and keep credentials out of the repository and build logs.
