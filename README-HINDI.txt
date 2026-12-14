CARROM AI ADMIN + Android License App

Admin website:
- Firebase project: koscheat-keygen
- Realtime Database node: /yah
- Admin email allowed: jiten6490@gmail.com
- Durations: 1, 7, 15, 30, 60, 90, 0 (Lifetime)
- Keys are written to /yah/licenses/{KEY} and /yah/generatedKeys/{KEY}.
- Admin website is served from Firebase Hosting root.

Security:
- Admin signs in with Firebase Email/Password. Password is never stored in website source.
- Realtime Database rules permit only the configured admin email to read/write /yah.
- Mobile app signs in anonymously and calls the verifyLicense Cloud Function. It does not receive database write access.
- Each license is limited to one Firebase anonymous UID/device by default.
- Never upload Firebase service-account JSON or private keys to GitHub or the website.

Firebase deployment (from project root):
  firebase login
  firebase use koscheat-keygen
  firebase deploy --only database,functions,hosting

Before deploy:
1. Confirm Authentication > Email/Password and Anonymous providers are enabled.
2. Confirm jiten6490@gmail.com exists under Authentication > Users.
3. Enable billing if Firebase requires Blaze for Cloud Functions.
4. Add an Android app in Firebase with package com.carrom.ai.overlay and copy its Android App ID into MainActivity.java (the Web App ID is not the Android App ID).

Android APK:
- GitHub Actions builds a debug APK when a commit is pushed to main.
- The Android app uses the callable verifyLicense function in asia-south1.
- The Android Firebase app ID still needs the Android app registration described above before final APK verification.
