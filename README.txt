HATCH CALENDAR - BUILD THE APK ONLINE (FREE, NO ANDROID STUDIO)
================================================================
1. Make a free account at https://github.com
2. Click "+" (top right) > New repository. Name it hatch-calendar. Create it.
3. On the new page click "uploading an existing file".
4. Unzip this folder on your computer. Drag EVERYTHING inside it into the page
   (including the hidden ".github" folder, the "android" and "www" folders).
   Click "Commit changes".
   - If the ".github" folder did not upload: click Add file > Create new file, type
     .github/workflows/build.yml as the name, paste the text of BUILD-WORKFLOW-copy.yml, and commit.
5. Open the "Actions" tab. A job "Build Android APK" starts by itself (about 5-10 minutes).
   Wait for the green check.
6. Click the finished job, scroll to "Artifacts" and download HatchCalendar-APK.
   Unzip it: inside is app-debug.apk. Send it to your phone and install it
   (allow "Install unknown apps" if Android asks).

First launch: tap Allow for notifications. If Android asks about "Alarms & reminders", allow it.
Notifications ring at 3:00 PM on the candling and lockdown days of every saved hatch.

To change the app later: edit www/index.html on GitHub (pencil icon) and commit. A new APK is built automatically.
