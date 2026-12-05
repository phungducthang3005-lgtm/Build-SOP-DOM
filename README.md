# TAT SOP Audit App

Android WebView app for SOP Compliance reporting to Product Quality.

## Build APK on GitHub
1. Create a private GitHub repository.
2. Upload all contents of this folder, including `.github` and `app/tat-debug.keystore`.
3. Open **Actions** → **Build APK** → **Run workflow**.
4. Download artifact **TAT-SOP-Audit-debug** and install `app-debug.apk`.

## Confirmed protocol
- Header / detail endpoint: `POST /SopCompliance/Index/index` using multipart form.
- New report ID is read from `Location` containing `SelectedID=<id>`.
- Detail page is opened with `SelectedID=<id>` to read each `id_sca[i]`.
- Score mapping: N/A empty, Pass `0`, Fail `1`.
- Photos upload through `/FilePond/process`, then the returned path is posted in `photo_N_sca[i]`.

## Important limit in v1.0.0
The login endpoint `/User/authenticate` and field names `username/password` are provisional because the real login request was not included in the captured log. They can be edited in Setting for the path, but if the real field names differ, update `sop_profile.js`.

The included signing key is newly generated. It will not install over an older APK signed with another key. Keep this key unchanged for all future builds of this new project.
