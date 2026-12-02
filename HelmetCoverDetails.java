package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class HelmetCoverDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("HelmetcoverSI")
	private String HelmetcoverSI;

	@JsonProperty("Helmetcoverinvoicedate")
	private String Helmetcoverinvoicedate;

}
