# 轻连 Little 1.7 · 许可证改为 MITNC-1.1

独立包名 **io.ql.little**，versionCode **8**。保留中文 / English / 跟随系统，沿用原签名，不替换标准版。

## 本次改动

- **许可证改为 MIT + No Capture License (MITNC-1.1)**：仓库根 `LICENSE` 与安装包内 `assets/licenses/MITNC-1.1.txt` 为上游 https://github.com/the-shop/mitnc `v1.1` 原文，仅将版权人改为 `guhaoxin123`。旧的 `COPYING`（GPL-3.0）已从仓库移除。
- `assets/licenses/NOTICE.txt` 更新：自身代码按 MITNC-1.1；随附的受限 Mihomo（GNU GPL v3）、Leaf、JNA、SnakeYAML 等第三方组件保留各自上游许可，许可文本仍在包内。
- 功能、协议、更新通道与 1.6 相同：主通道 `guhaoxin123/qinglian-little`，旧共享仓库仅在主仓库缺失时作为迁移桥；直连优先、镜像兜底，字节仍须匹配 GitHub 摘要与原签名。
- 不新增权限、不换签名钥匙、不改变 15,000,000 字节上限。

## 本轮验证

- 设备端 aapt2 / javac / D8 / apksigner 构建成功；versionCode 8，versionName 1.7，arm64-v8a，Android 7+，签名证书仍为 `0a9a6adf…eec951`，APK 低于 15,000,000 字节上限。
- 离线测试全部通过（含许可文件检查），详见 `verification/1.7`。
- **未安装本 APK，未执行真实设备升级测试。**

## 发行附件

- qinglian-little_1.7-arm64.apk
- qinglian-little_1.7-source.tgz
- SHA256SUMS.txt

## English

The project's own code is now licensed under the MIT + No Capture License (MITNC-1.1) from https://github.com/the-shop/mitnc (v1.1, copyright holder line changed). Bundled third-party components (restricted Mihomo under GPL v3, Leaf, JNA, SnakeYAML, …) keep their upstream licenses. No functional, protocol, permission or signing changes versus 1.6. versionCode 8, versionName 1.7.
