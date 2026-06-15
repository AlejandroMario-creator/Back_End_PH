package com.example.repositories;

import com.example.models.Size;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SizeRepository extends JpaRepository<Size, Integer> {
boolean existsByName(String name);
}


