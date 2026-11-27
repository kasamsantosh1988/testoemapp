package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TotalOdPremiumDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("RTOZoneCode")
	private String rtoZoneCode;

	@JsonProperty("ODPremTenureWise")
	private List<OdPremTenureWiseDetails> odPremTenureWise;

	@JsonProperty("TotalVehiclePremium")
	private String totalVehiclePremium;

	@JsonProperty("TotalTrailerPremium")
	private String totalTrailerPremium;

	@JsonProperty("TotalOverturnCover")
	private String totalOverturnCover;

	@JsonProperty("TotalElectricAccPremium")
	private String totalElectricAccPremium;

	@JsonProperty("TotalNonElectricAccPremium")
	private String totalNonElectricAccPremium;

	@JsonProperty("TotalBifuelKitPremium")
	private String totalBifuelKitPremium;

	@JsonProperty("TotalNetODpremium")
	private String totalNetODpremium;

}
