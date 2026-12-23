import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * 몸풀기 문제의 출발용 서버. 프레임워크 없이 JDK 만으로 돈다.
 * 이 문제는 채점기가 내 PC 에서 잘 도는지 확인하는 용도라, 이 서버는 고치지 않아도 끝 단계까지 통과한다.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/health", exchange -> respond(exchange, 200, "ok"));
        server.createContext("/add", Main::add);
        server.start();
        System.out.println("listening on " + port);
    }

    private static void add(HttpExchange exchange) throws IOException {
        Long a = null;
        Long b = null;
        String query = exchange.getRequestURI().getRawQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                int eq = pair.indexOf('=');
                if (eq < 0) {
                    continue;
                }
                String name = pair.substring(0, eq);
                Long value = parse(pair.substring(eq + 1));
                if (name.equals("a")) {
                    a = value;
                } else if (name.equals("b")) {
                    b = value;
                }
            }
        }
        if (a == null || b == null) {
            respond(exchange, 400, "a and b must be integers");
            return;
        }
        respond(exchange, 200, Long.toString(a + b));
    }

    private static Long parse(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
