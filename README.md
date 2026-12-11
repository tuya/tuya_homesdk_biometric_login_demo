# 涂鸦 Android 生物识别登录 SDK 接入

## 1. 配置涂鸦 SDK 应用

在涂鸦开发者平台创建 Android SDK 应用。应用包名需与项目的 `applicationId` 一致，本 Demo 的包名为 `com.thingclips.smart.biometrics_login`。登记运行该应用的签名证书 SHA-256，并获取对应的 AppKey 和 AppSecret。可运行 `./gradlew :app:signingReport` 查看证书指纹。[涂鸦 Android SDK 接入文档](https://developer.tuya.com/en/docs/app-development/integrated?id=Ka69nt96cw0uj)

## 2. 添加依赖

在 `settings.gradle.kts` 的 `dependencyResolutionManagement.repositories` 中添加涂鸦 Maven 仓库。

```kotlin
maven { url = uri("https://maven-other.tuya.com/repository/maven-releases/") }
maven { url = uri("https://maven-other.tuya.com/repository/maven-commercial-releases/") }
```

在应用模块的 `build.gradle.kts` 中添加依赖。以下版本与本 Demo 一致。将从开发者平台下载的安全组件 AAR 放入应用模块的 `libs/`。

```kotlin
dependencies {
    implementation("com.thingclips.smart:thingsmart:6.11.6")
    implementation("com.thingclips.smart:thingsmart-biometrics-login:1.0.2")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
}
```

## 3. 初始化 Home SDK

运行本 Demo 时，在 `~/.gradle/gradle.properties` 填写以下两项，也可以设置同名环境变量。构建脚本会将它们注入应用清单中的 `THING_SMART_APPKEY` 和 `THING_SMART_SECRET`。

```properties
THING_SMART_APPKEY=
THING_SMART_SECRET=
```

接入自己的应用时，参考本 Demo 的 [AndroidManifest.xml](app/src/main/AndroidManifest.xml) 配置 SDK 元数据及 `INTERNET`、`USE_BIOMETRIC`、`USE_FINGERPRINT` 权限，并在清单登记的 `Application.onCreate()` 中调用 `ThingHomeSdk.init(this)`。

## 4. 启用和使用生物识别登录

1. 用户先通过账号密码登录。记录登录返回的 `uid`，以及本次登录使用的 `accountName` 和 `countryCode`。
2. 调用 `ThingBiometricsLoginSDK.getInstance()` 获取 SDK 实例。用 `isSupportBiometricLogin(activity)` 检查设备支持情况，引导用户在系统设置中录入生物识别信息。
3. 在登录后的页面调用 `enableBiometricLogin(activity, uid, callback)`，在 `onSuccess` 回调后显示已启用状态。[启用示例](app/src/main/java/com/thingclips/smart/biometrics_login/HomeActivity.kt)
4. 下次登录时，用 `isBiometricLoginEnabled(uid)` 和 `hasBiometricChanged(uid)` 检查账号是否已启用以及生物识别信息是否变更。满足登录条件时调用 `authenticate(activity, uid, accountName, countryCode, callback)`。如果录入信息发生变更，引导用户用账号密码登录后重新启用。[登录示例](app/src/main/java/com/thingclips/smart/biometrics_login/BiometricLoginActivity.kt)
5. 使用 `IThingBiometricFingerCallback` 处理结果。`onBiometricAuthenticated()` 可用于显示设备识别通过后的等待状态，收到 `onSuccess(user)` 后再更新会话。`onError` 和 `onNegative` 分别处理失败和取消。
