package aiproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import aiproject.entity.CreateOrderRequest;
import aiproject.entity.OrderItemRequest;
import aiproject.handler.ProductNotFoundException;
import aiproject.repository.OrderRepository;
import aiproject.repository.ProductRepository;
import aiproject.service.OrderService;

@SpringBootTest
class OrderRollbackTest {

    @Autowired OrderService service;
    @Autowired OrderRepository orders;
    @Autowired ProductRepository products;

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