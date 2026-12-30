package com.orderhub.product;

import com.orderhub.common.InvalidFilterException;
import com.orderhub.common.PageResponse;
import com.orderhub.common.SortDirection;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

import static com.orderhub.common.PaginationValidator.validatePagination;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public PageResponse<Product> getProducts(int page, int size, String sort, SortDirection direction) {
        validatePagination(page, size);

        // 1. Tạo comparator theo tham số sort
        Comparator<Product> comparator = switch (sort) {
            case "id" -> Comparator.comparing(Product::getId);
            case "name" -> Comparator.comparing(Product::getName);
            case "price" -> Comparator.comparing(Product::getPrice);
            case "quantity" -> Comparator.comparing(Product::getQuantity);
            default -> throw new InvalidFilterException("Không hỗ trợ sắp xếp theo " + sort);
        };
        if (direction == SortDirection.DESC) {
            comparator = comparator.reversed();
        }

        List<Product> products = productRepository.getAll();
        long totalItems = products.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);

        List<Product> items = products.stream()
            .sorted(comparator)
            .skip((long) page * size)
            .limit(size)
            .toList();

        return new PageResponse<>(items, page, size, totalItems, totalPages);
    }

    public Product getDetails(Long id) {
        return productRepository.getOne(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(CreateProductRequest product) {
        if (productRepository.existsBySku(product.sku())) {
            throw new DuplicateSkuException(product.sku());
        }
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
