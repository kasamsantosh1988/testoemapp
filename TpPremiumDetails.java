package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TpPremiumDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("ExtTPPD")
	private String extTPPD;

	@JsonProperty("BasicTPL")
	private String basicTPL;

	@JsonProperty("BifuelTPpremium")
	private String bifuelTPpremium;

	@JsonProperty("GeographicExtnTPPremium")
	private String geographicExtnTPPremium;

	@JsonProperty("IMT34TP")
	private String imt34TP;

	@JsonProperty("IMT45TP")
	private String imt45TP;

	@JsonProperty("IMT46TP")
	private String imt46TP;

	@JsonProperty("TotalTP")
	private String totalTP;

	@JsonProperty("PACoverPremPaidDriver")
	private String paCoverPremPaidDriver;

	@JsonProperty("PACoverPremOwnerDriver")
	private String paCoverPremOwnerDriver;

	@JsonProperty("PACoverPremUnnamedPerson")
	private String paCoverPremUnnamedPerson;

	@JsonProperty("PACoverPremConductor")
	private String paCoverPremConductor;

	@JsonProperty("PACoverPremCleaner")
	private String paCoverPremCleaner;

	@JsonProperty("PACoverPremHelper")
	private String paCoverPremHelper;

	@JsonProperty("PACoverPillionRider")
	private String paCoverPillionRider;

	@JsonProperty("PACoverUnnamedDriver")
	private String paCoverUnnamedDriver;

	@JsonProperty("PATotalPremium")
	private String paTotalPremium;

	@JsonProperty("LLPaidDrivPremium")
	private String llPaidDrivPremium;

	@JsonProperty("LLCleanerPremium")
	private String llCleanerPremium;

	@JsonProperty("LLConductorPremium")
	private String llConductorPremium;

	@JsonProperty("LLHelperPremium")
	private String llHelperPremium;

	@JsonProperty("LLNFPPPremium")
	private String llNFPPPremium;

	@JsonProperty("LLOtherEmpPremium")
	private String llOtherEmpPremium;

	@JsonProperty("LLUnnamedPassPremium")
	private String llUnnamedPassPremium;

	@JsonProperty("TotalLegalLiability")
	private String totalLegalLiability;

	@JsonProperty("NetLiabilityPremiumB")
	private String netLiabilityPremiumB;

}
