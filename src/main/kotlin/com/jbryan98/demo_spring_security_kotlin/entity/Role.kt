package com.jbryan98.demo_spring_security_kotlin.entity

import com.jbryan98.demo_spring_security_kotlin.shared.AuditFields
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table

@Entity
@Table(name = "roles")
class Role(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0L,

    var name: String = "",

    @ManyToMany(mappedBy = "roles")
    var users: MutableList<User> = mutableListOf(),
) : AuditFields() {
}