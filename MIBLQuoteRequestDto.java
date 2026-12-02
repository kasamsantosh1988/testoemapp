package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class MIBLQuoteRequestDto implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("Quote")
	private QuoteRequestDetails quoteRequestDetails;

	@JsonProperty("Policy")
	private PolicyDetails policyDetails;

	@JsonProperty("Liability")
	private LiabilityDetails liabilityDetails;

	@JsonProperty("Additional OD Covers")
	private AdditionalODCoversDetails additionalOdCoversDetails;

	@JsonProperty("Discounts")
	private DiscountDetails discountDetails;

	@JsonProperty("Addons")
	private AddonDetails addonDetails;

	@JsonProperty("Previous Policy")
	private PreviousPolicyDetails previousPolicyDetails;

	@JsonProperty("Vehicle")
	private VehicleDetails vehicleDetails;

	@JsonProperty("IDV")
	private List<IdvDetails> idvDetails;

	@JsonProperty("Proposer")
	private ProposerDetails proposerDetails;

	@JsonProperty("Insurance Company")
	private InsuranceCompanyDetails insuranceCompanyDetails;

	@JsonProperty("Dealer")
	private DealerDetails dealer;

	@JsonProperty("TieupCode")
	private TieUpCodeDetails tieUpCodeDetails;

}
