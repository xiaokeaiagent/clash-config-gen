# Clash 配置生成器

**粘贴节点链接，一键生成能直接导入 Clash Meta 的完整配置。不用手写 YAML，不用对空格。**

<img width="1026" height="582" alt="image" src="https://github.com/user-attachments/assets/1ec84697-7a66-4f80-a052-4bc5197bf36e" />

<!-- 截图占位：发布前把 App 主界面截图放到 screenshots/main.png -->

## 这是什么

一个安卓小工具，专门给自建节点、机场节点用户生成 Clash Meta 配置文件。

你手里通常只有一条节点链接（`hy2://…`、`ss://…`、`vless://…`），但 Clash 要的是整份 YAML 配置。手写配置的痛点谁写谁知道：

- **空格对不齐**：YAML 缩进错一个空格，整份配置就报错，手机上改更痛苦
- **规则分流不会写**：国内直连、国外走代理、某些 App 流量被误判直连（比如 Muse / Meta 的域名被 GEOIP 判成国内直连，后台位置显示真实城市）
- **DNS 泄露**：没配 fake-ip，运营商能看到你查的域名；配错了还打不开网页
- **协议字段记不住**：Reality 的 `public-key`、`short-id`，Hysteria2 的 `sni`、`skip-cert-verify`，每次都要查

这个 App 把这些全包了：粘贴链接 → 自动识别解析 → 一键生成带好规则的完整配置 → 复制 / 保存 / 分享，导入 Clash 就能用。

## 功能

- **链接自动识别**：粘贴即可，一行一个，支持一次粘贴多个节点
- **支持协议**：
  - Hysteria2（`hysteria2://` / `hy2://`，含 obfs 混淆、SNI、跳过证书验证）
  - Shadowsocks（`ss://`，含 base64 编码、plugin 插件参数）
  - VLESS（`vless://`，含 Reality 的 pbk/sid/sni/flow、WS/gRPC 传输）
  - Trojan（`trojan://`，含 WS 传输）
  - VMess（`vmess://` base64 JSON，含 WS+TLS）
- **手动填写备选**：没有链接也能填 IP / 端口 / 密码 / 协议生成
- **生成的配置自带**：
  - `mixed-port: 7890`
  - fake-ip 模式 DNS + 国内 DoH，防 DNS 泄露
  - 代理组：🚀 节点选择（手动）+ ♻️ 自动测速（url-test）
  - 规则：Meta 系域名（meta.ai / facebook.com / fbcdn.net / instagram.com）强制走代理组，GEOIP CN 国内直连，其余走代理
- **导出方便**：一键复制、保存为 `.yaml` 文件、系统分享
- **纯本地**：配置在本机生成，不联网、不上传，节点密码不出手机
- **界面顺滑**：渐变头部、圆角卡片、入场与展开动画，深色模式自动跟随系统

## 用法三步

1. **粘贴**：把节点链接粘进输入框（可点「从剪贴板粘贴」），多个节点一行一个
2. **生成**：点「✨ 一键生成配置」
3. **导入**：复制或保存 `.yaml` 文件，在 Clash Meta / Clash Verge 里导入即可

## 下载

到本仓库 [Releases](../../releases) 页面下载最新版 `ClashConfigGen-v1.0.0.apk`，安装即可（安卓 9.0 及以上）。

## 说明

- 生成的配置适用于 Clash Meta（mihomo）内核的客户端，如 Clash Meta for Android、Clash Verge Rev、FlClash 等
- 节点链接包含你的服务器密码，请勿把生成的配置文件发到公开场合
- 本工具只生成配置，不提供节点、不代理流量
