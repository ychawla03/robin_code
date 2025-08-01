package com.HCL.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Data
@AllArgsConstructor
public class Loan {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	private String type;
	
	private double amount;
	
	private int repaymentYears;
	
	private Long monthlyDue;
	
	//@ManyToOne
	//@JoinColumn(name="customer_id")
	//@JsonIgnore
	//private Customer customer;
	
	// Option A: Managed/Back reference
	//Managed/Back reference
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	@JsonBackReference
	private Customer customer;

	//Or // Option B: Ignore one side
	//@ManyToOne(fetch = FetchType.LAZY)
	//@JoinColumn(name = "customer_id", nullable = false)
	//@JsonIgnore
	//private Customer customer;
	
//	public Loan(String type, double amount, int repaymentYears, Long monthlyDue, Customer customer) {
//		this.type = type;
//		this.amount = amount;
//		this.repaymentYears = repaymentYears;
//		this.monthlyDue = monthlyDue;
//		this.customer = customer;
//	}
}
