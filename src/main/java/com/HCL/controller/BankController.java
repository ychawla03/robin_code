package com.HCL.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.HCL.dto.DTOC;
import com.HCL.dto.DTOL;
import com.HCL.entity.Customer;
import com.HCL.entity.Loan;
import com.HCL.repository.CustomerRepository;
import com.HCL.repository.LoanRepository;
import com.HCL.service.BankService;

@RestController
//@RequestMapping("/bank")
public class BankController {
	
	@Autowired
	private BankService bankService;
	
	@Autowired
	private CustomerRepository customerRepo;
	
	@Autowired
	private LoanRepository loanRepo;
	
//	@PostMapping("/addCustomer")
//	public DTOC addCustomer(@RequestBody DTOC dtocObj) {
//		System.out.println("From Controller");
//		System.out.println(dtocObj.toString());
//		System.out.println("\n\n");
//		return bankService.addDtoc(dtocObj);
//	}
	
	
	@PostMapping("/customers/{customerId}/loans")
	public ResponseEntity<Loan> addLoan(
	        @PathVariable Long customerId,
	        @RequestBody Loan loan) {
	    Customer customer = customerRepo.findById(customerId)
	        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
	    loan.setCustomer(customer);                 // <-- IMPORTANT
	    customer.getLoanList().add(loan);          // keep both sides in sync (good practice)
	    Loan saved = loanRepo.save(loan);          // the owning side is Loan
	    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}
	
	@PostMapping("/customers")
	public ResponseEntity<Customer> create(@RequestBody Customer customer) {
	    // if body contains loans, set back-references
	    customer.getLoanList().forEach(l -> l.setCustomer(customer));
	    return ResponseEntity.status(HttpStatus.CREATED).body(customerRepo.save(customer));
	}

	
	@PostMapping("/addLoan/{id}")
	public DTOL addLoanToCustomer(@PathVariable("id") Long id, @RequestBody DTOL l) {
		return bankService.addDtolToDtoc(id, l);
	}
	
	@GetMapping("/getAllCustomers")
	public List<DTOC> getAllCustomers() {
		return bankService.getAllDtoc();
	}
	
	@GetMapping("/getAllLoans")
	public List<DTOL> getAllLoans() {
		return bankService.getAllDtol();
	}
	
	@GetMapping("/getCustomer/{id}")
	public DTOC findDtocByID(@PathVariable("id") Long id) {
		return bankService.findDtocById(id);
	}
	
	@GetMapping("/getLoan/{id}")
	public DTOL findDtolByID(@PathVariable("id") Long id) {
		return bankService.findDtolById(id);
	}
}
