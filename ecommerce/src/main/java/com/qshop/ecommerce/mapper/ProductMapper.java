package com.qshop.ecommerce.mapper;

//Serves as the converter between DTOs and entities

import com.qshop.ecommerce.dto.ProductRequest;
import com.qshop.ecommerce.dto.ProductResponse;
import com.qshop.ecommerce.entity.Product;
import org.springframework.stereotype.Component;


@Component
public class ProductMapper {

//    Request DTO -> Entity conversion
    public Product toEntity(ProductRequest request){

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());

        return product;
    }

//    Entity -> Response DTO
    public ProductResponse toResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getCategory() == null || product.getCategory().isBlank()
                        ? "General" : product.getCategory(),
                product.getBrand() == null || product.getBrand().isBlank()
                        ? "Northline" : product.getBrand(),
                product.getBadge() == null
                        ? "STANDARD" : product.getBadge().name(),
                product.getPointsEarned() == null ? 0 : product.getPointsEarned()
        );
    }

//    Update an existing entity
    public void updateEntity(Product product, ProductRequest request){
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
    }
}




