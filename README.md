# টিউশন হিসাব — Native Android project

এটি Kotlin/HTML WebView নয়; Java দিয়ে তৈরি native Android Activity।

## ফিচার
- ১১টি প্রাথমিক শিক্ষার্থী ও বেতন আগে থেকে যোগ করা
- নতুন শিক্ষার্থী যোগ, তথ্য পরিবর্তন ও মুছে ফেলা
- YYYY-MM মাসভিত্তিক আদায়, আংশিক জমা ও বকেয়া
- ফোনের private SharedPreferences-এ স্থানীয়ভাবে তথ্য সংরক্ষণ
- Android file picker দিয়ে JSON backup export/import
- কোনো বিজ্ঞাপন, analytics বা ইন্টারনেট permission নেই

## APK build
Android Studio (JDK 17+, Android SDK 35) দিয়ে এই ফোল্ডার Open করুন। Gradle sync শেষ হলে Build > Build APK(s) নির্বাচন করুন। APK পাওয়া যাবে `app/build/outputs/apk/debug/app-debug.apk`-এ।

এই পরিবেশে Android SDK ও Gradle ইনস্টল নেই, তাই এখানে APK compile করা যায়নি; এটি সম্পূর্ণ Android Studio project source।
