# 都会工坊

大都会（METROPOLIS）创意工坊的第三方非官方安卓客户端。

一个原生 Java 写的轻量客户端：在手机上浏览玩家晒城市、创意工坊的模组与资产，查看官方公告与历史版本，本地离线 3D 预览模型，并把数值 / 建筑内容包一键写入游戏 Mods 目录；道路 / 路网模板则保存到公共下载目录，走游戏内对应入口，不写入 Mods。

> 本项目是第三方爱好者工具，与《大都会》游戏开发组没有任何隶属或合作关系。详见 [NOTICE.md](NOTICE.md)。

## 功能

- **首页**：本应用提示、下载最新版游戏、检查更新、官方公告、玩家晒城市、热门模组与资产。
- **创意工坊**：作品搜索、分类（全部 / 道路 / 建筑 / 路网模板 / 数值 Mod）、排序（最多赞 / 最多下载 / 最新）、两列 / 三列 / 列表布局。
- **作品详情**：图文介绍、版本与下载量、下载 / 保存资产包、复制链接、用其他应用打开。
- **本地 3D 预览**：离线查看已下载或导入的 `.glb` / `.gltf` / `.zip` 模型，支持拖动旋转、双指缩放。
- **一键导入游戏**：先下载并检查资产包，通过后再申请写入权限；数值 / 建筑内容包写入 `Android/data/com.metropolisdev.metropolis/files/Mods/<包id>/`（Android 11+ 支持系统文件夹授权），道路 / 路网模板保存到 `Download/都会工坊/`，不写入 Mods。
- **问题反馈**：信息页、设置页与联系作者弹窗提供 GitHub Issues 直达入口。
- **下载管理**：查看本应用的下载任务，支持安装、取消、删除已下载文件。
- **历史版本与公告**：按安卓 / 苹果区分历史版本，公告支持图文展示。
- **其他**：深色模式、主题色、默认跟随系统语言的多语言界面（简体中文、繁體中文、English、日本語、한국어、Español、Français、Deutsch、Português、Русский、العربية、हिन्दी、Bahasa Indonesia、Tiếng Việt、ไทย、Türkçe、Italiano）、我的收藏、最近浏览、粘贴链接打开、检查游戏版本更新、软件更新日志、常见问题。
- **隐私友好**：无后台服务器、无账号体系、无第三方统计 SDK；所有权限在使用前都会先弹窗说明并征求同意，可在「授权管理」中统一查看与撤回。

## 截图

宣传海报见项目根目录 `都会工坊-横屏海报.png`，应用图标见 `都会工坊-图标.png`。如需在 README 展示真机截图，可自行放入 `docs/screenshots/` 后替换本段。

## 环境要求

- 最低 Android 7.0（API 24），目标 SDK 34
- 构建依赖：JDK 8+、Android SDK Build-Tools（`aapt2`、`d8`、`zipalign`、`apksigner`）、`android.jar`（API 34）、Eclipse ECJ 编译器
- 本项目不使用 Gradle，通过 `android/workshop-app/build.sh` 直接调用构建工具链编译

## 构建

参考 `android/workshop-app/build.sh`，核心步骤：

1. `aapt2 compile` 编译资源，`aapt2 link` 生成 `R.java` 与未签名 APK
2. 用 `ecj` 编译 `src/` 与生成的 `R.java`
3. `d8` 生成 `classes.dex` 并打入 APK
4. `zipalign` 对齐，`apksigner` 使用你自己的 keystore 签名

注意：仓库中不包含签名密钥与构建工具链。请自行准备 `keystore.jks` 并在本地配置签名参数，**不要把他人的签名密钥提交到版本库**。

## 项目结构

```
android/workshop-app/
├── AndroidManifest.xml
├── build.sh                 # 构建脚本（需按本机环境修改路径与签名配置）
├── res/                     # 图标、字符串、快捷方式等资源
└── src/ca/noban/metropolis/workshop/
    ├── MainActivity.java    # 全部界面与交互逻辑
    ├── Net.java             # 网络请求封装
    ├── Parsers.java         # 官网 HTML 解析
    ├── ImageLoader.java     # 图片加载与缓存
    ├── Glb.java             # GLB 解析
    ├── ModelView.java       # 3D 视图
    ├── AutoImporter.java    # 资产包识别与导入
    ├── FileShareProvider.java
    ├── GlyphDrawable.java
    └── LoadingView.java     # 加载动画
```

## 数据来源

应用内容来自大都会官方网站 `https://noban.ca` 的公开页面（城市、工坊、历史版本、公告），客户端仅做展示与下载。


## 软件更新

应用内的「检查软件更新」读取本仓库的 GitHub Releases：

- 发布新版本时新建 Release，**标签写版本号**（如 `v1.0.1`，必须比当前版本大），并把签名后的 APK 上传到附件（Assets）。
- 应用会对比版本号、展示 Release 说明，并下载最新 Release 中的 `.apk` 附件。
- 国内网络无法访问 GitHub 时，应用会提示并可跳转发布页手动下载。

## 协议与声明

- 开源许可证见 [LICENSE](LICENSE)
- 非官方声明与内容版权说明见 [NOTICE.md](NOTICE.md)
- 参与贡献见 [CONTRIBUTING.md](CONTRIBUTING.md)
- 安全问题反馈见 [SECURITY.md](SECURITY.md)

## 联系作者

- QQ：3533212525
- 仅用于本软件自身的反馈、建议与问题报告，不是游戏官方客服渠道
