package com.myapplication.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myapplication.ecommerce.entity.Category;
import com.myapplication.ecommerce.exception.ResourceNotFoundException;
import com.myapplication.ecommerce.repository.CategoryRepository;
import com.myapplication.ecommerce.repository.ProductRepository;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository) {

        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Category createCategory(Category category) {

        if (categoryRepository.existsByNameIgnoreCase(
                category.getName())) {

            throw new IllegalArgumentException(
                "Category already exists");
        }

        return categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {

        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Category not found: " + id));
    }

    @Override
    public Category updateCategory(Long id, Category category) {

        Category existingCategory = getCategoryById(id);

        if (!existingCategory.getName()
                .equalsIgnoreCase(category.getName())
                && categoryRepository.existsByNameIgnoreCase(
                    category.getName())) {

            throw new IllegalArgumentException(
                "Category name already exists");
        }

        existingCategory.setName(category.getName());
        existingCategory.setDescription(
            category.getDescription());

        return categoryRepository.save(existingCategory);
    }

    @Override
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        if (productRepository.existsByCategoryId(id)) {
            throw new IllegalStateException(
                "Cannot delete category because products exist");
        }

        categoryRepository.delete(category);
    }

}
