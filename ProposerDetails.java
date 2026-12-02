package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ProposerDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("ProposerType")
	private String ProposerType;

	@JsonProperty("PINCode")
	private String PINCode;

	@JsonProperty("BuyerStateCode")
	private String BuyerStateCode;

}
