package com.HCL.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.HCL.dto.DTOC;
import com.HCL.dto.DTOL;
import com.HCL.entity.Customer;
import com.HCL.entity.Loan;
import com.HCL.repository.CustomerRepository;
import com.HCL.repository.LoanRepository;

//import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;


//What’s problematic in your current code
//Owning side must be set before save
//Loan owns the FK (@ManyToOne @JoinColumn). If you persist a Loan without loan.setCustomer(customer), the FK can 
//be null or wrong. You did set it in places—good—but do it consistently and before save.

//
//You save and then modify a different instance
//In addDtoc, you save(customer) into savedCustomer, then you add loans to customer (not savedCustomer) and finally return 
//a DTO mapped from savedCustomer (which still has an empty loanList). That’s why the response can look empty.
//
//You don’t leverage cascade from the parent
//Because Customer has cascade = CascadeType.ALL, the simplest flow is: set both sides → save only the parent. No need to 
//save each Loan individually.
//
//DTO cycles & ModelMapper
//DTOC contains List<DTOL> and DTOL contains DTOC. If you don’t ignore one side while mapping, you can get infinite recursion 
//or very large payloads. Configure ModelMapper (skip the back reference) or drop the back reference from DTOL.
//
//Not transactional
//Lazy collections (loanList) may be initialized outside a transaction when mapping, causing LazyInitializationException. 
//Make service methods @Transactional when they touch both sides.
//
//Field injection
//Prefer constructor injection (private final) over @Autowired on fields.
//
//Recommended entity helpers
// In Customer
//public void addLoan(Loan loan) {
//    loanList.add(loan);
//    loan.setCustomer(this);
//}
//public void removeLoan(Loan loan) {
//    loanList.remove(loan);
//    loan.setCustomer(null);
//}
//And in entities, avoid Lombok’s default equals/hashCode/toString including associations:
//

//@ToString(exclude = "loanList")
//@EqualsAndHashCode(exclude = "loanList")
//and for Loan:
//
//@ToString(exclude = "customer")
//@EqualsAndHashCode(exclude = "customer")
//ModelMapper configuration (avoid cycles)
//Somewhere in a @Configuration class:
//
//@Bean
//ModelMapper modelMapper() {
//    ModelMapper mm = new ModelMapper();
//    // Don’t map back-reference to prevent cycles
//    mm.typeMap(Loan.class, DTOL.class).addMappings(m -> m.skip(DTOL::setDtocObj));
//    mm.typeMap(DTOL.class, Loan.class).addMappings(m -> m.skip(Loan::setCustomer));
//    return mm;
//}

//Then set the back-reference manually where you need it in the DTO.
//
//Fixed service (constructor injection + transactions)

//Notes:
//
//We save only the parent when adding multiple loans (cascade = ALL).
//
//We set back-references once and avoid re-querying the just-saved loan.
//
//We keep mapping simple and predictable; avoid mutating two different Customer instances (customer vs savedCustomer).
//
//@Transactional prevents lazy-loading issues while mapping.
//
//Minimal POST shapes (for Postman)
//Create customer with loans (cascade):
//
//{
//  "name": "ABC",
//  "phoneNumber": 9999999999,
//  "dtolList": [
//    { "type": "Home", "amount": 500000, "repaymentYears": 15, "monthlyDue": 35000 },
//    { "type": "Car",  "amount": 300000, "repaymentYears": 7,  "monthlyDue": 15000 }
//  ]
//}
//Add a loan to an existing customer:
//POST /customers/{id}/loans
//
//{ "type": "Education", "amount": 200000, "repaymentYears": 5, "monthlyDue": 8000 }

//@Service
//public class BankService {
//	
//	@Autowired
//	public CustomerRepository customerRepo;
//	
//	@Autowired private LoanRepository loanRepo;
//	
//	@Autowired private ModelMapper modelMapper;
//	
//////	This is what I should be doing but this ain't working
////	public DTOC addDtoc(DTOC dtocObj) {
////		Customer customer = modelMapper.map(dtocObj, Customer.class);
////		Customer savedCustomer = customerRepo.save(customer);
////		List<Loan> loanList = savedCustomer.getLoanList();
////		loanList.forEach(x -> loanRepo.save(x));
////		DTOC savedDtoc = modelMapper.map(savedCustomer, DTOC.class);
////		return savedDtoc;
////	}
//	
//	public DTOC addDtoc(DTOC dtocObj) {
//		List<DTOL> listOfDtol = dtocObj.getDtolList();
//		Customer customer = modelMapper.map(dtocObj, Customer.class);
//		System.out.println("Customer : "+customer.toString());
//		Customer savedCustomer = customerRepo.save(customer);
//		List<Loan> listOfLoan = listOfDtol.stream().map(loan -> {
//			Loan l = modelMapper.map(loan, Loan.class);
//			System.out.println(l.toString());
////			customer.getLoanList().add(l);
//			l.setCustomer(customer);
//			loanRepo.save(l);
//			return l;
//		}).collect(Collectors.toList());
//		customer.setLoanList(listOfLoan);
////		listOfLoan.stream().forEach(x -> loanRepo.save(x));
////		loanRepo.saveAll(listOfLoan);
//		System.out.println("Customer : "+customer.toString());
////		System.out.println("Saved Customer : "+savedCustomer.toString());
//		return modelMapper.map(savedCustomer, DTOC.class);
//	}
//	
//////	This is what I should be doing but this ain't working
////	public DTOL addDtolToDtoc(Long customerId, DTOL dtolObj) {
////		
////	}
//	
//	public DTOL addDtolToDtoc(Long customerId, DTOL dtolObj) {
//		Optional<Customer> foundCust = customerRepo.findById(customerId);
//		if(!foundCust.isPresent()) {
//			throw new RuntimeException("No Customer Found");
//		}
//		
//		
//		Loan loan = modelMapper.map(dtolObj, Loan.class); // converting DTOL to Loan
//		loan.setCustomer(foundCust.get()); // setting customer to loan
//		loanRepo.save(loan); // saving loan in database
//		foundCust.get().getLoanList().add(loan); // adding loan to respective customer
//		Loan savedLoan = loanRepo.findById(loan.getId()).get(); // getting the loan that was just saved instead of directly sending the loan that was received
//		DTOL savedDtol = modelMapper.map(savedLoan, DTOL.class); // converting saved loan to DTOL
//		savedDtol.setDtocObj(modelMapper.map(foundCust.get(), DTOC.class)); // setting DTOC to DTOL
//		modelMapper.map(foundCust.get(), DTOC.class).getDtolList().add(savedDtol); // adding DTOL to respective DTOC
//		
//		DTOC dtoc = modelMapper.map(foundCust.get(), DTOC.class);
//		savedDtol.setDtocObj(dtoc);
//		dtoc.getDtolList().add(savedDtol);
//
//		
//		System.out.println("\n\nLoan added to customer\n\n");
//		return savedDtol;
//	}
//	
//////	This is what I should be doing but this ain't working
////	public DTOC findDtocById(Long id) {
////		Optional<Customer> foundCust = customerRepo.findById(id);
////		if(!foundCust.isPresent()) {
////			throw new RuntimeException("User Not Found");
////		}
////		DTOC foundDtoc = modelMapper.map(foundCust, DTOC.class);
////		return foundDtoc;
////	}
//	
//	public DTOC findDtocById(Long id) {
//		Optional<Customer> foundCust = customerRepo.findById(id);
//		if(!foundCust.isPresent()) {
//			throw new RuntimeException("No Customer Found");
//		}
//		DTOC dtocObj = modelMapper.map(foundCust.get(), DTOC.class);
////		dtocObj.setDtolList(modelMapper.map(foundCust.get().getLoanList(), List<DTOL.class>));
//		List<DTOL> dtolList = foundCust.get().getLoanList().stream().map(currLoan -> {
//			DTOL dtolObj = modelMapper.map(currLoan, DTOL.class);
//			dtolObj.setDtocObj(dtocObj);
//			return dtolObj;
//		}).collect(Collectors.toList());
//		dtocObj.setDtolList(dtolList);
//		return dtocObj;
//	}
//	
//////	This is what I should be doing but this ain't working
////	public DTOL findDtolById(Long id) {
////		Optional<Loan> foundLoan = loanRepo.findById(id);
////		if(!foundLoan.isPresent()) {
////			throw new RuntimeException("No Loan Found");
////		}
////		DTOL foundDtol = modelMapper.map(foundLoan, DTOL.class);
////		return foundDtol;
////	}
//	
//	public DTOL findDtolById(Long id) {
//		Optional<Loan> foundLoan = loanRepo.findById(id);
//		if(!foundLoan.isPresent()) {
//			throw new RuntimeException("No Loan Found");
//		}
//		DTOC dtocObj = modelMapper.map(foundLoan.get().getCustomer(), DTOC.class);
//		List<DTOL> loanListOfDtoc = foundLoan.get().getCustomer().getLoanList().stream().map(currLoan -> {
//			DTOL dtolObj = modelMapper.map(currLoan, DTOL.class);
//			dtolObj.setDtocObj(dtocObj);
//			return dtolObj;
//		}).collect(Collectors.toList());
//		dtocObj.setDtolList(loanListOfDtoc);
//		DTOL dtolObj = modelMapper.map(foundLoan.get(), DTOL.class);
//		dtolObj.setDtocObj(dtocObj);
//		return dtolObj;
//	}
//	
//////	This is what I should be doing but this ain't working
////	public List<DTOC> getAllDtoc() {
////		List<Customer> custList = customerRepo.findAll();
////		List<DTOC> dtocList = custList.stream().map(x -> modelMapper.map(x, DTOC.class)).collect(Collectors.toList());
////		return dtocList;
////	}
//
//	public List<DTOC> getAllDtoc() {
//		List<Customer> custList = customerRepo.findAll();
//		List<DTOC> dtocList = custList.stream().map(currCust -> {
//			DTOC dtocObj = modelMapper.map(currCust, DTOC.class);
//			List<DTOL> loanListOfCurrCust = currCust.getLoanList().stream().map(currLoanOfCust -> {
//				DTOL dtolObj = modelMapper.map(currLoanOfCust, DTOL.class);
//				dtolObj.setDtocObj(dtocObj);
//				return dtolObj;
//			}).collect(Collectors.toList());
//			dtocObj.setDtolList(loanListOfCurrCust);
//			return dtocObj;
//		}).collect(Collectors.toList());
//		return dtocList;
////		List<DTOC> dtocList = custList.stream().map(x->modelMapper.map(x, DTOC.class)).collect(Collectors.toList());
////		return dtocList;
//	}
//	
//////	This is what I should be doing but this ain't working
////	public List<DTOL> getAllDtol() {
////		List<Loan> loanList = loanRepo.findAll();
////		List<DTOL> dtolList = loanList.stream().map(x -> modelMapper.map(x, DTOL.class)).collect(Collectors.toList());
////		return dtolList;
////	}
//
//	public List<DTOL> getAllDtol() {
//		List<Loan> loanList = loanRepo.findAll();
////		List<DTOL> dtolList = loanList.stream().map(x -> modelMapper.map(x, DTOL.class)).collect(Collectors.toList());
//		List<DTOL> dtolList = loanList.stream().map(currLoan -> {
//			DTOL dtolObj = modelMapper.map(currLoan, DTOL.class);
//			DTOC dtocObj = modelMapper.map(currLoan.getCustomer(), DTOC.class);
//			dtolObj.setDtocObj(dtocObj);
//			return dtolObj;
//		}).collect(Collectors.toList());
//		return dtolList;
//	}
//}

@Service
@RequiredArgsConstructor
@Transactional
public class BankService {

    private final CustomerRepository customerRepo;
    private final LoanRepository loanRepo; // you won’t need this often if you save via parent
    private final ModelMapper modelMapper;

    public DTOC addDtoc(DTOC dto) {
        // Map DTO -> entity
        Customer customer = modelMapper.map(dto, Customer.class);

        // IMPORTANT: connect both sides before saving & let cascade persist children
        if (customer.getLoanList() != null) {
            customer.getLoanList().forEach(loan -> loan.setCustomer(customer));
        }

        Customer saved = customerRepo.save(customer); // cascade saves loans

        // Map back to DTO; then attach back-ref on each DTOL (if you really need it)
        DTOC out = modelMapper.map(saved, DTOC.class);
        if (out.getDtolList() != null) {
            out.getDtolList().forEach(d -> d.setDtocObj(out));
        }
        return out;
    }

    public DTOL addDtolToDtoc(Long customerId, DTOL dtol) {
        Customer cust = customerRepo.findById(customerId)
            .orElseThrow(() -> new RuntimeException("No Customer Found"));

        Loan loan = modelMapper.map(dtol, Loan.class);
        cust.addLoan(loan);                // sets both sides

        // Save only parent (cascade persists loan)
        customerRepo.save(cust);

        DTOL out = modelMapper.map(loan, DTOL.class);
        // set back-ref if required in your API
        DTOC parentDto = modelMapper.map(cust, DTOC.class);
        out.setDtocObj(parentDto);
        return out;
    }

    @Transactional(readOnly = true)
    public DTOC findDtocById(Long id) {
        Customer cust = customerRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("No Customer Found"));

        DTOC dto = modelMapper.map(cust, DTOC.class);
        if (dto.getDtolList() != null) {
            dto.getDtolList().forEach(d -> d.setDtocObj(dto));
        }
        return dto;
    }

    @Transactional(readOnly = true)
    public DTOL findDtolById(Long id) {
        Loan loan = loanRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("No Loan Found"));

        DTOL dtol = modelMapper.map(loan, DTOL.class);
        DTOC parent = modelMapper.map(loan.getCustomer(), DTOC.class);
        if (parent.getDtolList() != null) {
            parent.getDtolList().forEach(d -> d.setDtocObj(parent));
        }
        dtol.setDtocObj(parent);
        return dtol;
    }

    @Transactional(readOnly = true)
    public List<DTOC> getAllDtoc() {
        return customerRepo.findAll().stream().map(c -> {
            DTOC dto = modelMapper.map(c, DTOC.class);
            if (dto.getDtolList() != null) {
                dto.getDtolList().forEach(d -> d.setDtocObj(dto));
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DTOL> getAllDtol() {
        return loanRepo.findAll().stream().map(l -> {
            DTOL dtol = modelMapper.map(l, DTOL.class);
            DTOC parent = modelMapper.map(l.getCustomer(), DTOC.class);
            dtol.setDtocObj(parent);
            return dtol;
        }).collect(Collectors.toList());
    }
}

