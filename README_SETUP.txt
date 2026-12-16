UOL Deadline Planner - Lab Task 04 Firebase CRUD
Name: Hammad Ali, SAP ID: 70150273, Section: T

GITHUB:
- Create PUBLIC repo named exactly: LabTask4_FirebaseCRUD_70150273
- Upload the extracted project files (not the ZIP file).
- app/google-services.json must NOT go to GitHub. It is already in .gitignore.
  If uploading from website, do not select google-services.json.

FIREBASE SETUP (do this before run):
1. Use your Firebase project (you can use the same project as Lab Task 03).
2. Authentication > Sign-in method > enable Email/Password.
3. Realtime Database > create database if not made.
4. Realtime Database > Rules > paste these rules and Publish:
   {"rules": {"users": {"$uid": {".read": "auth != null && auth.uid === $uid", ".write": "auth != null && auth.uid === $uid"}}}}
5. Project settings > Add Android app, package: com.example.deadlineplanner
   Download google-services.json and replace app/google-services.json with it.
6. Open INNER folder LabTask4_FirebaseCRUD_70150273 in Android Studio.
   Internet ON for first sync.
7. Build APK: Build > Build App Bundle(s) / APK(s) > Build APK(s) > locate app-debug.apk.
   Send to mobile, install, internet ON.

SLATE:
- Upload report PDF + project ZIP WITH your real google-services.json inside.

If Gradle fails, send screenshot of red error in Build tab.
