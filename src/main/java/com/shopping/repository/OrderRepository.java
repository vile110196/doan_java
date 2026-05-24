package com.shopping.repository;

import com.shopping.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {
    Optional<Order> findById(long id);
    
    List<Order> findByUserIdOrderByCreatedAtDesc(long userId);
    
    List<Order> findByStatus(int status);

    @Query(value = "{'userId': ?0, 'isDeleted': ?1, 'details.item.id': ?2}", count = true)
    long countPurchasedProduct(long userId, boolean isDeleted, long productId);
}
