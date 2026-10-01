package com.example.blogdb.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.blogdb.admin.entity.Admin;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    boolean existsByUsername(String username);

    Optional<Admin> findByUsername(String username);
}
