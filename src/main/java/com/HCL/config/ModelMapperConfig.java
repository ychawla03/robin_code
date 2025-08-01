package com.HCL.config;

//import org.modelmapper.ModelMapper;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import com.HCL.dto.DTOC;
//import com.HCL.dto.DTOL;
//import com.HCL.entity.Customer;
//import com.HCL.entity.Loan;
//
//@Configuration
//public class ModelMapperConfig {
//
//	@Bean
//	public ModelMapper modelMapper() {
//
////		ModelMapper modelMapper = new ModelMapper();
//
////		// Mapping Customer -> DTOC
////		modelMapper.typeMap(Customer.class, DTOC.class).addMappings(mapper -> {
////			mapper.map(Customer::getLoanList, DTOC::setDtolList);
////		});
////
////		// Mapping Loan -> DTOL
////		modelMapper.typeMap(Loan.class, DTOL.class).addMappings(mapper -> {
////			mapper.map(Loan::getCustomer, DTOL::setDtocObj);
////		});
//
//		
//		
//		return new ModelMapper();
//	}
//}

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.HCL.dto.DTOC;
import com.HCL.dto.DTOL;
import com.HCL.entity.Customer;
import com.HCL.entity.Loan;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mm = new ModelMapper();

        // 1) Reasonable defaults for DTO mapping
        mm.getConfiguration()
          .setMatchingStrategy(MatchingStrategies.STANDARD) // STRICT is fine too if you prefer
          .setSkipNullEnabled(true)                         // don’t overwrite non-null targets with nulls
          .setPropertyCondition(Conditions.isNotNull());

        // 2) Customer <-> DTOC
        // Entity -> DTO : map loanList -> dtolList
        mm.typeMap(Customer.class, DTOC.class)
          .addMappings(m -> m.map(Customer::getLoanList, DTOC::setDtolList));

        // DTO -> Entity : map dtolList -> loanList
        mm.typeMap(DTOC.class, Customer.class)
          .addMappings(m -> m.map(DTOC::getDtolList, Customer::setLoanList));

        // 3) Loan <-> DTOL
        // IMPORTANT: avoid cycles. We SKIP the back-reference in automatic mapping
        // and set it manually in the service when needed.

        // Entity -> DTO : DO NOT auto-map customer -> dtocObj (skip to avoid recursion)
        mm.typeMap(Loan.class, DTOL.class)
          .addMappings(m -> m.skip(DTOL::setDtocObj));

        // DTO -> Entity : DO NOT auto-map dtocObj -> customer (skip; set in service)
        mm.typeMap(DTOL.class, Loan.class)
          .addMappings(m -> m.skip(Loan::setCustomer));

        return mm;
    }
}
