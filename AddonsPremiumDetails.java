package com.vam.rsa.MiblWebService.dto.premiumcalculation;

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
	private Long addonPremAmt;

	@JsonProperty("UIN")
	private String uin;

	@JsonProperty("CalculatedOn")
	private String calculatedOn;

	@JsonProperty("AddonRate")
	private Number addonRate;

	@JsonProperty("Fixed_Amt")
	private Number fixedAmt;

}
