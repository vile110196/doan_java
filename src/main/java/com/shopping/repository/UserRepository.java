package com.shopping.repository;

import com.shopping.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findById(long id);
    Optional<User> findByEmail(String email);
    List<User> findByEmailAndIsDeleted(String email, boolean isDeleted);
}
