package aiproject.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter 
@Entity 
@Table (name = "order_item")
public class OrderItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY,optional = false)
    @JoinColumn (name = "order_id")
    private Order order;

    @ManyToOne (fetch = FetchType.LAZY,optional = false)
    @JoinColumn (name = "product_id")
    private Product product;

    @Column (nullable = false)
    private int quantity;

    @Column (name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

}
