package aiproject;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import aiproject.entity.Category;
import aiproject.entity.Product;
import aiproject.repository.CategoryRepository;
import aiproject.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
// @Testcontainers
@Import(TestContainerConfig.class)
class OrderApiIT {

    // @Container
    // @ServiceConnection                       // URL, логин и пароль подставятся в datasource сами
    // static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;

    Long productId;

    @BeforeEach
    void setUp() {
        jdbc.execute("TRUNCATE order_item, orders, product, category RESTART IDENTITY CASCADE");
        Category c = new Category();
        c.setName("tech");
        categories.save(c);
        Product p = new Product();
        p.setName("Keyboard");
        p.setPrice(new BigDecimal("49.90"));
        p.setCategory(c);
        productId = products.save(p).getId();
    }

    @Test
    void createOrder_returns201_andPersistsItems() throws Exception {
        String body = """
                {"customerEmail":"a@b.com","items":[{"productId":%d,"quantity":2}]}
                """.formatted(productId);

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$").isNumber());

        assertEquals(1, count("orders"));
        assertEquals(1, count("order_item"));
    }

    @Test
    void createOrder_withUnknownProduct_returns404_andRollsBackEverything() throws Exception {
        String body = """
                {"customerEmail":"a@b.com","items":[
                  {"productId":%d,"quantity":1},
                  {"productId":999999999,"quantity":1}]}
                """.formatted(productId);

        // mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
        //         .andExpect(status().isNotFound());


        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("999999999")));

        assertEquals(0, count("orders"));          // заказ, вставленный в начале метода, откатился
        assertEquals(0, count("order_item"));
    }

    @Test
    void createOrder_withInvalidBody_returns400() throws Exception {
        String body = """
                {"customerEmail":"not-an-email","items":[]}
                """;

        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    private int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }
}