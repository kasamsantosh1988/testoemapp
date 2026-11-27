package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AddonsPremiumDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("ADDONCODE")
	private String addonCode;

	@JsonProperty("isPackage")
	private String isPackage;

	@JsonProperty("PACKAGENAME")
	private String packageName;

	@JsonProperty("ADDONNAME")
	private String addonName;

	@JsonProperty("ADDON_PREM_AMT")
	private String addonPremAmt;

}
