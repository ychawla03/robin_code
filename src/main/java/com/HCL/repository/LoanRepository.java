package com.HCL.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.HCL.entity.Loan;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

}
