package aiproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import aiproject.entity.Category;
import aiproject.entity.CreateOrderRequest;
import aiproject.entity.OrderItemRequest;
import aiproject.entity.Product;
import aiproject.handler.ProductNotFoundException;
import aiproject.repository.CategoryRepository;
import aiproject.repository.OrderRepository;
import aiproject.repository.ProductRepository;
import aiproject.service.OrderService;

@SpringBootTest
@Import (TestContainerConfig.class)
class OrderRollbackTest {

    @Autowired OrderService service;
    @Autowired OrderRepository orders;
    @Autowired ProductRepository products;
    @Autowired CategoryRepository categories;
    @Autowired JdbcTemplate jdbc;

    Long productId;

    @BeforeEach
    void setUp() {
        jdbc.execute("TRUNCATE order_item, orders, product, category RESTART IDENTITY CASCADE");

        Category category = new Category();
        category.setName("tech");
        categories.save(category);

        Product product = new Product();
        product.setName("Keyboard");
        product.setPrice(new BigDecimal("49.90"));
        product.setCategory(category);
        productId = products.save(product).getId();
    }

    @Test
    void rollsBackWholeOrderWhenProductIsMissing() {
        long before = orders.count();
        Long existingId = products.findAll(PageRequest.of(0, 1)).getContent().get(0).getId();
        var request = new CreateOrderRequest("rollback@example.com", List.of(
                new OrderItemRequest(existingId, 1),
                new OrderItemRequest(999_999_999L, 1)));

        assertThrows(ProductNotFoundException.class, () -> service.createOrder(request));

        assertEquals(before, orders.count());
    }
}