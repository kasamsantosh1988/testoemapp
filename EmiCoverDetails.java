package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class EmiCoverDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("EMICoverMonth")
	private String EMICoverMonth;

	@JsonProperty("EMICoverInstlmntAmt")
	private String EMICoverInstlmntAmt;

	@JsonProperty("EMICoverLoanAmt")
	private String EMICoverLoanAmt;

}
