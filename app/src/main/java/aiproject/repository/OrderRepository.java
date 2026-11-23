package aiproject.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import aiproject.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query ("""
        SELECT o FROM Order o
        join fetch o.items i
        join fetch i.product p
        """)
        List<Order> findAll();

}
