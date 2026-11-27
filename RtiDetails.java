package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RtiDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("RTIcoverAmount")
	private String RTIcoverAmount;

}
