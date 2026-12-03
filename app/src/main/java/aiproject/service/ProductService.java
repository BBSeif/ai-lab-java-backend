package aiproject.service;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import aiproject.dto.ProductRequest;
import aiproject.entity.Category;
import aiproject.entity.Product;
import aiproject.handler.CategoryNotFoundException;
import aiproject.repository.CategoryRepository;
import aiproject.repository.ProductRepository;
import jakarta.transaction.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Iterable<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }


    @Transactional
    @CacheEvict(cacheNames = "categoryStats", key = "'all'")
    public Product createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));

        Product product = new Product();
        product.setName(request.name());
        product.setPrice(request.price());
        product.setCategory(category);
        return productRepository.save(product);
    }


    // public Product createProduct(Product product) {
    //     return productRepository.save(product);
    // }

    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(updatedProduct.getName());
                    product.setCategory(updatedProduct.getCategory());
                    product.setPrice(updatedProduct.getPrice());
                    return productRepository.save(product);
                })
                .orElse(null);
    }

    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Object createProduct(String name, String description, BigDecimal price) {
        throw new UnsupportedOperationException("Unimplemented method 'createProduct'");
    }

    public @Nullable Object updateProduct(Long id, String name, String description, BigDecimal price) {
        throw new UnsupportedOperationException("Unimplemented method 'updateProduct'");
    }

}
