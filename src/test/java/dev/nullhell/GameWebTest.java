package dev.nullhell;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import static org.junit.jupiter.api.Assertions.*;

class GameWebTest {
    @Test
    void roomAndPatchFlowRunWithoutMongo() throws Exception {
        try (var context = new SpringApplicationBuilder(NullHellApplication.class)
                .run("--server.port=0", "--spring.profiles.active=demo");
             var browser = HttpClient.newBuilder().cookieHandler(new CookieManager())
                     .followRedirects(HttpClient.Redirect.NORMAL).build()) {
            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            URI base = URI.create("http://127.0.0.1:" + port);
            var room = HttpRequest.newBuilder(base.resolve("/")).build();
            assertTrue(browser.send(room, HttpResponse.BodyHandlers.ofString()).body().contains("Power on"));
            assertTrue(post(browser, base, "/patch", "index=0&choice=0").contains("isBlank() still"));
            assertTrue(post(browser, base, "/patch", "index=0&choice=1").contains("Patch accepted"));
            assertTrue(post(browser, base, "/next", "index=0").contains("A hole in the queue"));
        }
    }

    private String post(HttpClient browser, URI base, String path, String form) throws Exception {
        var request = HttpRequest.newBuilder(base.resolve(path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build();
        var response = browser.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        return response.body();
    }
}
