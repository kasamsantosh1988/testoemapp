package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class QuoteRequestDetails implements Serializable  {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("VISoFQuoteReqNo")
	private String VISoFQuoteReqNo;

	@JsonProperty("VISoFQuoteReqDate")
	private String VISoFQuoteReqDate;

	@JsonProperty("VISoFQuoteReqTime")
	private String VISoFQuoteReqTime;

}
