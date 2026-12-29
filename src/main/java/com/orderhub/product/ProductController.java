package com.orderhub.product;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productServiceService;

    public ProductController(ProductService productServiceService) {
        this.productServiceService = productServiceService;
    }

    @GetMapping
    public List<Product> getProducts() {
        return productServiceService.getProducts();
    }

    @GetMapping("/{id}")
    public Product getDetails(@PathVariable Long id) {
        return productServiceService.getDetails(id);
    }

    @PostMapping
    public Product create(@RequestBody CreateProductRequest product) {
        return productServiceService.create(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody UpdateProductRequest product) {
        return productServiceService.update(id, product);
    }

    @DeleteMapping("/{id}")
    public Long delete(@PathVariable Long id) {
        return productServiceService.delete(id);
    }
}
