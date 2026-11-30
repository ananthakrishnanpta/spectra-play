package com.qshop.ecommerce.service;

import com.qshop.ecommerce.dto.ProductRequest;
import com.qshop.ecommerce.dto.ProductResponse;
import com.qshop.ecommerce.entity.Product;
import com.qshop.ecommerce.exception.ResourceNotFoundException;
import com.qshop.ecommerce.mapper.ProductMapper;
import com.qshop.ecommerce.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// This service depends on two beans
//- ProductMapper
//- ProductRepository
// Spring will inject both through constructor
@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

//    Constructor for injection
    public ProductService(ProductRepository productRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

//   CRUD operations

//    1. CREATE
    public ProductResponse createProduct(
            ProductRequest request
    ){
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        return  productMapper.toResponse(savedProduct);
    }

//    2. READ
//    2.a. READ ALL - Select * from Products;
    @Transactional(readOnly = true)
    public List<ProductResponse>  getAllProducts(){
        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

//    2.b READ BY ID - Select * from Products = id;
    public ProductResponse getProductById(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID" + id
                        )
                );
        return productMapper.toResponse(product);
    }

//    3. UPDATE - Update Products set col1 = val1, col2 = val2, ... where id = 1;
    public ProductResponse updateProduct(
            Long id, ProductRequest request
    ){
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID" + id
                        )
                );
        productMapper.updateEntity(
                product, request
        );
        Product updatedProduct = productRepository.save(product);
        return productMapper.toResponse(updatedProduct);
    }

//    4. DELETE - Delete From Product where id = id;
    public void deleteProduct(Long id){
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID" + id
                        )
                );
        productRepository.delete(product);
    }
}
