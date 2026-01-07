package com.learn.spring_demo.api;

import com.learn.spring_demo.entity.Product;
import com.learn.spring_demo.service.ProductService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ProductApi {

    private ProductService productService;

    public ProductApi(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/product")
    public void create(@RequestBody Product product) {
        productService.create(product);
    }

    @PutMapping("/product/{id}")
    public void update(@PathVariable int id, @RequestBody Product product) {
        productService.update(id, product);
    }


//    @GetMapping("/user/{id}")
//    public User getUser(@PathVariable int id) {
//        return userService.getUser(id);
//    }
//
//    @GetMapping("/user")
//    public List<Map<String, @Nullable Object>> getAll() {
//        return userService.getAll();
//    }

//    @DeleteMapping("/user/{id}")
//    public void delete(@PathVariable int id) {
//        userService.delete(id);
//    }
}
