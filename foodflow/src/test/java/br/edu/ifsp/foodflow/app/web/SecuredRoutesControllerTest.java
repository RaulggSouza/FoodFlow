package br.edu.ifsp.foodflow.app.web;

import br.edu.ifsp.foodflow.app.domain.user.User;
import br.edu.ifsp.foodflow.app.domain.user.UserRepository;
import br.edu.ifsp.foodflow.app.domain.user.UserRole;
import br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata.SpringDataOrderRepository;
import br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata.SpringDataTableRepository;
import br.edu.ifsp.foodflow.app.infra.persistence.repository.springdata.SpringDataUserRepository;
import br.edu.ifsp.foodflow.app.utils.EntityBuilder;
import br.edu.ifsp.foodflow.app.web.dtos.request.LoginRequest;
import br.edu.ifsp.foodflow.app.web.dtos.response.LoginResponse;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import static io.restassured.RestAssured.given;

public class SecuredRoutesControllerTest extends BaseRoutesControllerTest {
    @Autowired
    private UserRepository userDomainRepository;

    protected RequestSpecification authenticatedRequest;
    protected User authenticatedUser;

    @BeforeEach
    public void setup() {
        String password = "admin123";
        String jwtToken = createAndAuthenticate(password);

        authenticatedRequest = new RequestSpecBuilder()
                .setBaseUri(RestAssured.baseURI)
                .setPort(RestAssured.port)
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + jwtToken)
                .build();
    }

    @AfterEach
    public void tearDown() {
        authenticatedUser = null;
    }

    protected RequestSpecification givenAuthenticated() {
        return given().spec(authenticatedRequest);
    }

    private String createAndAuthenticate(String password) {
        final var encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(password);
        User user = EntityBuilder.createRandomUser(encodedPassword, UserRole.ADMIN);

        User savedUser = userDomainRepository.save(user);
        authenticatedUser = savedUser;

        final var restTemplate = new RestTemplate();
        LoginRequest request = new LoginRequest(savedUser.getUsername(), password);
        String url = RestAssured.baseURI + ":" + port + "/auth/login";
        final var response = restTemplate.postForObject(url, request, LoginResponse.class);
        if (response == null || response.token().isBlank())
            throw new IllegalStateException("Failed to authenticate user and retrieve token");

        return response.token();
    }
}
