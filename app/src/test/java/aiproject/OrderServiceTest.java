package aiproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import aiproject.entity.CreateOrderRequest;
import aiproject.entity.Order;
import aiproject.entity.OrderItem;
import aiproject.entity.OrderItemRequest;
import aiproject.entity.OrderStatus;
import aiproject.entity.Product;
import aiproject.handler.ProductNotFoundException;
import aiproject.message.OrderCreatedEvent;
import aiproject.repository.OrderRepository;
import aiproject.repository.ProductRepository;
import aiproject.service.OrderService;

@ExtendWith (MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orderRepository;
    @Mock ProductRepository productRepository;
    @InjectMocks OrderService orderService;
    @Mock ApplicationEventPublisher events;

    @Test
    void createOrder_copiesProductPriceIntoItems() {
        Product keyboard = product(1L, "49.90");
        Product mouse = product(2L, "19.50");
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.findById(1L)).thenReturn(Optional.of(keyboard));
        when(productRepository.findById(2L)).thenReturn(Optional.of(mouse));

        Order result = orderService.createOrder(new CreateOrderRequest("a@b.com",
                List.of(new OrderItemRequest(1L, 2), new OrderItemRequest(2L, 1))));

        assertEquals("a@b.com", result.getCustomerEmail());
        assertEquals(OrderStatus.NEW, result.getStatus());
        assertEquals(2, result.getItems().size());
        OrderItem first = result.getItems().get(0);
        assertEquals(new BigDecimal("49.90"), first.getUnitPrice());
        assertEquals(2, first.getQuantity());
        assertSame(result, first.getOrder());           // двусторонняя связь выставлена
        verify(orderRepository).saveAndFlush(any(Order.class));
        verify(events).publishEvent(any(OrderCreatedEvent.class));
    }

    @Test
    void createOrder_throwsWhenProductIsMissing() {
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        var request = new CreateOrderRequest("a@b.com", List.of(new OrderItemRequest(99L, 1)));

        assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(request));
    }

    private static Product product(long id, String price) {
        Product p = new Product();
        ReflectionTestUtils.setField(p, "id", id);
        p.setName("p" + id);
        p.setPrice(new BigDecimal(price));
        return p;
    }

}
