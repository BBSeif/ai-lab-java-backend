package aiproject.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import aiproject.entity.CreateOrderRequest;
import aiproject.entity.Order;
import aiproject.entity.OrderView;
import aiproject.service.OrderService;
import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;




@RestController 
@RequestMapping ("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    
    
    @GetMapping("/naive")
    public List<OrderView> listNaive() {
        return orderService.listNaive();
    }

    @PostMapping
public ResponseEntity<Long> create(@Valid @RequestBody CreateOrderRequest request) {
    Order order = orderService.createOrder(request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(order.getId()).toUri();
    return ResponseEntity.created(location).body(order.getId());
}

    // @GetMapping("/orders")
    // public List<Order> getOrders(@RequestParam String param) {
    //     return new String();
    // }
    

}
