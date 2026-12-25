# MultiBrowser (Android APK via GitHub Actions)

## How to Get Your APK (No PC or Coding Needed)
1. Unzip this file on your phone.
2. Open **github.com** in your browser and sign in (or create a free account).
3. Tap **New repository**, name it `multibrowser`, and tap **Create repository**.
4. Tap **uploading an existing file** and upload all the files and folders from inside the unzipped folder (make sure `.github/workflows/build-apk.yml` is included).
5. Tap **Commit changes**.
6. Go to the **Actions** tab at the top — wait about **2–3 minutes** for **Build Android APK** to turn green.
7. Tap the finished run, scroll down to **Artifacts**, and tap **MultiBrowser-APK** to download the zip containing `app-debug.apk`.
8. Unzip and tap `app-debug.apk` to install on your Android phone (allow "Install unknown apps" if asked).
