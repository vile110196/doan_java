package com.shopping.repository;

import com.shopping.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category> findById(long id);
    List<Category> findByIsDeleted(boolean isDeleted);
    Optional<Category> findByIdAndIsDeleted(long id, boolean isDeleted);
}
