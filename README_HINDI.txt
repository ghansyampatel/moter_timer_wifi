ESP टाइमर - Android ऐप (APK) बनाने का तरीका
=============================================

1. कंप्यूटर पर Android Studio इंस्टॉल करें (developer.android.com/studio से)।
2. यह ZIP फ़ाइल एक्सट्रैक्ट करें।
3. Android Studio में File > Open चुनें और "ESPTimer" फ़ोल्डर खोलें।
4. पहली बार Android Studio इंटरनेट से Gradle और ज़रूरी फ़ाइलें डाउनलोड करेगा।
   नीचे की प्रोग्रेस बार पूरी होने तक इंतज़ार करें (5-15 मिनट लग सकते हैं)।
   अगर "Upgrade" या "Gradle sync" का सुझाव आए, तो उसे मान लें।
5. ऊपर मेन्यू में Build > Build App Bundle(s) / APK(s) > Build APK(s) दबाएं।
6. बनने के बाद नीचे "locate" पर क्लिक करें। APK यहां मिलेगा:
   ESPTimer/app/build/outputs/apk/debug/app-debug.apk
7. यह APK फ़ोन में भेजें और इंस्टॉल करें।
   (फ़ोन "Unknown apps" की अनुमति मांगेगा, वह दे दें।)

चलाने से पहले:
- D1 Mini में D1Mini_Pump_Firebase_v4 (config.h bharke) वाला कोड अपलोड होना चाहिए।
- फ़ोन का WiFi "ESP-Timer" से जुड़ा होना चाहिए (पासवर्ड 12345678)।
- फिर ऐप खोलें। नीचे "ESP से जुड़ा है" दिखेगा।

ऐप का डिज़ाइन बदलना हो तो:
app/src/main/assets/index.html फ़ाइल बदलें और फिर से Build APK करें।
