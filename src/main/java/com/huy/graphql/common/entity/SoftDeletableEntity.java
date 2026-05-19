package com.huy.graphql.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SoftDelete;
import org.hibernate.annotations.SoftDeleteType;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@SoftDelete(columnName = "deleted_at", strategy = SoftDeleteType.TIMESTAMP)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class SoftDeletableEntity extends BaseEntity {

    @Nullable
    @Column(name = "deleted_at", insertable = false, updatable = false)
    private Instant deletedAt;

    @Nullable
    @Column(name = "deleted_by")
    private UUID deletedBy;
}
