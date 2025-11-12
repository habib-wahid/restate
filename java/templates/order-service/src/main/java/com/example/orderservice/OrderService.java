package com.example.orderservice;

import com.example.orderservice.dto.OrderRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private List<OrderRequest> orders = new ArrayList<>();

    public void addOrder(OrderRequest orderRequest) {
        if (orderRequest.isConfirmed()) {
            orders.add(orderRequest);
            System.out.println("Order added: " + orderRequest + "& Order size: " + orders.size());
        } else {
            orders.removeLast();
            System.out.println("Order removed: " + orderRequest + "& Order size: " + orders.size());
        }

    }
}
