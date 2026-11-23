package aiproject.service;

import java.util.List;

import org.springframework.stereotype.Service;

import aiproject.entity.ItemView;
import aiproject.entity.Order;
import aiproject.entity.OrderView;
import aiproject.repository.OrderRepository;
import jakarta.transaction.Transactional;

@Service 
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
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

}
