package com.huy.graphql.id.entity;

import com.huy.graphql.common.entity.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "users", schema = "id")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class User extends SoftDeletableEntity {

    @NotNull
    @Size(max = 255)
    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;

    @NotNull
    @Size(max = 100)
    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Nullable
    @Size(max = 255)
    @Column(name = "password", length = 255)
    private String password;

    @Nullable
    @Size(max = 255)
    @Column(name = "salt", length = 255)
    private String salt;

    @NotNull
    @Column(name = "is_active", nullable = false)
    @lombok.Builder.Default
    private Boolean isActive = false;
}
