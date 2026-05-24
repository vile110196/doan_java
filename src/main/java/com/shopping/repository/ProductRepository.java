package com.shopping.repository;

import com.shopping.model.Product;
import org.springframework.data.domain.Limit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
    Optional<Product> findById(long id);
    List<Product> findByIsDeleted(boolean isDeleted);
    List<Product> findByCategoryIdAndIsDeleted(long categoryId, boolean isDeleted);
    Optional<Product> findByIdAndIsDeleted(long id, boolean isDeleted);
    
    // Find related products in same category except current product, limited to 10
    List<Product> findByCategoryIdAndIsDeletedAndIdNot(long categoryId, boolean isDeleted, long id, Limit limit);

    // Search query with case-insensitive name matching
    @Query("{'name': {$regex: ?0, $options: 'i'}, 'isDeleted': ?1}")
    List<Product> findByNameRegexAndIsDeleted(String regex, boolean isDeleted);
    
    long countByIsDeleted(boolean isDeleted);
}
