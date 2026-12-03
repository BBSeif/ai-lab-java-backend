package aiproject.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import aiproject.entity.CreateOrderRequest;
import aiproject.entity.ItemView;
import aiproject.entity.Order;
import aiproject.entity.OrderItem;
import aiproject.entity.OrderItemRequest;
import aiproject.entity.OrderView;
import aiproject.entity.Product;
import aiproject.handler.ProductNotFoundException;
import aiproject.message.OrderCreatedEvent;
import aiproject.repository.OrderRepository;
import aiproject.repository.ProductRepository;
import jakarta.transaction.Transactional;

@Service 
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, ApplicationEventPublisher events) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.events = events;
    }

    @Transactional
    public List<OrderView> listNaive() {
        return orderRepository.findAll().stream().map(this::toView).toList();
    }

    private OrderView toView(Order o) {
            return new OrderView(o.getId(), o.getCustomerEmail(),
                    o.getItems().stream()
                            .map(i -> new ItemView(i.getProduct().getName(), i.getQuantity(), i.getUnitPrice()))
                            .toList());
        }


@Transactional
public Order createOrder(CreateOrderRequest req) {
    Order order = new Order();
    order.setCustomerEmail(req.customerEmail());
    orderRepository.saveAndFlush(order);          // INSERT в orders выполняется сразу

    for (OrderItemRequest ir : req.items()) {
        Product p = productRepository.findById(ir.productId())
                .orElseThrow(() -> new ProductNotFoundException(ir.productId()));
        OrderItem item = new OrderItem();
        item.setProduct(p);
        item.setQuantity(ir.quantity());
        item.setUnitPrice(p.getPrice());
        order.addItem(item);
    }

    events.publishEvent(new OrderCreatedEvent(
            UUID.randomUUID(), order.getId(), order.getCustomerEmail(), Instant.now()));
            
    return order;
}

}
