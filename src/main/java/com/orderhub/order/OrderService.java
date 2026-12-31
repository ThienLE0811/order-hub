package com.orderhub.order;

import com.orderhub.common.InvalidFilterException;
import com.orderhub.common.PageResponse;
import com.orderhub.common.SortDirection;
import com.orderhub.product.Product;
import com.orderhub.product.ProductService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.orderhub.common.PaginationValidator.validatePagination;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    public BigDecimal calculationPrice(BigDecimal price, Integer quantity) {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public PageResponse<Order> getOrders(int page, int size, String sort, SortDirection direction) {
        validatePagination(page, size);

        // 1. Tạo comparator theo tham số sort
        Comparator<Order> comparator = switch (sort) {
            case "id" -> Comparator.comparing(Order::getId);
            case "name" -> Comparator.comparing(Order::getRecipientName);
            case "price" -> Comparator.comparing(Order::getTotalPrice);
            default -> throw new InvalidFilterException("Không hỗ trợ sắp xếp theo " + sort);
        };
        if (direction == SortDirection.DESC) {
            comparator = comparator.reversed();
        }

        List<Order> orders = orderRepository.getAll();
        long totalItems = orders.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);

        List<Order> items = orders.stream()
            .sorted(comparator)
            .skip((long) page * size)
            .limit(size)
            .toList();

        return new PageResponse<>(items, page, size, totalItems, totalPages);
    }

    public Order getDetails(Long id) {
        return orderRepository.getOne(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Order create(CreateOrderRequest order) {
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderItemRequest item : order.items()) {
            // 1. Lấy sản phẩm, không có thì tự ném 404
            Product product = productService.getDetails(item.productId());

            // 2. Tạo một dòng, chép tên và giá hiện tại vào
            orderItems.add(new OrderItem(product.getId(), product.getName(), item.quantity(), product.getPrice()));

            // 3. Cộng dồn tiền
            totalPrice = totalPrice.add(this.calculationPrice(product.getPrice(), item.quantity()));
        }

        // 4. Hết vòng lặp mới lưu
        Order newOrder = order.toOrder(orderItems, totalPrice, Instant.now());
//        return orderRepository.create(order, orderItems, totalPrice);
        return orderRepository.save(newOrder);
    }

    public Order update(Long id, UpdateOrderRequest order) {
        Order current = getDetails(id);
        // đơn đã hủy thì ném exception 409 ở đây
        if (current.getStatus() == OrderStatus.CANCELLED) {
            throw new OrderAlreadyCancelledException(id);
        }
        current.setRecipientName(order.recipientName());
        current.setRecipientEmail(order.recipientEmail());
//        return orderRepository.update(id, order).orElseThrow(() -> new OrderNotFoundException(id));
        return orderRepository.save(current);
    }

    public void delete(Long id) {
        Order oldOrder = this.getDetails(id);
        oldOrder.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(oldOrder);
    }
}
