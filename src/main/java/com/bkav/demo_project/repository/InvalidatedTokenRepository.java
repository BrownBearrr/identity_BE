package com.bkav.demo_project.repository;

import com.bkav.demo_project.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken , String> {
}
