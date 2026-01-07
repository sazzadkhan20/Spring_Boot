package com.learn.spring_demo.api;

import com.learn.spring_demo.entity.Order;
import com.learn.spring_demo.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class OrderApi {
    private OrderService orderService;

    public OrderApi(OrderService orderService)
    {
        this.orderService = orderService;
    }

//    @GetMapping("/order/{id}")
//    public String getOrderStatus(@PathVariable int id) {
//        return orderService.getOrderStatus(id);
//    }
//
//    @GetMapping("/order/{name}")
//    public String getOrderStatus(@PathVariable String name) {
//        return orderService.getOrderStatus(name);
//    }

    @GetMapping("/order/{value}")
    public String getOrderStatus(@PathVariable String value) {
        if (value.matches("\\d+")) {
            int id = Integer.parseInt(value);
            return orderService.getOrderStatus(id);
        }
        return orderService.getOrderStatus(value);
    }


    @PostMapping("/order")
    public void create(@RequestBody Order order) {
        orderService.create(order);
    }

    @PutMapping("/order/{id}")
    public void updateOrderStatus(@PathVariable int id,
                                  @RequestBody Map<String, String> body) {
        orderService.updateOrderStatus(id, body.get("status"));
    }


//    @DeleteMapping("/user/{id}")
//    public void delete(@PathVariable int id) {
//        userService.delete(id);
//    }


//    @GetMapping("/user")
//    public List<Map<String, @Nullable Object>> getAll() {
//        return userService.getAll();
//    }
}
