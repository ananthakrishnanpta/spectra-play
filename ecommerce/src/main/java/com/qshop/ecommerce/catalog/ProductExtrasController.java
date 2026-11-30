package com.qshop.ecommerce.catalog;

import com.qshop.ecommerce.dto.ProductResponse;
import com.qshop.ecommerce.rbac.Has;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products/{id}")
public class ProductExtrasController {

    private final ProductExtrasService productExtrasService;

    public ProductExtrasController(ProductExtrasService productExtrasService) {
        this.productExtrasService = productExtrasService;
    }

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(Has.PRODUCT_WRITE)
    public ProductResponse uploadImage(
            @PathVariable Long id,
            @RequestPart("image") MultipartFile image) {
        return productExtrasService.storeImage(id, image);
    }

    @PatchMapping("/profile")
    @PreAuthorize(Has.PRODUCT_WRITE)
    public ProductResponse updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody ProductProfileRequest request) {
        return productExtrasService.updateProfile(id, request);
    }
}
