package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MIBLQuoteResponseDto implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("Quote")
	private QuoteResponseDetails quoteResponseDetails;

	@JsonProperty("TotalOD Premium")
	private TotalOdPremiumDetails totalOdPremiumDetails;

	@JsonProperty("TP Premium")
	private TpPremiumDetails tpPremiumDetails;

	@JsonProperty("TotalPremiunAndGST")
	private TotalPremiunAndGstDetails totalPremiunAndGST;

}
