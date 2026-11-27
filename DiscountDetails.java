package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class DiscountDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("ReqODDiscPer")
	private String ReqODDiscPer;

	@JsonProperty("VoluntaryDeductible")
	private String VoluntaryDeductible;

	@JsonProperty("IsAAMembership")
	private String IsAAMembership;

	@JsonProperty("IsAntiTheftAttached")
	private String IsAntiTheftAttached;

	@JsonProperty("IsHandicapVehicle")
	private String IsHandicapVehicle;

	@JsonProperty("NCBFlag")
	private String NCBFlag;

	@JsonProperty("NCBcarryforwardPer")
	private String NCBcarryforwardPer;

	@JsonProperty("IsOwnPremises")
	private String IsOwnPremises;

	@JsonProperty("Telematics_Score")
	private String Telematics_Score;

	@JsonProperty("Telematics_Score_Date")
	private String Telematics_Score_Date;

	@JsonProperty("OdometerReading")
	private String OdometerReading;

	@JsonProperty("RequiredKM")
	private String RequiredKM;

	@JsonProperty("DealCode")
	private String DealCode;

}
