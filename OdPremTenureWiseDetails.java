package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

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
	private String tenure;

	@JsonProperty("TariffRate")
	private String tariffRate;

	@JsonProperty("ODDiscPer")
	private String odDiscPer;

	@JsonProperty("VehiclePremium")
	private String vehiclePremium;

	@JsonProperty("TrailerPremium")
	private String trailerPremium;

	@JsonProperty("OverturnCover")
	private String overturnCover;

	@JsonProperty("ElectricAccPremium")
	private String electricAccPremium;

	@JsonProperty("NonElectricAccPremium")
	private String nonElectricAccPremium;

	@JsonProperty("BifuelKitPremium")
	private String bifuelKitPremium;

	@JsonProperty("NetODpremium")
	private String netODpremium;

	@JsonProperty("GeogaphicExtnPremium")
	private String geogaphicExtnPremium;

	@JsonProperty("HandicapDisPremium")
	private String handicapDisPremium;

	@JsonProperty("IMT23Premium")
	private String imt23Premium;

	@JsonProperty("IMT33Premium")
	private String imt33Premium;

	@JsonProperty("IMT34Premium")
	private String imt34Premium;

	@JsonProperty("IMT35Premium")
	private String imt35Premium;

	@JsonProperty("IMT43Premium")
	private String imt43Premium;

	@JsonProperty("IMT44Premium")
	private String imt44Premium;

	@JsonProperty("VoluntaryDisc")
	private String voluntaryDisc;

	@JsonProperty("AADiscAmount")
	private String aaDiscAmount;

	@JsonProperty("AntiTheftDiscAmount")
	private String antiTheftDiscAmount;

	@JsonProperty("NCBPer")
	private String ncbPer;

	@JsonProperty("NCBAmount")
	private String ncbAmount;

	@JsonProperty("AddonsPremium")
	private List<AddonsPremiumDetails> addonsPremium;

	@JsonProperty("Telematics_ODDiscPer")
	private String telematics_ODDiscPer;

	@JsonProperty("AddonDiscountPer")
	private String addonDiscountPer;

	@JsonProperty("BreakinLoadingPer")
	private String breakinLoadingPer;

	@JsonProperty("LT_Discount_Percentage")
	private String ltDiscountPercentage;

	@JsonProperty("CompDeductibles")
	private String compDeductibles;

}
