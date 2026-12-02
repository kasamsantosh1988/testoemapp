package com.vam.rsa.MiblWebService.dto.premiumcalculation;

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
	private Long totalVehiclePremium;

	@JsonProperty("TotalTrailerPremium")
	private Long totalTrailerPremium;

	@JsonProperty("TotalOverturnCover")
	private Long totalOverturnCover;

	@JsonProperty("TotalElectricAccPremium")
	private Long totalElectricAccPremium;

	@JsonProperty("TotalNonElectricAccPremium")
	private Long totalNonElectricAccPremium;

	@JsonProperty("TotalBifuelKitPremium")
	private Long totalBifuelKitPremium;

	@JsonProperty("TotalNetODpremium")
	private Long totalNetODpremium;

}
