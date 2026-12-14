package com.myapplication.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myapplication.ecommerce.entity.Category;
import com.myapplication.ecommerce.entity.Product;
import com.myapplication.ecommerce.exception.ResourceNotFoundException;
import com.myapplication.ecommerce.repository.CategoryRepository;
import com.myapplication.ecommerce.repository.ProductRepository;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // CREATE PRODUCT
    @Override
    public Product createProduct(Product product) {

        Long categoryId = product.getCategory().getId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Category not found: " + categoryId));

        product.setCategory(category);

        return productRepository.save(product);
    }

    // GET ALL PRODUCTS
    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    // GET PRODUCT BY ID
    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Product not found: " + id));
    }

    // UPDATE PRODUCT
    @Override
    public Product updateProduct(Long id, Product product) {

        Product existingProduct = getProductById(id);

        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());

        if (product.getCategory() != null
                && product.getCategory().getId() != null) {

            Long categoryId = product.getCategory().getId();

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                        new ResourceNotFoundException(
                            "Category not found: " + categoryId));

            existingProduct.setCategory(category);
        }

        return productRepository.save(existingProduct);
    }

    // DELETE PRODUCT
    @Override
    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        productRepository.delete(product);
    }

    // GET PRODUCTS BY CATEGORY
    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                "Category not found: " + categoryId);
        }

        return productRepository.findByCategoryId(categoryId);
    }

    // SEARCH PRODUCTS
    @Override
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String name) {

        return productRepository
                .findByNameContainingIgnoreCase(name);
    }

}
