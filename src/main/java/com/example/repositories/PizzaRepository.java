package com.example.repositories;

import com.example.models.Pizza;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PizzaRepository extends JpaRepository<Pizza, Integer> {
boolean existsByName(String name);
}

