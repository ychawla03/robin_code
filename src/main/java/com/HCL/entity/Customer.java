package com.HCL.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

//@Entity
//@NoArgsConstructor
//@Data
//@AllArgsConstructor

//Lombok @Data on entities can cause stack overflows/ heavy equals/hashCode
//@Data generates toString, equals, hashCode including associations and this could be the reason for many recursives.

@Data
@NoArgsConstructor @AllArgsConstructor
@ToString(exclude = "loanList")
@EqualsAndHashCode(exclude = "loanList")
@Entity
public class Customer {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	private String name;
	
	private Long phoneNumber;
	
	//@OneToMany(mappedBy="customer", cascade=CascadeType.ALL)
	//private List<Loan> loanList = new ArrayList<>();
	
	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference
	private List<Loan> loanList = new ArrayList<>();

//	public Customer(String name, Long phoneNumber) {
//		this.name = name;
//		this.phoneNumber = phoneNumber;
//	}
	
	public void addLoan(Loan loan) {
	    loanList.add(loan);
	    loan.setCustomer(this);
	}
	public void removeLoan(Loan loan) {
	    loanList.remove(loan);
	    loan.setCustomer(null);
	}
}


//Quick checklist
//Set loan.setCustomer(customer) before saving.
//Prevent JSON recursion: @JsonManagedReference/@JsonBackReference or @JsonIgnore.
//Exclude associations from Lombok toString/equals/hashCode.
//Remove duplicate DTOL class.
//Avoid DTO circular refs (or ignore one side).
//Consider orphanRemoval = true on @OneToMany.