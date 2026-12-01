# Building "Academy Manager" — A Friendly, No-Experience-Needed Guide

This folder contains the complete source code for **Academy Manager**, an Android app.
It is not an app yet — it's a project that Android Studio will turn into an app for you.
Follow the steps below in order, on your Mac. You don't need to understand code to do this.

Budget about 30–45 minutes the first time, mostly spent waiting for downloads.

---

## Step 1 — Install Android Studio

1. Open your web browser and go to `developer.android.com/studio`.
2. Click the big **Download Android Studio** button.
3. Open the downloaded file (it will be a `.dmg` file) and drag the Android Studio icon into
   your **Applications** folder, exactly like installing any other Mac app.
4. Open Android Studio from your Applications folder (or Launchpad). The first time you open
   it, it may ask permission to install some extra components — click **Next** / **Finish**
   through this "Setup Wizard," accepting the default choices. This step needs internet
   access and can take several minutes.

## Step 2 — Open this project

1. In Android Studio's opening "Welcome" window, click **Open** (if you don't see a Welcome
   window, use the menu **File > Open...** instead).
2. In the file picker, navigate to and select this folder — the one that contains this very
   README file (it's named `AcademyAndroid`). Click **Open**.
3. Android Studio will now start **"Gradle Sync"** — you'll see a progress bar at the bottom
   of the window, often saying things like "Downloading," "Resolving dependencies," etc.
   - **This requires internet access** and, the very first time, can take anywhere from 5 to
     20 minutes depending on your connection — Android Studio is downloading the Android SDK,
     the Kotlin compiler, and all the libraries this app uses.
   - Just leave it alone and let it finish. Don't close the window.
4. If you ever see a banner asking you to install a missing "SDK Platform" or "Build Tools"
   version, click the blue **Install missing SDK component(s)** link (or similar wording) and
   accept any license agreements that pop up.
5. When the progress bar at the bottom disappears and the bottom-left says something like
   "Gradle sync finished" (or the progress bar area just goes quiet), you're ready for the
   next step.

## Step 3 — Run the app in an emulator (a virtual phone on your Mac)

If you don't have an Android phone handy, you can run the app in a virtual phone that appears
right on your screen.

1. Look at the toolbar near the top of the Android Studio window. There's a dropdown menu
   that may say "app" and, next to it, a device selector (it might say "No Devices" or show a
   phone icon).
2. Click the device selector dropdown and choose **"Device Manager"** (or click the small
   phone/tablet icon in the toolbar). 
3. Click **Create Device**, pick any modern phone (e.g. "Pixel 8"), click **Next**, choose a
   recent Android version from the list (download it if prompted — another one-time
   download), click **Next**, then **Finish**.
4. Back in the main toolbar, pick your newly created virtual device from the device dropdown.
5. Click the green triangular **Run ▶** button near the top of the window (or use the menu
   **Run > Run 'app'**).
6. Android Studio will build the app (another short wait, especially the first time — this is
   sometimes called "the first build" and can take a few minutes) and then the virtual phone
   will appear on screen with Academy Manager already open.

## Step 4 — Run it on your own real Android phone instead (optional)

1. On your Android phone: open **Settings > About phone**, and tap **Build number** seven
   times in a row. A message will say you're now a developer.
2. Go back to **Settings**, find the new **Developer options** menu, open it, and turn on
   **USB debugging**.
3. Connect your phone to your Mac with a USB cable. Your phone may show a popup asking "Allow
   USB debugging?" — tap **Allow**.
4. In Android Studio's device dropdown (same one from Step 3), your phone should now appear
   by name. Select it.
5. Click the green **Run ▶** button. The app will install and open automatically on your
   phone.

## Step 5 — Create a real, installable `.apk` file (to share or keep)

This produces a file you can send to someone or keep as a backup install file, without
needing Android Studio every time.

1. In the top menu, click **Build > Generate Signed Bundle / APK...** (wording may vary
   slightly by version, e.g. "Generate Signed App Bundle or APK").
2. Choose the **APK** option (not "Android App Bundle"), then click **Next**.
3. You need a "signing key" the first time — this is just a password-protected file that
   proves the app came from you. Click **Create new...**, and fill in:
   - **Key store path**: click the folder icon and choose anywhere convenient to save a file
     like `academy-manager-keystore.jks` — Documents is fine.
   - **Password** (twice) — pick anything you'll remember and write it down somewhere safe.
   - **Alias**, **Key password**, and the name/organization fields — fill in anything, they
     don't need to be accurate for personal use.
   - Click **OK**, then **Next**.
4. Choose the **release** build variant, make sure the **V1** and **V2** signature boxes are
   both checked, then click **Finish**.
5. Android Studio will build the APK (watch the progress bar at the bottom again). When it's
   done, a small notification will pop up in the bottom-right corner saying something like
   "APK(s) generated successfully" with a **locate** link — click that link to open a Finder
   window showing exactly where the file is.
   - Typically it lands inside this project folder at:
     `app/release/app-release.apk`

## Step 6 — Install that `.apk` file on an Android phone

1. Get the `app-release.apk` file onto your Android phone — easiest ways: email it to
   yourself and open the email on the phone, upload it to Google Drive/Dropbox and download
   it on the phone, or plug the phone into your Mac and drag the file over like a USB drive.
2. On the phone, find the file (usually in a **Downloads** or **Files** app) and tap it.
3. Android will likely block it at first and show a warning about "installing unknown apps."
   Tap **Settings** in that warning, then turn on the toggle that allows installs from
   whichever app you used to open the file (e.g. "Chrome" or "Files" or "Gmail").
4. Go back and tap the file again. Tap **Install**, then **Open** once it finishes.

That's it — Academy Manager is now installed and ready to use, completely offline. The first
time you open it, give it a few seconds on the splash screen while it quietly creates its
local database and fills it with 100 realistic demo students so you have something to
explore immediately.

---

## If something goes wrong

- **"Gradle sync failed"** — almost always means your internet connection dropped partway
  through a download. Click the **Try Again** link that appears, or use menu
  **File > Sync Project with Gradle Files**.
- **A banner about "SDK" or "Build Tools" or "NDK" missing** — click whatever blue "Install"
  link Android Studio shows you in that banner, and let it finish.
- **The emulator is very slow** — this is normal on first boot; later runs are much faster.
  Running on a real phone (Step 4) is usually faster than the emulator.
- **You get stuck** — closing and reopening Android Studio, then reopening this same project
  folder, fixes most one-off hiccups.

Everything in this app runs entirely on your device — there is no internet connection used by
the app itself once it's installed, and no account or sign-up is required. The login screen
is a simple picker between four pretend demo staff accounts (Owner, Accounts, Front Desk,
Trainer) so you can see how the app looks for each role.
