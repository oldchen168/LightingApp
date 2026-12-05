# 人像打光大师 (LightingApp)

对照视频中的 **ChatGPT 24 种光效隐藏指令** 制作的 Android 人像重打光 App。

## 功能

- 从相册选择人像照片
- 24 种专业打光效果按钮（中英文 + 描述）
- 点击效果后生成对应 prompt，调用 AI 进行重打光
- 结果可一键保存到手机相册
- 支持用户自行填写 OpenAI API Key

## 24 种光效列表

1. Rembrandt（伦勃朗光）
2. Clamshell（蚌壳光）
3. Split Lighting（分割光）
4. High Key（高调光）
5. Venetian Blinds（百叶窗光）
6. Hard Top Light（顶部硬光）
7. Low Key（低调光）
8. Direct Flash（直闪）
9. Dappled Light（斑驳光）
10. Overcast Soft Light（阴天柔光）
11. Golden Hour（黄金时刻）
12. Sodium Vapor（钠灯）
13. Fluorescent（荧光灯）
14. Practicals Only（仅实用光）
15. Candle Light（烛光）
16. Firelight（火光）
17. Moonlight（月光）
18. Flashlight（手电筒）
19. Underlighting（底光）
20. Red Emergency（红色应急灯）
21. Lightning Flash（闪电）
22. Backlit Silhouette（逆光剪影）
23. Rim Light（轮廓光）
24. Colored Gels（彩色凝胶）

## 如何运行（本地）

1. 用 **Android Studio**（推荐最新稳定版）打开本项目根目录
2. 等待 Gradle 同步完成
3. 连接真机或启动模拟器，点击 Run
4. 首次使用请点击右上角钥匙图标，填入你的 OpenAI API Key

## 上传 GitHub 自动生成可安装 APK（推荐）

项目已包含 GitHub Actions 配置（`.github/workflows/build-apk.yml`）。

### 步骤：

1. 在 GitHub 新建一个**空仓库**（例如命名为 `LightingApp`）
2. 把本项目所有文件上传上去（网页拖拽上传或使用 Git 命令都可以）
3. 推送到 `main` 或 `master` 分支后，GitHub 会自动开始构建
4. 打开仓库的 **Actions** 页面 → 点击最新的工作流运行记录
5. 在底部 **Artifacts** 区域下载 `LightingApp-debug`，解压即可得到 `.apk` 文件
6. 把 APK 传到手机上直接安装（需允许“未知来源”安装）

也可以在 Actions 页面手动点击 **Run workflow** 触发构建。

> 构建大约需要 3～6 分钟。第一次构建会下载依赖，稍慢一些。

## 关于 AI 生成

当前代码中的 `generateRelight` 函数已预留完整的 OpenAI `images/edits` 调用示例（已注释）。

**默认是演示模式**（直接返回原图），避免没有 Key 时崩溃。

要启用真实生成：

1. 打开 `MainActivity.kt`
2. 找到 `generateRelight` 函数
3. 取消注释 API 调用部分，并删除最后的「返回原图」逻辑

### 更好的模型推荐（身份保持更好）

真正做「只改光影、人物身份高度一致」时，推荐替换为：

- **IC-Light**（lllyasviel）—— 专为 relight 设计
- Flux Kontext / 类似 img2img 模型
- Rewind.ai / Freepik Relight 等专业接口

把对应 API 的请求代码替换进 `generateRelight` 即可。

## 项目结构

```
LightingApp/
├── app/
│   └── src/main/
│       ├── java/com/example/lightingapp/
│       │   ├── MainActivity.kt          # 主界面 + 逻辑
│       │   └── LightingStyles.kt        # 24 种光效数据与 prompt
│       ├── res/
│       └── AndroidManifest.xml
├── build.gradle.kts
└── settings.gradle.kts
```

## 权限说明

- 网络（调用 AI）
- 读取图片（选择照片）
- 写入相册（保存结果）

---

有问题或想增加本地模型 / 其他 API 支持，可以继续告诉我。
