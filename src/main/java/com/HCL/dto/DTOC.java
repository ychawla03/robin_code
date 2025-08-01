package com.HCL.dto;

import java.util.ArrayList;
import java.util.List;

import com.HCL.entity.Loan;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@AllArgsConstructor
public class DTOC {
	
	private Long id;

	private String name;

	private Long phoneNumber;
	
	private List<DTOL> dtolList = new ArrayList<>();
	
	//DTO cycles
	//Your DTOs reference each other (DTOC has List<DTOL>, DTOL has DTOC dtocObj). 
	//That’s another cycle that can cause recursion or huge payloads.

	//Fix: Typically:
	//DTOC contains List<DTOL>
	//DTOL does not contain DTOC (remove dtocObj), or annotate it with @JsonIgnore.
//	public DTOC(String name, Long phoneNumber) {
//		this.name = name;
//		this.phoneNumber = phoneNumber;
//	}
}
