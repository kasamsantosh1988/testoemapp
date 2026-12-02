package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PolicyDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("InsPolicyType")
	private String InsPolicyType;

	@JsonProperty("InsCoverType")
	private String InsCoverType;

	@JsonProperty("Policy_OD_Tenure")
	private String Policy_OD_Tenure;

	@JsonProperty("Policy_TP_Tenure")
	private String Policy_TP_Tenure;

	@JsonProperty("PolicyODEffectiveDate")
	private String PolicyODEffectiveDate;

	@JsonProperty("PolicyODExpiryDate")
	private String PolicyODExpiryDate;

	@JsonProperty("PolicyTPEffectiveDate")
	private String PolicyTPEffectiveDate;

	@JsonProperty("PolicyTPExpiryDate")
	private String PolicyTPExpiryDate;

}
