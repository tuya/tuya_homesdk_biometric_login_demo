# Tuya Home SDK 生物识别登录 Demo

在涂鸦开发者平台创建自己的 Android SDK 应用，将包名设为 `com.thingclips.smart.biometrics_login`，并登记用于构建的签名证书 SHA-256。Debug 默认使用本机的 Android debug 签名，可以用 `./gradlew :app:signingReport` 查看证书指纹。[涂鸦 SDK 接入文档](https://developer.tuya.com/en/docs/app-development/integrated?id=Ka69nt96cw0uj)

在用户目录的 `~/.gradle/gradle.properties` 设置以下属性，或在 CI 中注入同名环境变量。环境变量优先。填写 SDK 应用的实际配置后，运行 `./gradlew :app:assembleDebug`。

```properties
THING_SMART_APPKEY=
THING_SMART_SECRET=
```

如需签名 release 构建，额外配置以下四项。签名文件支持绝对路径和相对于项目根目录的路径。四项均未设置时，`./gradlew :app:assembleRelease` 生成未签名 APK。

```properties
DEMO_RELEASE_STORE_FILE=
DEMO_RELEASE_STORE_PASSWORD=
DEMO_RELEASE_KEY_ALIAS=
DEMO_RELEASE_KEY_PASSWORD=
```

SDK 参数会随应用打包。请在开发者平台配置实际分发证书的 SHA-256，并将本地配置、密钥库和构建产物留在仓库之外。
