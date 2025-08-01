package com.HCL.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.HCL.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
