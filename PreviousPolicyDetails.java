package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PreviousPolicyDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("IsPrevPolicyVISoF")
	private String IsPrevPolicyVISoF;

	@JsonProperty("PrevInsurCompanyCode")
	private String PrevInsurCompanyCode;

	@JsonProperty("PrevPolicyNo")
	private String PrevPolicyNo;

	@JsonProperty("PrevPolicyEffectiveDate")
	private String PrevPolicyEffectiveDate;

	@JsonProperty("PrevPolicyExpiryDate")
	private String PrevPolicyExpiryDate;

	@JsonProperty("PrevODpolicyTenure")
	private String PrevODpolicyTenure;

	@JsonProperty("PrevTPPolicyTenure")
	private String PrevTPPolicyTenure;

	@JsonProperty("PrevNCBPer")
	private String PrevNCBPer;

	@JsonProperty("isBreakin")
	private String isBreakin;

	@JsonProperty("IsTransferCase")
	private String IsTransferCase;

	@JsonProperty("ODClaims")
	private String ODClaims;

	@JsonProperty("LastClaimDate")
	private String LastClaimDate;

	@JsonProperty("TotalClaimAmount")
	private String TotalClaimAmount;

	@JsonProperty("Addons")
	private AddonDetails addonDetails;

}
