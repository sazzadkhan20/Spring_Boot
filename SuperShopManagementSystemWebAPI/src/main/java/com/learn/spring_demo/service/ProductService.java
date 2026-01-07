package com.learn.spring_demo.service;

import com.learn.spring_demo.entity.Product;
import com.learn.spring_demo.repository.ProductRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductService
{
    private ProductRepository productRepository;
    public ProductService(ProductRepository productRepository)
    {
        this.productRepository = productRepository;
    }

    public void  create(Product product)
    {
        this.productRepository.create(product);
    }
    public void  update(int id,Product product)
    {
        this.productRepository.update(id,product);
    }
}
