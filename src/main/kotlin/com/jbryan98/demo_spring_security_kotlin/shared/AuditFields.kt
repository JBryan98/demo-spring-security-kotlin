package com.jbryan98.demo_spring_security_kotlin.shared

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class AuditFields(
    @CreatedDate
    @Column(nullable = false, updatable = false)
    var createdAt: LocalDateTime? = null,

    @LastModifiedDate
    @Column(insertable = false)
    var lastModifiedAt: LocalDateTime? = null,

    @CreatedBy
    @Column(nullable = false, updatable = false)
    var createdBy: String? = null,

    @LastModifiedBy
    @Column(insertable = false)
    var lastModifiedBy: String? = null,
) {
}