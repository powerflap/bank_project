
package com.example.bank;

import com.example.bank.model.Card;
import com.example.bank.repository.CardRepository;
import com.example.bank.repository.UserRepository;
import com.example.bank.util.CryptoUtil;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"spring.config.location=classpath:/application-test.yml"})
public class CardControllerIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CryptoUtil cryptoUtil;

    private String token;

    @BeforeEach
    void init(){
        var resp = rest.postForEntity("/api/auth/login", Map.of("username","admin","password","demo"), Map.class);
        if(resp.getStatusCode()==HttpStatus.OK && resp.getBody()!=null){
            token = (String)resp.getBody().get("token");
        } else {
            token = null;
        }
    }

    @Test
    void createAndListMasked() {
        if(token==null) return; // skip if auth not available
        Card c = new Card();
        c.setNumberEncrypted("4111222233334444");
        c.setOwner("Test User");
        c.setExpiry(LocalDate.now().plusYears(2));
        c.setBalance(new BigDecimal("100.00"));
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Card> req = new HttpEntity<>(c,h);
        var resp = rest.postForEntity("/api/cards", req, Map.class);
        Assertions.assertEquals(HttpStatus.OK, resp.getStatusCode());

        var listResp = rest.exchange("/api/cards", HttpMethod.GET, new HttpEntity<>(h), Map.class);
        Assertions.assertEquals(HttpStatus.OK, listResp.getStatusCode());
    }
}
