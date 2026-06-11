package br.edu.ifsp.foodflow.app.web;

import br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata.*;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("IntegrationTest")
@Tag("ApiTest")
public class BaseRoutesControllerTest {
    @LocalServerPort
    protected int port;

    @Autowired
    private SpringDataAddOnRepository addOnRepository;
    @Autowired
    private SpringDataMenuItemRepository menuItemRepository;
    @Autowired
    private SpringDataTableRepository tableRepository;
    @Autowired
    private SpringDataOrderRepository orderRepository;
    @Autowired
    private SpringDataUserRepository userRepository;

    @BeforeEach
    protected void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @AfterEach
    protected void tearDown() {
        orderRepository.deleteAll();
        menuItemRepository.deleteAll();
        addOnRepository.deleteAll();
        tableRepository.deleteAll();
    }
}
