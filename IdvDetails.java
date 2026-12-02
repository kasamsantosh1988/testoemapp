package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class IdvDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("Tenure")
	private String Tenure;

	@JsonProperty("VehicleIDV")
	private String VehicleIDV;

	@JsonProperty("BodyIDV")
	private String BodyIDV;

	@JsonProperty("TrailerIDV")
	private String TrailerIDV;

	@JsonProperty("ElectricAccIDV")
	private String ElectricAccIDV;

	@JsonProperty("NonElectricAccIDV")
	private String NonElectricAccIDV;

	@JsonProperty("BifuelKitIDV")
	private String BifuelKitIDV;

	@JsonProperty("TotalIDV")
	private String TotalIDV;

}
