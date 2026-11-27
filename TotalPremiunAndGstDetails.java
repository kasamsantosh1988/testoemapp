package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TotalPremiunAndGstDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("TotalPremium")
	private String totalPremium;

	@JsonProperty("GrossPremium")
	private String grossPremium;

	@JsonProperty("SGSTPer")
	private String sgstPer;

	@JsonProperty("SGSTAmount")
	private String sgstAmount;

	@JsonProperty("CGSTPer")
	private String cgstPer;

	@JsonProperty("CGSTAmount")
	private String cgstAmount;

	@JsonProperty("IGSTPer")
	private String igstPer;

	@JsonProperty("IGSTAmount")
	private String igstAmount;

	@JsonProperty("GSTCessPer")
	private String gstCessPer;

	@JsonProperty("GSTCessAmount")
	private String gstCessAmount;

	@JsonProperty("TPSGSTPer")
	private String tpSGSTPer;

	@JsonProperty("TPSGSTAmount")
	private String tpSGSTAmount;

	@JsonProperty("TPCGSTPer")
	private String tpCGSTPer;

	@JsonProperty("TPCGSTAmount")
	private String tpCGSTAmount;

	@JsonProperty("TPIGSTPer")
	private String tpIGSTPer;

	@JsonProperty("TPIGSTAmount")
	private String tpIGSTAmount;

}
