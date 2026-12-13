package com.echogarden.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

/**
 * 解析真实客户端 IP。
 *
 * <p>默认不信任任何转发头：只有当直连地址（remoteAddr）是可信代理时，
 * 才沿 X-Forwarded-For 链向左回溯，跳过同样可信的代理，取第一个不可信地址。
 * 这样直连后端的攻击者伪造 X-Forwarded-For 无法绕过按 IP 限流。
 *
 * <p>可信代理默认只有 loopback（本机 Nginx 反代的常见部署）；
 * 代理在其它机器 / 容器网段时，通过 {@code blog.trusted-proxies}
 * （环境变量 {@code TRUSTED_PROXIES}）追加，逗号分隔，支持单个 IP 与 CIDR，
 * 例如 {@code 172.17.0.1,10.0.0.0/8}。
 */
@Component
public class RequestUtils {

    private static volatile List<IpRange> trustedProxies = defaultTrusted();

    public RequestUtils(@Value("${blog.trusted-proxies:}") String configured) {
        List<IpRange> ranges = defaultTrusted();
        if (configured != null && !configured.isBlank()) {
            for (String part : configured.split(",")) {
                IpRange range = IpRange.parse(part.trim());
                if (range != null) {
                    ranges.add(range);
                }
            }
        }
        trustedProxies = List.copyOf(ranges);
    }

    private static List<IpRange> defaultTrusted() {
        List<IpRange> ranges = new ArrayList<>();
        ranges.add(IpRange.parse("127.0.0.0/8"));
        ranges.add(IpRange.parse("::1/128"));
        return ranges;
    }

    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String remote = normalize(request.getRemoteAddr());
        if (remote == null) {
            return "unknown";
        }
        if (!isTrustedProxy(remote)) {
            // 直连请求：转发头一律不信
            return remote;
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            String[] hops = forwardedFor.split(",");
            String current = remote;
            // 从最右（离我们最近的代理）向左走：当前节点可信时，
            // 它记录的上一跳才可信；遇到第一个不可信地址即为客户端。
            for (int i = hops.length - 1; i >= 0; i--) {
                if (!isTrustedProxy(current)) {
                    break;
                }
                String hop = normalize(hops[i]);
                if (hop == null) {
                    break;
                }
                current = hop;
            }
            return current;
        }

        String realIp = normalize(request.getHeader("X-Real-IP"));
        return realIp != null ? realIp : remote;
    }

    static boolean isTrustedProxy(String ip) {
        byte[] bytes = parseIp(ip);
        if (bytes == null) {
            return false;
        }
        for (IpRange range : trustedProxies) {
            if (range.contains(bytes)) {
                return true;
            }
        }
        return false;
    }

    /** 去空白、去 IPv6 方括号与 zone id，并校验确实是 IP 字面量。 */
    private static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String ip = raw.trim();
        if (ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            return null;
        }
        if (ip.startsWith("[") && ip.endsWith("]")) {
            ip = ip.substring(1, ip.length() - 1);
        }
        int zone = ip.indexOf('%');
        if (zone >= 0) {
            ip = ip.substring(0, zone);
        }
        return parseIp(ip) != null ? ip : null;
    }

    /** 只解析 IP 字面量（不做 DNS 查询），非法返回 null。IPv4 映射地址归一为 4 字节。 */
    private static byte[] parseIp(String ip) {
        if (ip == null || ip.isEmpty()) {
            return null;
        }
        boolean ipv4 = ip.indexOf(':') < 0;
        if (ipv4 && !ip.matches("\\d{1,3}(\\.\\d{1,3}){3}")) {
            return null;
        }
        if (!ipv4 && !ip.matches("[0-9a-fA-F:]+(\\.\\d{1,3}(\\.\\d{1,3}){3})?")) {
            return null;
        }
        try {
            byte[] bytes = InetAddress.getByName(ip).getAddress();
            if (bytes.length == 16 && isIpv4Mapped(bytes)) {
                byte[] v4 = new byte[4];
                System.arraycopy(bytes, 12, v4, 0, 4);
                return v4;
            }
            return bytes;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isIpv4Mapped(byte[] bytes) {
        for (int i = 0; i < 10; i++) {
            if (bytes[i] != 0) {
                return false;
            }
        }
        return bytes[10] == (byte) 0xff && bytes[11] == (byte) 0xff;
    }

    private record IpRange(byte[] network, int prefixBits) {

        static IpRange parse(String raw) {
            if (raw == null || raw.isBlank()) {
                return null;
            }
            String addr = raw.trim();
            int prefix = -1;
            int slash = addr.indexOf('/');
            if (slash >= 0) {
                try {
                    prefix = Integer.parseInt(addr.substring(slash + 1).trim());
                } catch (NumberFormatException e) {
                    return null;
                }
                addr = addr.substring(0, slash).trim();
            }
            byte[] bytes = parseIp(addr);
            if (bytes == null) {
                return null;
            }
            int maxBits = bytes.length * 8;
            if (prefix < 0) {
                prefix = maxBits;
            }
            if (prefix > maxBits) {
                return null;
            }
            return new IpRange(bytes, prefix);
        }

        boolean contains(byte[] ip) {
            if (ip.length != network.length) {
                return false;
            }
            int fullBytes = prefixBits / 8;
            for (int i = 0; i < fullBytes; i++) {
                if (ip[i] != network[i]) {
                    return false;
                }
            }
            int remaining = prefixBits % 8;
            if (remaining == 0) {
                return true;
            }
            int mask = 0xff << (8 - remaining);
            return (ip[fullBytes] & mask) == (network[fullBytes] & mask);
        }
    }
}
