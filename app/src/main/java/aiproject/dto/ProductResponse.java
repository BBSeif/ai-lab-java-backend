package aiproject.dto;


import java.math.BigDecimal;

import aiproject.entity.Product;

public record ProductResponse(Long id, String name, Long categoryId, String categoryName, BigDecimal price) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(),
                p.getCategory().getId(), p.getCategory().getName(), p.getPrice());
    }
}