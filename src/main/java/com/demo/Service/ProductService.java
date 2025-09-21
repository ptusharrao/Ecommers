package com.demo.Service;

import com.demo.Entity.Product;
import com.demo.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;


    public List<Product> getAllItem(){

      return productRepository.findAll();
    }

    public Product product(Long product){

       return productRepository.findById(product).orElseThrow(()-> new RuntimeException("product not found"));
    }
}
