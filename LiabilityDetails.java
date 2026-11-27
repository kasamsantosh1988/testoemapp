package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class LiabilityDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("IsCPACover")
	private String IsCPACover;

	@JsonProperty("CPATenure")
	private String CPATenure;

	@JsonProperty("IsIMT46")
	private String IsIMT46;

	@JsonProperty("IsPACoverPillionRider")
	private String IsPACoverPillionRider;

	@JsonProperty("NoOfPaidDriverPA")
	private String NoOfPaidDriverPA;

	@JsonProperty("NoOfCleanerPA")
	private String NoOfCleanerPA;

	@JsonProperty("NoOfConductorPA")
	private String NoOfConductorPA;

	@JsonProperty("NoOfHelperPA")
	private String NoOfHelperPA;

	@JsonProperty("PASumInsuredPerEmployee")
	private String PASumInsuredPerEmployee;

	@JsonProperty("PANoOfPerson")
	private String PANoOfPerson;

	@JsonProperty("PASumInsuredPerUnnamedperson")
	private String PASumInsuredPerUnnamedperson;

	@JsonProperty("NoOfPaidDriverLL")
	private String NoOfPaidDriverLL;

	@JsonProperty("NoOfCleanerLL")
	private String NoOfCleanerLL;

	@JsonProperty("NoOfConductorLL")
	private String NoOfConductorLL;

	@JsonProperty("NoOfHelperLL")
	private String NoOfHelperLL;

	@JsonProperty("LLOtherEmpCount")
	private String LLOtherEmpCount;

	@JsonProperty("LLUnnamedPassCount")
	private String LLUnnamedPassCount;

	@JsonProperty("LLNFPPCount")
	private String LLNFPPCount;

	@JsonProperty("IsExtTPPD")
	private String IsExtTPPD;

}
