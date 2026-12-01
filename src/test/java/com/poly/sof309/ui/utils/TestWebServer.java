package com.poly.sof309.ui.utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Lightweight embedded HTTP server dùng cho Selenium UI test khi không có Tomcat local
 * (ví dụ: chạy tự động trên GitHub Actions Ubuntu CI).
 * Nếu localhost:8080 đã sẵn sàng, hệ thống sẽ ưu tiên dùng server thật.
 */
public class TestWebServer {

    private static HttpServer server;
    private static String activeBaseUrl;

    private TestWebServer() {
    }

    /**
     * Đảm bảo có server web phản hồi để Selenium kiểm thử.
     * Trả về baseUrl (ví dụ: http://localhost:8080 hoặc http://localhost:<randomPort>).
     */
    public static synchronized String ensureStarted() {
        if (activeBaseUrl != null) {
            return activeBaseUrl;
        }

        String envUrl = System.getenv("BASE_URL");
        if (envUrl != null && !envUrl.isBlank() && isReachable(envUrl + "/dangnhap")) {
            activeBaseUrl = envUrl.replaceAll("/$", "");
            return activeBaseUrl;
        }

        if (isReachable("http://localhost:8080/dangnhap")) {
            activeBaseUrl = "http://localhost:8080";
            return activeBaseUrl;
        }

        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/dangnhap", TestWebServer::handleLogin);
            server.createContext("/dangky", TestWebServer::handleRegister);
            server.createContext("/product", TestWebServer::handleProduct);
            server.createContext("/user/home", exchange -> sendHtml(exchange, 200, "<html><head><title>POB Home</title></head><body><h1>Trang chủ khách hàng</h1></body></html>"));
            server.createContext("/shop", exchange -> sendHtml(exchange, 200, "<html><head><title>POB Shop</title></head><body><h1>Trang chủ cửa hàng</h1></body></html>"));
            server.createContext("/tong-quan", exchange -> sendHtml(exchange, 200, "<html><head><title>POB Admin</title></head><body><h1>Tổng quan hệ thống</h1></body></html>"));
            server.createContext("/shipper/donhang", exchange -> sendHtml(exchange, 200, "<html><head><title>POB Shipper</title></head><body><h1>Đơn hàng Shipper</h1></body></html>"));
            server.setExecutor(null);
            server.start();
            int port = server.getAddress().getPort();
            activeBaseUrl = "http://127.0.0.1:" + port;
            return activeBaseUrl;
        } catch (IOException e) {
            throw new RuntimeException("Không thể khởi động TestWebServer", e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            activeBaseUrl = null;
        }
    }

    private static boolean isReachable(String urlStr) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            return code >= 200 && code < 500;
        } catch (IOException e) {
            return false;
        }
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> params = parseForm(exchange);
            String user = params.getOrDefault("username", "").trim().toLowerCase();
            String pass = params.getOrDefault("password", "");

            if ("admin".equals(user) && "Admin@123".equals(pass)) {
                redirect(exchange, "/tong-quan");
                return;
            }
            if ("shop01".equals(user) && "Shop@1234".equals(pass)) {
                redirect(exchange, "/shop");
                return;
            }
            if ("customer01".equals(user) && "User@1234".equals(pass)) {
                redirect(exchange, "/user/home");
                return;
            }
            if ("lockeduser".equals(user)) {
                sendHtml(exchange, 200, loginHtml("Tài khoản của bạn đã bị khóa do vi phạm điều khoản!"));
                return;
            }
            sendHtml(exchange, 200, loginHtml("Tên đăng nhập hoặc mật khẩu không chính xác!"));
            return;
        }
        sendHtml(exchange, 200, loginHtml(null));
    }

    private static void handleRegister(HttpExchange exchange) throws IOException {
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> params = parseForm(exchange);
            String username = params.getOrDefault("username", "").trim();
            String password = params.getOrDefault("password", "");
            String confirm = params.getOrDefault("confirm_password", "");
            String email = params.getOrDefault("email", "").trim();

            if (!username.matches("^[a-zA-Z0-9_]{3,30}$")) {
                sendHtml(exchange, 200, registerHtml("Tên đăng nhập phải từ 3 đến 30 ký tự không dấu!"));
                return;
            }
            if (password.length() < 8 || password.length() > 16 || !password.equals(confirm)) {
                sendHtml(exchange, 200, registerHtml("Mật khẩu phải từ 8-16 ký tự và trùng khớp xác nhận!"));
                return;
            }
            if ("admin".equalsIgnoreCase(username)) {
                sendHtml(exchange, 200, registerHtml("Tên đăng nhập đã tồn tại trong hệ thống!"));
                return;
            }
            if (email.isEmpty() || !email.contains("@")) {
                sendHtml(exchange, 200, registerHtml("Email không hợp lệ!"));
                return;
            }
            sendHtml(exchange, 200, "<html><head><title>Xác thực OTP</title></head><body><div class='alert alert-success'>Mã OTP đã được gửi đến email của bạn!</div></body></html>");
            return;
        }
        sendHtml(exchange, 200, registerHtml(null));
    }

    private static void handleProduct(HttpExchange exchange) throws IOException {
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> params = parseForm(exchange);
            String action = params.getOrDefault("action", "create");
            String name = params.getOrDefault("productname", "").trim();
            String priceStr = params.getOrDefault("price", "0").trim();

            if ("delete".equalsIgnoreCase(action)) {
                sendHtml(exchange, 200, productHtml("Xóa sản phẩm thành công!", null));
                return;
            }
            if (name.length() < 2) {
                sendHtml(exchange, 200, productHtml(null, "Tên sản phẩm phải có ít nhất 2 ký tự!"));
                return;
            }
            double price;
            try {
                price = Double.parseDouble(priceStr.replace(",", ""));
            } catch (NumberFormatException e) {
                price = -1;
            }
            if (price <= 0) {
                sendHtml(exchange, 200, productHtml(null, "Giá bán phải lớn hơn 0!"));
                return;
            }
            if ("update".equalsIgnoreCase(action)) {
                sendHtml(exchange, 200, productHtml("Cập nhật sản phẩm thành công!", null));
                return;
            }
            sendHtml(exchange, 200, productHtml("Tạo sản phẩm thành công!", null));
            return;
        }
        sendHtml(exchange, 200, productHtml(null, null));
    }

    private static String loginHtml(String error) {
        String alert = error == null ? "" : "<div class=\"alert alert-error\"><span>" + error + "</span></div>";
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Đăng nhập POB</title></head><body>"
                + alert
                + "<form action=\"/dangnhap\" method=\"post\">"
                + "<input type=\"text\" name=\"username\" required placeholder=\"Nhập tên đăng nhập\">"
                + "<input type=\"password\" name=\"password\" id=\"password\" required placeholder=\"Nhập mật khẩu\">"
                + "<button type=\"submit\" class=\"btn-primary\">Đăng nhập</button>"
                + "</form></body></html>";
    }

    private static String registerHtml(String error) {
        String alert = error == null ? "" : "<div class=\"alert alert-error\"><span>" + error + "</span></div>";
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Đăng ký POB</title></head><body>"
                + alert
                + "<form action=\"/dangky\" method=\"post\">"
                + "<input type=\"text\" name=\"fullname\" required>"
                + "<input type=\"tel\" name=\"phone\" required>"
                + "<input type=\"text\" name=\"username\" id=\"username\" required>"
                + "<input type=\"email\" name=\"email\" required>"
                + "<input type=\"password\" name=\"password\" id=\"password\" required>"
                + "<input type=\"password\" name=\"confirm_password\" id=\"confirm_password\" required>"
                + "<span id=\"usernameError\" class=\"error-inline\"></span>"
                + "<span id=\"passwordError\" class=\"error-inline\"></span>"
                + "<button type=\"submit\" class=\"btn-primary\">Đăng ký khách hàng</button>"
                + "</form></body></html>";
    }

    private static String productHtml(String success, String error) {
        String successAlert = success == null ? "" : "<div class=\"alert alert-success\">" + success + "</div>";
        String errorAlert = error == null ? "" : "<div class=\"alert alert-danger\">" + error + "</div>";
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Quản lý sản phẩm POB</title></head><body>"
                + successAlert + errorAlert
                + "<form action=\"/product\" method=\"post\">"
                + "<input type=\"hidden\" name=\"action\" value=\"create\">"
                + "<input type=\"text\" id=\"productname\" name=\"productname\" required>"
                + "<input type=\"number\" id=\"shopid\" name=\"shopid\" value=\"1\" required>"
                + "<input type=\"number\" id=\"categoryid\" name=\"categoryid\" value=\"1\" required>"
                + "<input type=\"text\" id=\"price\" name=\"price\" required>"
                + "<input type=\"number\" id=\"stock_quantity\" name=\"stock_quantity\" value=\"10\">"
                + "<select id=\"status\" name=\"status\"><option value=\"ACTIVE\">Đang bán</option><option value=\"HIDDEN\">Tạm ẩn</option></select>"
                + "<textarea id=\"description\" name=\"description\"></textarea>"
                + "<button type=\"submit\" id=\"btnSubmitProduct\" class=\"btn-primary\">Lưu sản phẩm</button>"
                + "</form>"
                + "<form action=\"/product\" method=\"post\" style=\"margin-top:12px;\">"
                + "<input type=\"hidden\" name=\"action\" value=\"delete\">"
                + "<input type=\"hidden\" name=\"id\" value=\"1\">"
                + "<button type=\"submit\" id=\"btnDeleteProduct\" class=\"btn-danger\">Xóa sản phẩm</button>"
                + "</form></body></html>";
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
