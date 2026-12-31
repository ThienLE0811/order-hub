package com.orderhub.order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    List<Order> getAll();

    Optional<Order> getOne(Long id);

    Order save(Order order);
}
