package com.example.attendance.entity;

import jakarta.persistence.*;

/** 部署。フィールドはpublic(テンプレートから直接参照するため)。 */
@Entity
@Table(name = "departments")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 50)
    public String name;

    protected Department() {
    }

    public Department(String name) {
        this.name = name;
    }
}
