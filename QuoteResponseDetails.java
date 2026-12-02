package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class QuoteResponseDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("VISoFQuoteReqNo")
	private String visOfQuoteReqNo;

	@JsonProperty("InsQuoteNo")
	private String insQuoteNo;

	@JsonProperty("QuoteStatus")
	private Integer quoteStatus;

	@JsonProperty("ProcessedDate")
	private String processedDate;

	@JsonProperty("ProcessedTime")
	private String processedTime;

	@JsonProperty("QuoteValidUpto")
	private String quoteValidUpto;

	@JsonProperty("Remarks")
	private String remarks;

}
