package ru.netology.profileapp;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public class ProfileAppIntegrationTest {

    private static GenericContainer<?> devContainer;
    private static GenericContainer<?> prodContainer;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeAll
    public static void setUp() {
        System.out.println("Запуск тестов");

        devContainer = new GenericContainer<>("devapp").withExposedPorts(8080);
        prodContainer = new GenericContainer<>("prodapp").withExposedPorts(8081);

        System.out.println("Запуск DEV контейнера...");
        devContainer.start();
        System.out.println(" DEV контейнер запущен на порту: " + devContainer.getMappedPort(8080));

        System.out.println("Запуск PROD контейнера...");
        prodContainer.start();
        System.out.println(" PROD контейнер запущен на порту: " + prodContainer.getMappedPort(8081));
    }

    @AfterAll
    public static void tearDown() {

        System.out.println("Остановка контейнеров");

        devContainer.stop();
        prodContainer.stop();
        System.out.println("Тесты завершены");
    }

    @Test
    void testDevProfile() {
        int port = devContainer.getMappedPort(8080);
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/profile",
                String.class
        );
        System.out.println("DEV ответ: " + response.getBody());
        assertEquals("Current profile is dev", response.getBody());
    }

    @Test
    void testProdProfile() {
        int port = prodContainer.getMappedPort(8081);
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/profile",
                String.class
        );
        System.out.println("PROD ответ: " + response.getBody());
        assertEquals("Current profile is production", response.getBody());
    }
}
