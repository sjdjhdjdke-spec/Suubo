CARROM AI OVERLAY — शुरुआती प्रोजेक्ट

यह Android overlay app + अलग Admin Website का source है।
अभी यह आपके Firebase पर deploy नहीं है और APK compile नहीं किया गया है।

क्या काम करता है:
- License verify करने के बाद floating panel शुरू होता है।
- असली Carrom Pool package com.miniclip.carrom को खोलता है; installed न हो तो Play Store listing खोलता है।
- Floating panel drag/collapse/close किया जा सकता है।
- Manual angle (-90° से +90°) और power slider/preview।
- Admin website अलग path /admin/ पर है; keys create, list, activate/deactivate।
- License validity/device UID check server-side callable functions से होता है।

क्या नहीं करता:
- गेम की स्क्रीन/leaderboard को read नहीं करता।
- कोई auto aim, auto shot, auto click या game modification नहीं।
- Device UID Firebase anonymous UID है; app data clear/reinstall होने पर बदल सकता है।
- Miniclip का authorized API access न होने तक real live leaderboard data नहीं दिखेगा।

Firebase सेटअप:
1. Firebase Console में project shinigami-54963 खोलें।
2. Authentication > Sign-in method में Anonymous और Email/Password enable करें।
3. Project settings > General > Your apps में Web App बनाएं/खोलें।
4. Web config की apiKey और appId को admin/firebase-config.js में भरें।
5. Android Firebase Console में Android app register करें, package name com.carrom.ai.overlay रखें। Android app registration से मिला appId (1:...:android:...) MainActivity.java में PASTE_FIREBASE_ANDROID_APP_ID की जगह डालें। उसी Web App की apiKey दोनों जगह भरें: MainActivity.java और admin/firebase-config.js।
6. Firebase CLI से functions deploy और hosting deploy करें। Cloud Functions deploy के लिए Blaze billing की जरूरत पड़ सकती है।
7. Firebase Authentication में admin email/password user बनाएं।
8. Trusted environment में Firebase Admin SDK से उस UID पर custom claim सेट करें:
   await getAuth().setCustomUserClaims("ADMIN_UID", {admin:true});
   कभी भी service-account JSON या private key वेबसाइट में न डालें।
9. Admin URL: https://YOUR_PROJECT.web.app/ (इस starter में admin site root पर है; hosting path /admin/ भी rewrite rule के अनुसार configure करें).

Android build:
Android Studio/AndroidIDE में इस folder को खोलकर Gradle sync करें। MainActivity.java में Firebase apiKey और Android appId भरना आवश्यक है। Overlay permission Settings में manually allow करनी होगी।

फोन पर शुरुआत:
पहले ZIP extract करें। AndroidIDE में project folder open करें। अगर build error आए तो उसका screenshot भेजें। मैं अगला step उसी screen के हिसाब से बताऊँगा।
