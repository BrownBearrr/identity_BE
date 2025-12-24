package com.bkav.demo_project.repository;

import com.bkav.demo_project.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,String> {
    boolean existsByCustomername(String customername);

    Optional<Customer> findByCustomername(String customername) ;
}
