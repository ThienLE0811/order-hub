package com.orderhub.product;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {

    private final List<Product> products = new ArrayList<Product>();

    public ProductRepository() {
    }

    private final AtomicLong idGenerator = new AtomicLong();

    boolean existsBySku(String sku) {
        return products.stream().anyMatch(product -> product.getSku().equals(sku));
    }

    private List<Product> getAllProducts() {
        return products;
    }

    public List<Product> getAll() {
//        System.out.println("what is stream" + products.stream());
        return this.getAllProducts();
    }

    public Optional<Product> getOne(Long id) {
        return products.stream().filter(product -> product.getId().equals(id)).findFirst();
    }

    public Product create(CreateProductRequest product) {
        long id = idGenerator.incrementAndGet();
        Product newProduct = product.toProduct(id);
        products.add(newProduct);
        return newProduct;
    }

    public Optional<Product> update(Long id, UpdateProductRequest product) {
        Optional<Product> oldProduct = products.stream().filter(pro -> pro.getId().equals(id)).findFirst();
        if (oldProduct.isPresent()) {
            oldProduct.get().setName(product.name());
            oldProduct.get().setPrice(product.price());
            oldProduct.get().setQuantity(product.quantity());
            oldProduct.get().setDescription(product.description());
            oldProduct.get().setCategory(product.category());
            return oldProduct;
        }
        return Optional.empty();
    }

    public boolean delete(Long id) {
        return products.removeIf(x -> x.getId().equals(id));
    }
}
