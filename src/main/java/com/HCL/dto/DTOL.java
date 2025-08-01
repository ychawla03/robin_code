package com.HCL.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@AllArgsConstructor
public class DTOL {
	
	private Long id;

	private String type;

	private double amount;

	private int repaymentYears;

	private Long monthlyDue;
	
	@JsonIgnore
	private DTOC dtocObj;
	
//	public DTOL(String type, double amount, int repaymentYears, Long monthlyDue) {
//		this.type = type;
//		this.amount = amount;
//		this.repaymentYears = repaymentYears;
//		this.monthlyDue = monthlyDue;
//	}
}
