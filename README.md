# Attendance Manager: مشروع مادة Mobile Application Development

تطبيق أندرويد بسيط لإدارة حضور الطلاب. المشروع كامل وجاهز يتفتح في Android Studio،
مكتوب بـ Java وواجهات XML، من غير أي backend ولا Firebase ولا login.

---

## 1) إزاي تفتح المشروع في Android Studio

1. افتح Android Studio.
2. من الشاشة اللي بتظهر في الأول اختار **Open** (أو من القائمة: `File > Open`).
3. اختار فولدر المشروع `AttendanceManagement` (اللي جواه `settings.gradle`).
   متختارش فولدر `app` نفسه، اختار اللي فوقه.
4. استنى شوية: هتلاقي شريط تحت بيقول **Gradle Sync** أو **Indexing**.
   استنى لحد ما يخلص. أول مرة ممكن ياخد دقيقة أو دقيقتين لأنه بينزّل ملفات Gradle.
5. لو ظهرت رسالة **SDK location not found** أو طلب منك SDK:
   من `File > Project Structure > SDK Location` اختار مسار الـ Android SDK عندك،
   أو سيب الاستوديو ينزّله لوحده.
6. لو ظهرت رسالة عن الـ JDK: المشروع محتاج **JDK 17** (ده اللي بييجي جوه
   Android Studio جديد أصلاً). من `File > Settings > Build, Execution, Deployment >
   Build Tools > Gradle > Gradle JDK` اختار الـ JDK اللي جوه الاستوديو.

## 2) إزاي تشغّل التطبيق

- وصّل موبايل أندرويد بكابل USB وفعّل **USB Debugging** من Developer options،
  أو شغّل **Emulator** من Device Manager في الاستوديو.
- اضغط زرار **Run ▶** فوق (أو `Shift + F10`).
- الاستوديو هيبني التطبيق وينزّله على الجهاز ويفتحه.

ولو مش عايز تفتح الاستوديو خالص: ابني نسخة APK من القائمة
`Build > Build Bundle(s) / APK(s) > Build APK(s)` وهتلاقي الملف في
`app/build/outputs/apk/debug/app-debug.apk`. انقله على الموبايل وافتحه
(لازم تسمح بالتثبيت من مصادر غير معروفة من الإعدادات).
الـ APK مش موجود في الريبو عن قصد، لأنه ملف build output.

## 3) الشاشات، وكل مطلوب في الـ brief بيتحقق فين

| المطلوب في الـ assignment | اتحقق فين في المشروع |
|---|---|
| على الأقل 3 Activities | `MainActivity` + `MarkAttendanceActivity` + `HistoryActivity` |
| التنقل بـ Explicit Intents | `MainActivity` بيفتح الشاشتين التانيين بـ `new Intent(this, ...Activity.class)` |
| RecyclerView + Item Layout + Adapter | `MainActivity` + `StudentAdapter.java` + `item_student.xml` |
| LayoutManager متحدد بشكل صريح | `recyclerView.setLayoutManager(new LinearLayoutManager(this))` جوه `MainActivity.onCreate` |
| تمرير بيانات بين الشاشات بـ Intent Extras | `EXTRA_TOTAL_STUDENTS` رايح للشاشتين، والرجوع بـ `EXTRA_RESULT_DATE / _PRESENT / _ABSENT` من شاشة التحضير لشاشة الطلاب (`setResult` + `onActivityResult`) |
| Event Handling بـ Click Listeners | زراير الشاشات، والضغط على صف طالب بيفتح Dialog ببياناته، والضغط على تاريخ في السجل بيفتح Dialog بالأسماء |
| CheckBox | كل طالب في شاشة التحضير جنبه CheckBox "Present" |
| ScrollView | شاشة التحضير كلها جوه `ScrollView` (قائمة الطلاب طويلة)، وشاشة السجل كذلك |
| Input Validation + Toast | تاريخ الحضور بيتفحص في `isValidDate()` (شكل `dd/MM/yyyy` وتاريخ حقيقي) ولو غلط بيطلع `Toast` وعلامة خطأ على الخانة |
| AlertDialog | تأكيد حفظ الحضور، تأكيد مسح السجل، بيانات الطالب، وتفاصيل يوم معيّن |
| بيانات داخل التطبيق، من غير backend | `AttendanceStore` (بيانات ثابتة في الكود) |

## 4) البيانات بتتخزن فين؟ (ده أهم سؤال ممكن يتسأل)

البيانات كلها في كلاس واحد اسمه `AttendanceStore.java`، وجواه قائمتين `static`:

- `List<Student> students`: أسماء الطلاب وأرقامهم (بيانات جاهزة في الكود).
- `List<AttendanceRecord> records`: كل تسجيل حضور اتحفظ: التاريخ + اسم الطالب +
  رقمه + حاضر ولا غايب.

مفيش Database ولا ملفات ولا إنترنت، لأن الـ brief بيقول من غير backend ومن غير
تقنيات متقدمة. الحفظ معناه إننا بنضيف عناصر في القائمة اللي في الذاكرة.

**مهم:** عشان البيانات في الذاكرة بس، فهي بتتمسح لما التطبيق يتقفل خالص
(أو يتقتل من الـ recents). ده مقصود في المشروع ده. لو حبيت تخليها تفضل،
أسهل طريقة إنك تكتبها في `SharedPreferences` أو `SQLite` جوه نفس الكلاس،
من غير ما تلمس باقي الشاشات.

## 5) شكل الملفات

```
AttendanceManagement/
├── settings.gradle
├── build.gradle                  (نسخة الـ Android Gradle Plugin)
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/wrapper/               (نسخة Gradle 8.7)
└── app/
    ├── build.gradle              (compileSdk 34، minSdk 24)
    └── src/main/
        ├── AndroidManifest.xml   (التلات Activities متعرّفين فيه)
        ├── java/com/eslamhesuien/attendance/
        │   ├── MainActivity.java
        │   ├── MarkAttendanceActivity.java
        │   ├── HistoryActivity.java
        │   ├── StudentAdapter.java
        │   ├── Student.java
        │   ├── AttendanceRecord.java
        │   └── AttendanceStore.java
        └── res/
            ├── layout/           (3 شاشات + 3 layouts للصفوف)
            ├── values/           (strings, colors, theme)
            └── drawable/         (خلفية الكروت + أيقونة التطبيق)
```

## 6) ملاحظات صغيرة

- اسم التطبيق اللي بيظهر على الموبايل: **Attendance Manager**.
- الـ package name: `com.eslamhesuien.attendance`.
- المشروع اتجرب واتبنى فعلاً بـ Gradle (assembleDebug) وطلع APK من غير أخطاء.
- لو الدكتور سأل عن الـ `RecyclerView`: الأداة مسؤولة عن رسم قائمة طويلة بكفاءة،
  بتبني صفوف الظاهر بس، والـ Adapter هو اللي بيوصل بيانات القائمة بالصفوف،
  والـ ViewHolder بيحتفظ بالـ Views عشان ما نعملش `findViewById` كل مرة.
