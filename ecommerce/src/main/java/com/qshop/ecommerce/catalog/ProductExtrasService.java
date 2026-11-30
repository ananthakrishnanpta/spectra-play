package com.qshop.ecommerce.catalog;

import com.qshop.ecommerce.dto.ProductResponse;
import com.qshop.ecommerce.entity.Product;
import com.qshop.ecommerce.exception.ResourceNotFoundException;
import com.qshop.ecommerce.mapper.ProductMapper;
import com.qshop.ecommerce.repository.ProductRepository;
import com.qshop.ecommerce.service.ImageStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductExtrasService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ImageStorageService imageStorageService;

    public ProductExtrasService(
            ProductRepository productRepository,
            ProductMapper productMapper,
            ImageStorageService imageStorageService) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.imageStorageService = imageStorageService;
    }

    @Transactional
    public ProductResponse storeImage(Long id, MultipartFile image) {
        Product product = load(id);
        String previous = product.getImageUrl();
        product.setImageUrl(imageStorageService.storeImage(image));
        imageStorageService.deleteImage(previous);
        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateProfile(Long id, ProductProfileRequest request) {
        Product product = load(id);
        product.setCategory(request.category().trim());
        product.setBrand(request.brand().trim());
        product.setBadge(request.badge());
        product.setPointsEarned(request.pointsEarned());
        return productMapper.toResponse(product);
    }

    private Product load(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID" + id));
    }
}
