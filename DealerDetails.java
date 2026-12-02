package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DealerDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("LeadBy")
	private String LeadBy;

	@JsonProperty("InsPolicyIssuingDealerCode")
	private String InsPolicyIssuingDealerCode;

}
