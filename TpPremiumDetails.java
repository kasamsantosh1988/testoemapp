package com.vam.rsa.MiblWebService.dto.premiumcalculation;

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
	private Long extTPPD;

	@JsonProperty("BasicTPL")
	private Long basicTPL;

	@JsonProperty("BifuelTPpremium")
	private Long bifuelTPpremium;

	@JsonProperty("GeographicExtnTPPremium")
	private Long geographicExtnTPPremium;

	@JsonProperty("IMT34TP")
	private Long imt34TP;

	@JsonProperty("IMT45TP")
	private Long imt45TP;

	@JsonProperty("IMT46TP")
	private Long imt46TP;

	@JsonProperty("TotalTP")
	private Long totalTP;

	@JsonProperty("PACoverPremPaidDriver")
	private Long paCoverPremPaidDriver;

	@JsonProperty("PACoverPremOwnerDriver")
	private Long paCoverPremOwnerDriver;

	@JsonProperty("PACoverPremUnnamedPerson")
	private Long paCoverPremUnnamedPerson;

	@JsonProperty("PACoverPremConductor")
	private Long paCoverPremConductor;

	@JsonProperty("PACoverPremCleaner")
	private Long paCoverPremCleaner;

	@JsonProperty("PACoverPremHelper")
	private Long paCoverPremHelper;

	@JsonProperty("PACoverPillionRider")
	private Long paCoverPillionRider;

	@JsonProperty("PACoverUnnamedDriver")
	private Long paCoverUnnamedDriver;

	@JsonProperty("PATotalPremium")
	private Long paTotalPremium;

	@JsonProperty("LLPaidDrivPremium")
	private Long llPaidDrivPremium;

	@JsonProperty("LLCleanerPremium")
	private Long llCleanerPremium;

	@JsonProperty("LLConductorPremium")
	private Long llConductorPremium;

	@JsonProperty("LLHelperPremium")
	private Long llHelperPremium;

	@JsonProperty("LLNFPPPremium")
	private Long llNFPPPremium;

	@JsonProperty("LLOtherEmpPremium")
	private Long llOtherEmpPremium;

	@JsonProperty("LLUnnamedPassPremium")
	private Long llUnnamedPassPremium;

	@JsonProperty("TotalLegalLiability")
	private Long totalLegalLiability;

	@JsonProperty("NetLiabilityPremiumB")
	private Long netLiabilityPremiumB;

}
