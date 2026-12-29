package com.orderhub.product;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getProducts() {
        return productRepository.getAll();
    }

    public Product getDetails(Long id) {
        return productRepository.getOne(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(CreateProductRequest product) {
        return productRepository.create(product);
    }

    public Product update(Long id, UpdateProductRequest product) {
        return productRepository.update(id, product).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Long delete(Long id) {
        if (!productRepository.delete(id)) {
            throw new ProductNotFoundException(id);
        }
        return id;
    }
}
