# 轻连 Little 1.6 · 独立仓库 + 镜像源

独立包名 **io.ql.little**，versionCode **7**。保留中文 / English / 跟随系统，沿用原签名，不替换标准版。

## 本次改动

- **新仓库主通道：** `guhaoxin123/qinglian-little`。源码、发行版和标签从这里开始独立维护，不再与标准版共用仓库。
- **旧共享仓库保留为一次性迁移桥：** 只有当新仓库不可用（404 / 没有 Little 发行）时，才查一次 `guhaoxin123/qinglian` 的 `little-v*` 记录，让已装的 1.5 客户端能直升 1.6。桥只在新仓库「不存在」时触发，速率限制、5xx 或网络故障不会被当作新仓库缺失而绕到旧仓库。
- **镜像源：** 和标准版一致的策略——GitHub 直连优先，失败时按顺序回落到 `https://ghfast.top/`、`https://gh-proxy.com/`；元数据可用 `https://cdn.gh-proxy.com/` 前缀代理兜底。首跳必须严格等于规范资产地址或「镜像前缀 + 规范地址」，后续跳转必须是 HTTPS、443、无用户信息、无片段。任何线路的字节都必须匹配 GitHub 的 SHA-256 与大小，再核对包名、版本递增和原签名。
- 翻页预算改为整个检查共享（最多 200 条记录），新仓库和旧仓库合计不会超过这个上限。
- 界面改为显示新仓库，并说明「直连优先、失败才用镜像、无论哪条线路都校验」。
- 保留 1.5 的应用更新、1.4 的应用排除与节点测速、1.3 的订阅自动更新及既有协议范围。Leaf、协议核心、JNA、SnakeYAML 等固定二进制输入不变。不新增权限、不换签名钥匙、构建口令仍只从环境变量读取。

## 网络、隐私与边界

- Little 自身 UID 固定排除 VPN：更新请求不走所选节点，GitHub / 镜像 / CDN 看到你的直连 IP，镜像运营者还能看到资产路径。
- 镜像失败、限速或返回错误页面只导致跳过该来源或本次失败，不会安装未通过校验的文件，也不会降级到 HTTP。
- 单包上限 15,000,000 字节；检查 45 秒、下载 300 秒。元数据不完整或超界即拒绝。
- 下载可能消耗移动流量；不会自动下载或静默安装，安装始终由你在系统确认界面点击。

## 本轮验证

- 设备端 aapt2 / javac / D8 / apksigner 构建成功；versionCode 7，versionName 1.6，arm64-v8a，Android 7+，签名证书仍为 `0a9a6adf…eec951`，APK 低于 15,000,000 字节上限。
- 新增 48 项镜像与双仓库回归（Update16Test，纯合成连接）：来源顺序、首跳精确匹配、明文/端口/用户信息拒绝、404 才回退旧仓库、403/429/5xx 不回退、坏字节跳过并继续下一条线路、全部失败不写文件、每条线路失败即断开连接。
- 既有 125 项更新回归（Update15Test）与 77 项缓存回归更新到镜像语义后全部通过；离线套件其余各项（538 / 110 / 98 / 19 / 33 / 50 / 44 等）全部通过。详见 verification/1.6。
- **未安装本 APK，未执行真实镜像下载或真实设备升级测试。**

## 发行附件

- qinglian-little_1.6-arm64.apk
- qinglian-little_1.6-source.tgz：源码、固定依赖对应源码、许可、构建与验证证据。
- SHA256SUMS.txt：安装包与源码包校验值。
- 同时发布到旧共享仓库作为迁移桥（标签 `little-v1.6`），新仓库使用同样标签。

## English

Little now lives in its own repository (`guhaoxin123/qinglian-little`); the shared repository is kept only as a one-time migration bridge that is consulted when the dedicated repository returns 404 or has no Little release — rate limits and server errors never fall back. Updates try GitHub directly first and fall back to two fixed HTTPS prefix mirrors, with metadata able to use `cdn.gh-proxy.com`; a mirror changes transport only, and every byte still has to match the GitHub digest plus the package name, increasing versionCode and original signature before you confirm installation in the system installer.
