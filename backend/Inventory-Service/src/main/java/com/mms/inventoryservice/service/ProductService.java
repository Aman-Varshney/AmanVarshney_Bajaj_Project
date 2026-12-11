package com.mms.inventoryservice.service;

import com.mms.inventoryservice.entity.Category;
import com.mms.inventoryservice.entity.Product;
import com.mms.inventoryservice.repository.CategoryRepository;
import com.mms.inventoryservice.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Product createProduct(Product product) {

        if (productRepository.existsBySku(product.getSku())) {
            throw new RuntimeException("Product SKU already exists");
        }

        if (product.getUnitPrice() == null ||
                product.getUnitPrice().signum() < 0) {
            throw new RuntimeException("Unit price must be zero or greater");
        }

        if (product.getQuantityInStock() == null ||
                product.getQuantityInStock() < 0) {
            throw new RuntimeException("Stock quantity cannot be negative");
        }

        if (product.getCategory() == null ||
                product.getCategory().getId() == null) {
            throw new RuntimeException("Category ID is required");
        }

        Category category = categoryRepository.findById(
                product.getCategory().getId()
        ).orElseThrow(() -> new RuntimeException("Category not found"));

        product.setCategory(category);

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product updateProduct(Long id, Product updatedProduct) {

        Product existing = getProductById(id);

        if (updatedProduct.getSku() != null &&
                !existing.getSku().equals(updatedProduct.getSku()) &&
                productRepository.existsBySku(updatedProduct.getSku())) {
            throw new RuntimeException("Product SKU already exists");
        }

        if (updatedProduct.getCategory() == null ||
                updatedProduct.getCategory().getId() == null) {
            throw new RuntimeException("Category ID is required");
        }

        Category category = categoryRepository.findById(
                updatedProduct.getCategory().getId()
        ).orElseThrow(() -> new RuntimeException("Category not found"));

        if (updatedProduct.getName() == null || updatedProduct.getName().isBlank()
                || updatedProduct.getSku() == null || updatedProduct.getSku().isBlank()
                || updatedProduct.getUnitPrice() == null
                || updatedProduct.getUnitPrice().signum() < 0
                || updatedProduct.getQuantityInStock() == null
                || updatedProduct.getQuantityInStock() < 0) {
            throw new RuntimeException("Invalid product details");
        }

        existing.setName(updatedProduct.getName());
        existing.setSku(updatedProduct.getSku());
        existing.setDescription(updatedProduct.getDescription());
        existing.setUnitPrice(updatedProduct.getUnitPrice());
        existing.setQuantityInStock(updatedProduct.getQuantityInStock());
        existing.setCategory(category);

        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public List<Product> searchProducts(String name, Long categoryId) {

        if (name != null && !name.isBlank() && categoryId != null) {
            return productRepository
                    .findByNameContainingIgnoreCaseAndCategoryId(
                            name, categoryId);
        }

        if (name != null && !name.isBlank()) {
            return productRepository.findByNameContainingIgnoreCase(name);
        }

        if (categoryId != null) {
            return productRepository.findByCategoryId(categoryId);
        }

        return productRepository.findAll();
    }

    @Transactional
    public Product updateStock(Long id, Integer quantity) {

        if (quantity == null || quantity < 0) {
            throw new RuntimeException("Stock quantity cannot be negative");
        }

        Product product = getProductById(id);
        product.setQuantityInStock(quantity);

        return productRepository.save(product);
    }
}

