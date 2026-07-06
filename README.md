# Hướng dẫn sử dụng Leansoft Publishing SDK

## Mục lục

- [Giới thiệu](#giới-thiệu)
- [Module demo](#module-demo)
- [Tích hợp SDK](#tích-hợp-sdk)
- [Khởi tạo](#khởi-tạo)
- [Cấu hình Remote Config](#cấu-hình-remote-config)
- [Màn hình Splash](#màn-hình-splash)
- [Các loại quảng cáo](#các-loại-quảng-cáo)
    - [Banner](#banner)
    - [Native](#native)
    - [Interstitial](#interstitial)
    - [Rewarded](#rewarded)
    - [App Open Ad](#app-open-ad)
    - [Native Full-Screen Dialog](#native-full-screen-dialog)
- [AdConfig - Tùy chỉnh hành vi SDK](#adconfig---tùy-chỉnh-hành-vi-sdk)
- [Analytics & Attribution](#analytics--attribution)
- [Đánh giá ứng dụng](#đánh-giá-ứng-dụng)
- [Các hằng số quan trọng](#các-hằng-số-quan-trọng)

---

## Giới thiệu

**Leansoft Publishing SDK** là giải pháp quản lý quảng cáo (AdMob mediation) toàn diện cho ứng dụng Android, cung cấp:

- Quản lý nhiều mạng quảng cáo: Google AdMob, AppLovin, Vungle, Facebook, Mintegral, Pangle, InMobi, Moloco, Unity Ads
- Luồng onboarding đầy đủ: Splash → Chọn ngôn ngữ → Onboarding → Màn hình chính
- Tích hợp Firebase Analytics & Remote Config
- Tích hợp AppsFlyer để tracking attribution
- Quản lý sự chấp thuận người dùng (UMP/GDPR)
- Quản lý cập nhật ứng dụng (Google Play App Update API)

**Phiên bản hiện tại**: `1.1.2`

---

## Module demo

Repo có 2 module demo:

- `:app`: demo Android View/XML truyền thống.
- `:app-compose`: demo Jetpack Compose cho Home và native list, vẫn dùng các adapter prehome View-based mà SDK yêu cầu.

Build APK Compose:

```bash
./gradlew :app-compose:assembleDebug
```

APK output:

```text
app-compose/build/outputs/apk/debug/app-compose-debug.apk
```

`app-compose` đang dùng cùng `applicationId` với `app` để khớp `google-services.json`, nên khi cài trên device nó sẽ thay thế app demo XML.

---

## Tích hợp SDK

### 1. Thêm GitHub Packages repository

Trong file `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
        }
        maven {
            url = uri("https://maven.pkg.github.com/ngoxuanhungbk/ls-leansoft-publishing-sdk")
            credentials {
                username = "YOUR_GITHUB_USERNAME"
                password = "YOUR_GITHUB_TOKEN"
            }
        }
    }
}
```

### 2. Thêm dependency

Trong `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.ngoxuanhungbk:ls-leansoft-publishing-sdk:1.1.2")
}
```

### 3. Thêm permissions trong `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE"/>
<uses-permission android:name="android.permission.WAKE_LOCK"/>
<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>

<application ...>
    <!-- AdMob App ID -->
    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyyyyy" />
</application>
```

---

## Khởi tạo

### Bước 1: Tạo `AdConfig`

Tạo class kế thừa `AdConfig` để tùy chỉnh hành vi quảng cáo:

```kotlin
class AdConfigImpl : AdConfig() {

    override fun enableAllAds(): Boolean = true

    // Layout cho loading dialog khi chờ quảng cáo
    override fun getLayoutLoading(): Int = R.layout.dialog_loading_ad

    // Timeout cho interstitial (ms)
    override fun getInterTimeoutMillis(): Long = 20_000L

    // Timeout cho rewarded (ms)
    override fun getRewardTimeoutMillis(): Long = 30_000L

    // Timeout cho App Open Ad (ms)
    override fun getAppOpenTimeoutMillis(): Long = 15_000L

    // Khoảng thời gian tối thiểu giữa 2 lần hiện quảng cáo toàn màn hình (ms)
    override fun getAdIntervalMillis(): Long = 30_000L

    // Chặn thiết bị đã root
    override fun blockRootedDevice(): Boolean = false
}
```

### Bước 2: Cung cấp qua Dependency Injection (Hilt)

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAdConfig(): AdConfig = AdConfigImpl()
}
```

### Bước 3: Kế thừa `AdsApplication`

```kotlin
@HiltAndroidApp
class MyApplication : AdsApplication() {

    @Inject
    lateinit var adConfig: AdConfig

    override fun onCreate() {
        super.onCreate()
        // Đăng ký lifecycle observer (cho App Open Ad)
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            AppLifecycleObserver(adConfig)
        )
    }
}
```

### Bước 4: Khai báo trong `AndroidManifest.xml`

```xml
<application
    android:name=".MyApplication"
    ... >
```

---

## Cấu hình Remote Config

Tạo file `res/xml/remote_config_defaults.xml` để thiết lập giá trị mặc định:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<defaults>
    <!-- Ad Unit IDs theo placement, dạng JSON -->
    <entry>
        <key>ad_unit_id_placement</key>
        <value>{
            "banner_splash": "ca-app-pub-xxx/xxx",
            "inter_splash": "ca-app-pub-xxx/xxx",
            "native_language": "ca-app-pub-xxx/xxx",
            "native_home": "ca-app-pub-xxx/xxx"
        }</value>
    </entry>

    <!-- Bật/tắt từng placement, dạng JSON -->
    <entry>
        <key>ad_enable_placement</key>
        <value>{
            "banner_splash": true,
            "inter_splash": true,
            "native_language": true
        }</value>
    </entry>

    <!-- Bật/tắt toàn bộ quảng cáo -->
    <entry>
        <key>hien_qc</key>
        <value>true</value>
    </entry>

    <!-- Hiện màn hình onboarding -->
    <entry>
        <key>show_onb_screen</key>
        <value>true</value>
    </entry>

    <!-- Chặn swipe onboarding theo placement. Mặc định true nếu thiếu key/placement -->
    <entry>
        <key>onboarding_swipe_enable</key>
        <value>{}</value>
    </entry>

    <!-- Cho phép show ad khi click next/continue theo placement. Mặc định true nếu thiếu key/placement -->
    <entry>
        <key>ad_show_onclick_enable_placement</key>
        <value>{}</value>
    </entry>

    <!-- Timeout cho interstitial splash (ms) -->
    <entry>
        <key>inter_splash_timeout</key>
        <value>20000</value>
    </entry>
</defaults>
```

### Các Remote Config key hỗ trợ

| Key | Kiểu | Mô tả |
|---|---|---|
| `ad_unit_id_placement` | JSON | Map placement → danh sách ad unit ID |
| `ad_enable_placement` | JSON | Map placement → bật/tắt |
| `hien_qc` | Boolean | Bật/tắt toàn bộ quảng cáo |
| `inter_splash_timeout` | Long (ms) | Timeout interstitial splash |
| `show_onb_screen` | Boolean | Hiện màn hình onboarding |
| `show_uninstall` | Boolean | Hiện dialog uninstall |
| `show_lfo_screen` | Boolean | Hiện màn hình launch optimization |
| `ad_delay_placement` | JSON | Delay trước khi hiện quảng cáo theo placement |
| `always_preload_native` | JSON | Cấu hình preload native ads |
| `always_preload_inter` | Boolean | Luôn preload interstitial |
| `can_use_other_ad_unit` | Boolean | Cho phép fallback sang ad unit khác |
| `onboarding_swipe_enable` | JSON | Map placement onboarding → cho phép swipe. SDK mặc định `true` nếu key/placement không có |
| `ad_show_onclick_enable_placement` | JSON | Map placement → cho phép show ad khi click next/continue. SDK mặc định `true` nếu key/placement không có |

Ví dụ tắt swipe hoặc tắt show-on-click cho một placement cụ thể:

```xml
<entry>
    <key>onboarding_swipe_enable</key>
    <value>{
        "native_obd_1": true,
        "native_obd_full_1": false,
        "native_obd_2": true,
        "native_obd_full_2": false,
        "native_obd_3": true
    }</value>
</entry>

<entry>
    <key>ad_show_onclick_enable_placement</key>
    <value>{
        "native_language": true,
        "native_click": true,
        "native_obd_1": true,
        "native_obd_full_1": true,
        "native_obd_2": true,
        "native_obd_full_2": true,
        "native_obd_3": true,
        "native_media_welcome_back": true
    }</value>
</entry>
```

Trong demo này file `app/src/main/res/xml/remote_config_defaults.xml` để hai key trên là `{}` để giữ hành vi mặc định: tất cả placement đều bật.

---

## Màn hình Splash

Kế thừa `LeansoftSplashActivity` để dùng luồng splash tích hợp sẵn:

```kotlin
@AndroidEntryPoint
class SplashActivity : LeansoftSplashActivity() {

    // Callback khi Remote Config đã tải xong
    override fun loadedRemoteConfig(isSuccess: Boolean) {
        // Xử lý sau khi remote config tải xong (thành công hoặc thất bại)
    }

    // Callback khi người dùng hoàn thành onboarding
    override fun finishOnboarding(bundle: Bundle) {
        startActivity(Intent(this, MainActivity::class.java).putExtras(bundle))
        finish()
    }

    // Callback khi người dùng chọn ngôn ngữ
    override fun setLanguage(languageCode: String) {
        // Áp dụng ngôn ngữ cho ứng dụng, ví dụ: "vi", "en", "ko"
    }

    // Trỏ đến file default của Remote Config
    override fun getRemoteConfigDefault(): Int = R.xml.remote_config_defaults

    // Timeout fetch Remote Config (giây)
    override fun getRemoteConfigTimeoutSecond(): Int = 10
}
```

Khai báo trong `AndroidManifest.xml`:

```xml
<activity
    android:name=".SplashActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

---

## Các loại quảng cáo

Tất cả quảng cáo được quản lý qua singleton `AdManager.instance`.

### Banner

#### Android View/XML

```xml
<com.leansoft.ads.view.BannerAdViewContainer
    android:id="@+id/banner_ad"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:banner_ads_placement="banner_home"
    app:banner_ads_collapsible="false" />
```

#### Jetpack Compose

Trong Compose, nhúng `BannerAdViewContainer` bằng `AndroidView` như module `:app-compose`:

```kotlin
AndroidView(
    modifier = Modifier.fillMaxWidth(),
    factory = { context ->
        BannerAdViewContainer(context).apply {
            placement = "banner_home"
        }
    },
    update = { view ->
        if (view.placement != "banner_home") {
            view.placement = "banner_home"
        }
    }
)
```

#### Preload và hủy thủ công

```kotlin
// Preload banner (gọi trước khi hiện màn hình)
AdManager.instance.preloadBannerAd("banner_home", isCollapsible = false)

// Hủy banner khi không cần nữa
AdManager.instance.destroyBannerAd("banner_home")
```

---

### Native

#### Android View/XML

```xml
<!-- Native ad thông thường -->
<com.leansoft.ads.view.NativeAdViewContainer
    android:id="@+id/native_ad_view"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:ads_placement="native_home"
    app:ads_layout_loading="@layout/ad_native_loading"
    app:ads_layout_loaded="@layout/ad_native_medium" />

<!-- Native ad có thể thu gọn -->
<com.leansoft.ads.view.NativeAdViewContainer
    android:id="@+id/native_ad_collap"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:ads_placement="native_home_collap"
    app:ads_layout_loaded="@layout/layout_native_collap"
    app:ads_layout_loading="@layout/shimmer_native_medium_layout"
    app:ads_reload_interval="10000" />
```

#### Jetpack Compose

Trong Compose, nhúng `NativeAdViewContainer` bằng `AndroidView`. Với native collap giống app mẫu, chỉ set `layoutNativeRes` và `reloadInterval`, không set `layoutNativeCollapsible`.

```kotlin
AndroidView(
    modifier = Modifier.fillMaxWidth(),
    factory = { context ->
        NativeAdViewContainer(context).apply {
            layoutNativeRes = R.layout.layout_native_collap
            reloadInterval = 10_000L
            adsPlacement = "native_home_collap"
        }
    },
    update = { view ->
        view.layoutNativeRes = R.layout.layout_native_collap
        view.reloadInterval = 10_000L
        if (view.adsPlacement != "native_home_collap") {
            view.adsPlacement = "native_home_collap"
        }
    }
)
```

#### Kotlin chung

```kotlin
// Preload native ads (count: số lượng cần preload)
AdManager.instance.preloadNativeAd("native_home", count = 1)

// Android View/XML: gán placement cho view
binding.nativeAdView.adsPlacement = "native_home"

// Kiểm tra trạng thái native ad
val status = AdManager.instance.getAdNativeStatus("native_home")
// status: AdStatus.NONE | LOADING | LOADED | FAILED

// Lắng nghe thay đổi trạng thái
AdManager.instance.setNativeAdStatusChangeListener("native_home", object : AdStatusChangeListener {
    override fun onStatusChanged(status: AdStatus) {
        // Cập nhật UI theo trạng thái
    }
})

// Hủy listener khi không cần nữa
AdManager.instance.clearNativeAdStatusChangeListener("native_home")

// Hủy native ad
AdManager.instance.destroyNativeAd("native_home")
```

---

### Interstitial

```kotlin
// Preload interstitial (gọi sớm, trước khi cần hiện)
AdManager.instance.preloadInterAd("inter_home")

// Hiện interstitial
AdManager.instance.showInterAd(
    placement = "inter_home",
    forceShow = false,       // true = bỏ qua kiểm tra interval
    showLoading = true,      // Hiện loading dialog khi đang tải
    timeout = 20_000L        // Timeout tùy chỉnh (null = dùng mặc định)
) { showed ->
    // showed = true nếu quảng cáo đã hiện
    // Tiếp tục luồng ứng dụng
    navigateToNextScreen()
}
```

**Interstitial kết hợp Native (hiện native nếu inter chưa sẵn sàng):**

```kotlin
AdManager.instance.showInterNativeAd(
    placement = "inter_home",
    forceShow = false,
    showLoading = true,
    timeout = null
) { showed ->
    navigateToNextScreen()
}
```

---

### Rewarded

```kotlin
// Preload rewarded
AdManager.instance.preloadRewardAd("reward_extra_feature")

// Hiện rewarded
AdManager.instance.showRewardAd(
    placement = "reward_extra_feature",
    showLoading = true
) { showed ->
    if (showed) {
        // Người dùng xem xong, trao thưởng
        grantReward()
    }
}
```

**Interstitial Rewarded:**

```kotlin
AdManager.instance.preloadInterRewardAd("inter_reward_home")

AdManager.instance.showInterRewardAd(
    placement = "inter_reward_home",
    onAdImpression = {
        // Quảng cáo đã hiện (tùy chọn)
    }
) { showed ->
    navigateToNextScreen()
}
```

---

### App Open Ad

```kotlin
// Preload App Open Ad
AdManager.instance.preloadAppOpenAd("aoa_home")

// Hiện App Open Ad
AdManager.instance.showAppOpenAd(
    placement = "aoa_home",
    timeoutMillis = 15_000L,
    isShowLoading = true
) { showed ->
    // Tiếp tục sau khi quảng cáo kết thúc
}
```

---

### Native Full-Screen Dialog

Hiện native ad dưới dạng dialog toàn màn hình:

```kotlin
AdManager.instance.showNativeFullDialog(
    fragmentManager = supportFragmentManager,
    placement = "native_full_home",
    refreshWhenAdClick = false   // Tải lại ad mới khi người dùng click
) {
    // Callback khi dialog đóng
    Toast.makeText(this, "Quảng cáo đã đóng", Toast.LENGTH_SHORT).show()
}
```

---

## AdConfig - Tùy chỉnh hành vi SDK

Toàn bộ các method có thể override trong `AdConfig`:

```kotlin
class AdConfigImpl : AdConfig() {

    // Bật/tắt toàn bộ quảng cáo (override remote config)
    override fun enableAllAds(): Boolean = true

    // Layout loading dialog (bắt buộc override)
    override fun getLayoutLoading(): Int = R.layout.dialog_loading_ad

    // Vị trí hiển thị AdChoices icon trong native ad
    override fun nativeAdChoicesPosition(): Int = NativeAdOptions.ADCHOICES_TOP_RIGHT
}
```

---

## Analytics & Attribution

SDK tự xử lý các phần tracking thuộc luồng ads/prehome:

- Set các user properties chung có thể suy ra từ device/app start.
- Set attribution user properties khi AppsFlyer trả conversion data.
- Log `ad_view` khi ad impression/show thành công, gồm `ad_format`, `ad_platform`, `ad_placement_id`, `ad_unit_id`, và revenue nếu callback có `value`/`currency`.
- Log ad revenue sang AppsFlyer qua `logAdRevenue(...)`.
- Optional log Firebase `FirebaseAnalytics.Event.AD_IMPRESSION` nếu `AdConfig.logAdRevenueToFirebase()` trả `true`.
- Log `screen_show` cho các màn SDK-owned:
    - `splash`
    - `notification_popup`
    - `lfo`
    - `lfo_dup`
    - `onboarding_1`
    - `onboarding_full_1`
    - `onboarding_2`
    - `onboarding_full_2`
    - `onboarding_3`
    - `onboarding_full_3`
    - `onboarding_4`
    - `uninstall`
    - `welcome_back`
    - `select_photo`
    - `crop`

App vẫn chịu trách nhiệm cho tracking thuộc nghiệp vụ app như screen app-owned, IAP/subscription/user profile, hoặc custom action.

### Firebase Analytics Custom Event

```kotlin
// Log custom event không có parameter
AdManager.instance.logFirebaseEvent("button_click")

// Log event với parameters
val bundle = Bundle().apply {
    putString("action", "click")
    putString("element", "generate_button")
}
AdManager.instance.logFirebaseEvent("app_action", bundle)
```

### User Properties App-Owned

```kotlin
import com.leansoft.ads.tracking.LeansoftTracking

// Demo không có IAP nên set mặc định. App có IAP cần cập nhật theo trạng thái thật.
LeansoftTracking.setIapUserState(LeansoftTracking.IapUserState.NEVER_PURCHASED)
LeansoftTracking.setIapUserState(LeansoftTracking.IapUserState.ACTIVE)
LeansoftTracking.setIapUserState(LeansoftTracking.IapUserState.EXPIRED)

// Khi app tự xử lý chọn ngôn ngữ
LeansoftTracking.setLanguageSelected("vi")

// Các thông tin app biết từ user/account
LeansoftTracking.setUserId(userId)
LeansoftTracking.setUserName(userName)
LeansoftTracking.setUserEmail(userEmail)
LeansoftTracking.setAgeRange("18 - 24")
LeansoftTracking.setGender("unknown")
```

### Screen View App-Owned

Các màn thuộc SDK/prehome/image picker sẽ được SDK log trong phạm vi SDK quản lý. Với màn riêng của app, app tự log.

Khi prehome kết thúc, SDK truyền `previous_screen` trong `bundle` của `finishOnboarding(bundle)`. App cần forward bundle đó sang Home bằng `putExtras(bundle)`, rồi đọc lại để log Home đúng màn nguồn:

```kotlin
LeansoftTracking.trackScreenShow(
    "home",
    "in-app",
    null,
    intent.getStringExtra("previous_screen"),
    null,
    null
)
```

### Tracking khi mở Select Photo

Khi app mở picker từ Home, AI tool, Image to video hoặc Image to image, truyền context để SDK bắn `screen_show` của `select_photo` đủ `previous_screen`, `transition_action`, `transition_element`:

```kotlin
imagePickerLauncher.launch(
    LeansoftImagePickerOptions.builder()
        .setAllowMultiple(false)
        .setCropEnabled(true)
        .setTitle("Select photo")
        .setCropTitle("Crop image")
        .setTrackingContext("home", "click", "add_photo_button")
        .build()
)
```

App mẫu đã có nút `Open select photo` ở màn Home để member xem trực tiếp cách tích hợp.

Với crop-only/direct crop, vẫn truyền `.setTrackingContext(...)` để event `screen_show` của `crop` có đủ `previous_screen`, `transition_action`, `transition_element`.

### Product Events App-Owned

Các event dưới đây phụ thuộc nghiệp vụ từng app nên app tự log theo tracking plan:

- `app_action`: click/swipe/logic product như generate, save, share, retry.
- `item_view`: view paywall/package/item.
- `iap_purchase`: mua IAP/subscription thành công.
- `iap_convert`: convert trial/subscription.
- `iap_renew`: gia hạn subscription.
- `iap_refund`: refund.
- `iap_cancel`: hủy subscription.

### AppsFlyer

```kotlin
import com.leansoft.ads.tracking.LeansoftTracking

// Khởi tạo AppsFlyer SDK
AdManager.instance.startAppsflyerSdk(
    key = "YOUR_APPSFLYER_DEV_KEY",
    conversationListener = object : AppsFlyerConversionListener {
        override fun onConversionDataSuccess(data: Map<String, Any>) {
            // Nếu app custom listener, bắt buộc forward data này để SDK set attribution user properties.
            LeansoftTracking.setAttributionProperties(data)
        }
        override fun onConversionDataFail(error: String) {}
        override fun onAppOpenAttribution(data: Map<String, String>) {}
        override fun onAttributionFailure(error: String) {}
    },
    showDebug = BuildConfig.DEBUG
)

// Log custom AppsFlyer event
val params = hashMapOf<String, Any>(
    "af_revenue" to 0.5,
    "af_currency" to "USD"
)
AdManager.instance.logAfEvent("af_purchase", params)
```

---

## Đánh giá ứng dụng

```kotlin
AdManager.instance.showRatingApp(supportFragmentManager) { result ->
    when (result) {
        RatingResult.SUCCESSFULLY -> {
            // Người dùng đã đánh giá
        }
        RatingResult.FEEDBACK -> {
            // Người dùng gửi feedback
        }
        RatingResult.CANCELED -> {
            // Người dùng hủy
        }
        RatingResult.ERROR -> {
            // Lỗi
        }
    }
}
```

---

## Các hằng số quan trọng

### AdPlacement - Placement có sẵn

```kotlin
// Splash
AdPlacement.BANNER_SPLASH.placement          // "banner_splash"
AdPlacement.INTER_SPLASH.placement           // "inter_splash"
AdPlacement.INTER_SPLASH_BACKUP.placement    // "inter_splash_backup"
AdPlacement.NATIVE_FULL_SPLASH.placement     // "native_full_splash"

// Language Selection
AdPlacement.NATIVE_LANGUAGE.placement        // "native_language"

// Onboarding
AdPlacement.NATIVE_OBD_1.placement           // "native_obd_1"
AdPlacement.NATIVE_OBD_2.placement           // "native_obd_2"
AdPlacement.NATIVE_OBD_3.placement           // "native_obd_3"
AdPlacement.NATIVE_OBD_4.placement           // "native_obd_4"
AdPlacement.NATIVE_OBD_FULL_1.placement      // "native_obd_full_1"
AdPlacement.NATIVE_OBD_FULL_2.placement      // "native_obd_full_2"
AdPlacement.NATIVE_OBD_FULL_3.placement      // "native_obd_full_3"

// Other
AdPlacement.NATIVE_CLICK.placement           // "native_click"
AdPlacement.NATIVE_UNINSTALL.placement       // "native_uninstall"
```

### AdType

```kotlin
AdType.BANNER
AdType.NATIVE
AdType.INTER
AdType.REWARD
AdType.INTER_REWARD
AdType.AOA          // App Open Ad
```

### AdStatus

```kotlin
AdStatus.NONE       // Chưa có ad
AdStatus.LOADING    // Đang tải
AdStatus.LOADED     // Đã tải xong, sẵn sàng hiện
AdStatus.FAILED     // Tải thất bại
```

---

## Quản lý trạng thái hiển thị

```kotlin
// Kiểm tra có thể hiện App Resume Ad không
val canShow = AdManager.instance.checkCanShowAdResume()

// Thủ công tắt App Resume Ad (ví dụ: đang ở màn hình thanh toán)
AdManager.instance.canShowAdResume = false

// Xóa tất cả quảng cáo (khi người dùng mua Premium)
AdManager.instance.removeAllAds()

// Hiện/ẩn loading dialog thủ công
AdManager.instance.showLoadingAdDialog()
AdManager.instance.dismissLoadingADDialog()

// Cập nhật activity hiện tại (nếu không dùng lifecycle tự động)
AdManager.instance.setCurrentActivity(activity)

// Thêm test device ID (chỉ dùng khi debug)
AdManager.instance.setTestDeviceIDs(listOf("YOUR_DEVICE_ID"))
```

---

## Lắng nghe sự kiện quảng cáo toàn màn hình

```kotlin
override fun onResume() {
    super.onResume()
    AdManager.instance.setAdFullScreenImpressionListener { placement, adType, onFinished ->
        // placement: tên placement vừa hiện
        // adType: loại quảng cáo
        // onFinished: callback sau khi xử lý xong (truyền true/false)
        
        // Ví dụ: hiện native full sau khi interstitial kết thúc
        AdManager.instance.showNativeFullDialog(
            supportFragmentManager, "native_after_inter"
        ) {
            onFinished(true)
        }
        true // true = đã xử lý, false = bỏ qua
    }
}

override fun onPause() {
    super.onPause()
    AdManager.instance.clearAdFullScreenImpressionListener()
}
```

---

## Kiểm tra GDPR/UMP Consent

```kotlin
AdManager.instance.checkUMP { isConsentGiven ->
    if (isConsentGiven) {
        // Người dùng đã chấp nhận, tải quảng cáo bình thường
    } else {
        // Người dùng từ chối, không hiện quảng cáo hoặc hiện quảng cáo không cá nhân hóa
    }
}
```

---

*SDK Version: 1.1.2 | Android API 24+*
