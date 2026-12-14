package com.myapplication.ecommerce.service;


import java.util.List;

import com.myapplication.ecommerce.entity.Product;

public interface ProductService {

    Product createProduct(Product product);

    List<Product> getAllProducts();

    Product getProductById(Long id);

    Product updateProduct(Long id, Product product);

    void deleteProduct(Long id);

    List<Product> getProductsByCategory(Long categoryId);

    List<Product> searchProducts(String name);
}

