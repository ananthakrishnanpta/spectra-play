package com.qshop.ecommerce.repository;

import com.qshop.ecommerce.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> lockById(@Param("id") Long id);
}

//Spring Data JPA provides common DB operations automatically
// Spring Data creates the repository implementation
    // and registers it as a Spring bean

// findAll()        -> Select *
// findById(id)     -> Select where id = <id>
// save(product)    -> Insert or Update
// delete(product)  -> Delete
// existsById(id)   -> Select existence check
// count()          -> Select count(*)
