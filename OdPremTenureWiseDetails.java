package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class OdPremTenureWiseDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("Tenure")
	private Integer tenure;

	@JsonProperty("TariffRate")
	private Double tariffRate;

	@JsonProperty("ODDiscPer")
	private Double odDiscPer;

	@JsonProperty("VehiclePremium")
	private Long vehiclePremium;

	@JsonProperty("TrailerPremium")
	private Long trailerPremium;

	@JsonProperty("OverturnCover")
	private Long overturnCover;

	@JsonProperty("ElectricAccPremium")
	private Long electricAccPremium;

	@JsonProperty("NonElectricAccPremium")
	private Long nonElectricAccPremium;

	@JsonProperty("BifuelKitPremium")
	private Long bifuelKitPremium;

	@JsonProperty("NetODpremium")
	private Long netODpremium;

	@JsonProperty("GeogaphicExtnPremium")
	private Long geogaphicExtnPremium;

	@JsonProperty("HandicapDisPremium")
	private Long handicapDisPremium;

	@JsonProperty("IMT23Premium")
	private Long imt23Premium;

	@JsonProperty("IMT33Premium")
	private Long imt33Premium;

	@JsonProperty("IMT34Premium")
	private Long imt34Premium;

	@JsonProperty("IMT35Premium")
	private Long imt35Premium;

	@JsonProperty("IMT43Premium")
	private Long imt43Premium;

	@JsonProperty("IMT44Premium")
	private Long imt44Premium;

	@JsonProperty("VoluntaryDisc")
	private Long voluntaryDisc;

	@JsonProperty("AADiscAmount")
	private Long aaDiscAmount;

	@JsonProperty("AntiTheftDiscAmount")
	private Long antiTheftDiscAmount;

	@JsonProperty("NCBPer")
	private Long ncbPer;

	@JsonProperty("NCBAmount")
	private Long ncbAmount;

	@JsonProperty("AddonsPremium")
	private List<AddonsPremiumDetails> addonsPremium;

	@JsonProperty("Telematics_ODDiscPer")
	private Long telematics_ODDiscPer;

	@JsonProperty("AddonDiscountPer")
	private Long addonDiscountPer;

	@JsonProperty("BreakinLoadingPer")
	private Long breakinLoadingPer;

	@JsonProperty("LT_Discount_Percentage")
	private Long ltDiscountPercentage;

	@JsonProperty("CompDeductibles")
	private Long compDeductibles;

}
