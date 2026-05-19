package com.huy.graphql.id.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.huy.graphql.id.entity.User;

@Repository
public interface IUserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    List<User> findByDisplayNameContainingIgnoreCase(String displayName);

    default User createUser(User user) {
        return save(user);
    }
}
