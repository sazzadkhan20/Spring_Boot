package com.learn.spring_demo.service;

import com.learn.spring_demo.entity.Order;
import com.learn.spring_demo.entity.Product;
import com.learn.spring_demo.repository.OrderRepository;
import com.learn.spring_demo.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService
{
    private OrderRepository orderRepository;
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public void create(Order order)
    {
        this.orderRepository.create(order);
    }
    public String getOrderStatus(int id)
    {
        return this.orderRepository.getOrderStatus(id);
    }

    public String getOrderStatus(String name)
    {
        return this.orderRepository.getOrderStatus(name);
    }

    public void updateOrderStatus(int id, String status)
    {
        this.orderRepository.updateOrderStatus(id,status);
    }
}
