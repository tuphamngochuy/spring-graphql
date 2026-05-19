package com.huy.graphql.id.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.huy.graphql.id.entity.UserAlias;
import com.huy.graphql.id.entity.UserAliasType;

@Repository
public interface IUserAliasRepository extends JpaRepository<UserAlias, UUID> {

    List<UserAlias> findByUserId(UUID userId);

    Optional<UserAlias> findByTypeAndValue(UserAliasType type, String value);

    Optional<UserAlias> findByValue(String value);

    default UserAlias createUserAlias(UserAlias userAlias) {
        return save(userAlias);
    }
}
