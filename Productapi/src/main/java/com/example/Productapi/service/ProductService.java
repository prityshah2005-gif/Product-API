package com.example.Productapi.service;

import com.example.Productapi.dto.ProductDTO;
import com.example.Productapi.model.Product;
import com.example.Productapi.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> getAllProducts() {
        logger.info("Fetching all products");
        List<Product> products = productRepository.findAll();
        logger.debug("Found {} products", products.size());
        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<ProductDTO> getProductById(Long id) {
        logger.info("Fetching product with id: {}", id);
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) {
            logger.debug("Found product: {}", product.get().getName());
        } else {
            logger.warn("Product not found with id: {}", id);
        }
        return product.map(this::convertToDTO);
    }

    public ProductDTO createProduct(ProductDTO productDTO) {
        logger.info("Creating new product with name: {}", productDTO.getName());
        Product product = convertToEntity(productDTO);
        Product savedProduct = productRepository.save(product);
        logger.debug("Successfully created product with id: {}", savedProduct.getId());
        return convertToDTO(savedProduct);
    }

    public Optional<ProductDTO> updateProduct(Long id, ProductDTO productDTO) {
        logger.info("Updating product with id: {}", id);
        return productRepository.findById(id).map(existingProduct -> {
            existingProduct.setName(productDTO.getName());
            existingProduct.setDescription(productDTO.getDescription());
            existingProduct.setPrice(productDTO.getPrice());
            Product updatedProduct = productRepository.save(existingProduct);
            logger.debug("Successfully updated product with id: {}", updatedProduct.getId());
            return convertToDTO(updatedProduct);
        });
    }

    public boolean deleteProduct(Long id) {
        logger.info("Attempting to delete product with id: {}", id);
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            logger.debug("Successfully deleted product with id: {}", id);
            return true;
        }
        logger.warn("Failed to delete product. Product not found with id: {}", id);
        return false;
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(product.getId());
        productDTO.setName(product.getName());
        productDTO.setDescription(product.getDescription());
        productDTO.setPrice(product.getPrice());
        return productDTO;
    }

    private Product convertToEntity(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        return product;
    }
}