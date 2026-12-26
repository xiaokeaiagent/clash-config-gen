package com.clashconfig.gen;

import java.util.List;
import java.util.Map;

/** 生成 Clash Meta 完整 YAML。纯 Java，可桌面自测。 */
public class YamlGen {

    public static String generate(List<NodeParser.Node> nodes) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Clash Meta 配置 - 由 Clash 配置生成器生成\n");
        sb.append("mixed-port: 7890\n");
        sb.append("allow-lan: false\n");
        sb.append("mode: rule\n");
        sb.append("log-level: info\n");
        sb.append("ipv6: false\n");
        sb.append("unified-delay: true\n");
        sb.append("tcp-concurrent: true\n\n");

        sb.append("dns:\n");
        sb.append("  enable: true\n");
        sb.append("  ipv6: false\n");
        sb.append("  enhanced-mode: fake-ip\n");
        sb.append("  fake-ip-range: 198.18.0.1/16\n");
        sb.append("  fake-ip-filter:\n");
        sb.append("    - '*.lan'\n");
        sb.append("    - '*.local'\n");
        sb.append("    - '+.msftconnecttest.com'\n");
        sb.append("  default-nameserver:\n");
        sb.append("    - 223.5.5.5\n");
        sb.append("    - 119.29.29.29\n");
        sb.append("  nameserver:\n");
        sb.append("    - https://dns.alidns.com/dns-query\n");
        sb.append("    - https://doh.pub/dns-query\n");
        sb.append("  proxy-server-nameserver:\n");
        sb.append("    - https://dns.alidns.com/dns-query\n");
        sb.append("  nameserver-policy:\n");
        sb.append("    'geosite:cn,private':\n");
        sb.append("      - https://dns.alidns.com/dns-query\n");
        sb.append("      - https://doh.pub/dns-query\n\n");

        sb.append("proxies:\n");
        for (NodeParser.Node n : nodes) appendProxy(sb, n);
        sb.append("\n");

        sb.append("proxy-groups:\n");
        sb.append("  - name: 🚀 节点选择\n");
        sb.append("    type: select\n");
        sb.append("    proxies:\n");
        sb.append("      - ♻️ 自动测速\n");
        for (NodeParser.Node n : nodes) sb.append("      - ").append(q(n.name)).append("\n");
        sb.append("      - DIRECT\n");
        sb.append("  - name: ♻️ 自动测速\n");
        sb.append("    type: url-test\n");
        sb.append("    url: http://www.gstatic.com/generate_204\n");
        sb.append("    interval: 300\n");
        sb.append("    tolerance: 50\n");
        sb.append("    proxies:\n");
        for (NodeParser.Node n : nodes) sb.append("      - ").append(q(n.name)).append("\n");
        sb.append("\n");

        sb.append("rules:\n");
        sb.append("  - DOMAIN-SUFFIX,meta.ai,🚀 节点选择\n");
        sb.append("  - DOMAIN-SUFFIX,facebook.com,🚀 节点选择\n");
        sb.append("  - DOMAIN-SUFFIX,fbcdn.net,🚀 节点选择\n");
        sb.append("  - DOMAIN-SUFFIX,instagram.com,🚀 节点选择\n");
        sb.append("  - GEOIP,LAN,DIRECT,no-resolve\n");
        sb.append("  - GEOIP,CN,DIRECT\n");
        sb.append("  - MATCH,🚀 节点选择\n");
        return sb.toString();
    }

    private static void appendProxy(StringBuilder sb, NodeParser.Node n) {
        Map<String, String> p = n.params;
        sb.append("  - name: ").append(q(n.name)).append("\n");
        sb.append("    type: ").append(n.type).append("\n");
        sb.append("    server: ").append(q(n.server)).append("\n");
        sb.append("    port: ").append(n.port).append("\n");
        sb.append("    udp: true\n");

        if ("hysteria2".equals(n.type)) {
            sb.append("    password: ").append(q(n.password)).append("\n");
            String sni = first(p, "sni", "peer");
            if (!sni.isEmpty()) sb.append("    sni: ").append(q(sni)).append("\n");
            if (truthy(p.get("insecure")) || truthy(p.get("allowInsecure")))
                sb.append("    skip-cert-verify: true\n");
            if (!empty(p.get("obfs"))) {
                sb.append("    obfs: ").append(q(p.get("obfs"))).append("\n");
                if (!empty(p.get("obfs-password")))
                    sb.append("    obfs-password: ").append(q(p.get("obfs-password"))).append("\n");
            }
            if (!empty(p.get("up"))) sb.append("    up: ").append(q(p.get("up"))).append("\n");
            if (!empty(p.get("down"))) sb.append("    down: ").append(q(p.get("down"))).append("\n");
            if (!empty(p.get("alpn"))) appendList(sb, "alpn", p.get("alpn"));
        } else if ("shadowsocks".equals(n.type)) {
            sb.append("    cipher: ").append(q(n.cipher)).append("\n");
            sb.append("    password: ").append(q(n.password)).append("\n");
            String plugin = p.get("plugin");
            if (!empty(plugin)) {
                // plugin=obfs-local;obfs=http;obfs-host=xxx 或 v2ray-plugin;...
                String[] parts = plugin.split(";");
                String pname = parts[0].trim();
                if (pname.contains("obfs")) pname = "obfs";
                sb.append("    plugin: ").append(q(pname)).append("\n");
                sb.append("    plugin-opts:\n");
                for (int i = 1; i < parts.length; i++) {
                    int eq = parts[i].indexOf('=');
                    if (eq > 0) {
                        String k = parts[i].substring(0, eq).trim();
                        String v = parts[i].substring(eq + 1).trim();
                        if ("obfs".equals(k)) k = "mode";
                        if ("obfs-host".equals(k)) k = "host";
                        sb.append("      ").append(k).append(": ").append(q(v)).append("\n");
                    }
                }
            }
        } else if ("vless".equals(n.type)) {
            sb.append("    uuid: ").append(q(n.uuid)).append("\n");
            String flow = p.get("flow");
            if (!empty(flow)) sb.append("    flow: ").append(q(flow)).append("\n");
            appendTlsAndTransport(sb, n, true);
        } else if ("trojan".equals(n.type)) {
            sb.append("    password: ").append(q(n.password)).append("\n");
            appendTlsAndTransport(sb, n, false);
        } else if ("vmess".equals(n.type)) {
            sb.append("    uuid: ").append(q(n.uuid)).append("\n");
            sb.append("    alterId: ").append(NodeParser.parseInt(p.get("aid"), 0)).append("\n");
            sb.append("    cipher: ").append(q(n.cipher)).append("\n");
            boolean tls = "tls".equalsIgnoreCase(p.get("tls"));
            sb.append("    tls: ").append(tls).append("\n");
            if (tls) {
                String sni = first(p, "sni", "host");
                if (!sni.isEmpty()) sb.append("    servername: ").append(q(sni)).append("\n");
                if (!empty(p.get("fp"))) sb.append("    client-fingerprint: ").append(q(p.get("fp"))).append("\n");
                if (!empty(p.get("alpn"))) appendList(sb, "alpn", p.get("alpn"));
            }
            appendTransport(sb, p.get("net"), p.get("host"), p.get("path"), p.get("serviceName"));
        }
    }

    private static void appendTlsAndTransport(StringBuilder sb, NodeParser.Node n, boolean isVless) {
        Map<String, String> p = n.params;
        String security = p.get("security");
        boolean reality = "reality".equalsIgnoreCase(security);
        boolean tls = reality || "tls".equalsIgnoreCase(security) || !isVless; // trojan 默认 TLS
        sb.append("    tls: ").append(tls).append("\n");
        if (tls) {
            String sni = first(p, "sni", "peer");
            if (!sni.isEmpty()) sb.append("    servername: ").append(q(sni)).append("\n");
            if (truthy(p.get("allowInsecure")) || truthy(p.get("insecure")))
                sb.append("    skip-cert-verify: true\n");
            if (!empty(p.get("fp"))) sb.append("    client-fingerprint: ").append(q(p.get("fp"))).append("\n");
            else if (reality) sb.append("    client-fingerprint: chrome\n");
            if (!empty(p.get("alpn"))) appendList(sb, "alpn", p.get("alpn"));
            if (reality) {
                sb.append("    reality-opts:\n");
                sb.append("      public-key: ").append(q(p.getOrDefault("pbk", ""))).append("\n");
                if (!empty(p.get("sid")))
                    sb.append("      short-id: ").append(q(p.get("sid"))).append("\n");
            }
        }
        appendTransport(sb, p.get("type"), first(p, "host", ""), p.get("path"), p.get("serviceName"));
    }

    private static void appendTransport(StringBuilder sb, String net, String host, String path, String serviceName) {
        if (net == null) net = "";
        net = net.toLowerCase();
        if ("ws".equals(net)) {
            sb.append("    network: ws\n");
            sb.append("    ws-opts:\n");
            sb.append("      path: ").append(q(empty(path) ? "/" : path)).append("\n");
            if (!empty(host)) {
                sb.append("      headers:\n");
                sb.append("        Host: ").append(q(host)).append("\n");
            }
        } else if ("grpc".equals(net)) {
            sb.append("    network: grpc\n");
            sb.append("    grpc-opts:\n");
            sb.append("      grpc-service-name: ").append(q(empty(serviceName) ? "" : serviceName)).append("\n");
        } else if ("h2".equals(net) || "http".equals(net)) {
            sb.append("    network: h2\n");
            sb.append("    h2-opts:\n");
            if (!empty(host)) appendList(sb, "host", host, 6);
            if (!empty(path)) sb.append("      path: ").append(q(path)).append("\n");
        }
        // tcp/raw 不写 network
    }

    private static void appendList(StringBuilder sb, String key, String csv) {
        appendList(sb, key, csv, 4);
    }

    private static void appendList(StringBuilder sb, String key, String csv, int indent) {
        String pad = "    ".substring(0, Math.min(indent, 4));
        if (indent > 4) pad = "      ";
        sb.append(pad).append(key).append(":\n");
        for (String v : csv.split(",")) {
            v = v.trim();
            if (!v.isEmpty()) sb.append(pad).append("  - ").append(q(v)).append("\n");
        }
    }

    static String q(String s) {
        if (s == null) s = "";
        return "'" + s.replace("'", "''") + "'";
    }

    static boolean empty(String s) { return s == null || s.isEmpty(); }
    static boolean truthy(String s) { return "1".equals(s) || "true".equalsIgnoreCase(s == null ? "" : s); }
    static String first(Map<String, String> p, String... keys) {
        for (String k : keys) if (!empty(p.get(k))) return p.get(k);
        return "";
    }
}
