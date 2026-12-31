package com.orderhub.order;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong();

    //    (interface hoặc class cha) đã khai báo method đó thì con mới được gắn @Override
    @Override
    public List<Order> getAll() {
        return orders;
    }

    @Override
    public Optional<Order> getOne(Long id) {
        return orders.stream().filter(order -> order.getId().equals(id)).findFirst();
    }

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idGenerator.incrementAndGet());
            orders.add(order);
        }
        return order;
    }
}
