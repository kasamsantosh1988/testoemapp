package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class TotalPremiumAndGstDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("TotalPremium")
	private Long totalPremium;

	@JsonProperty("GrossPremium")
	private Double grossPremium;

	@JsonProperty("SGSTPer")
	private Double sgstPer;

	@JsonProperty("SGSTAmount")
	private Double sgstAmount;

	@JsonProperty("CGSTPer")
	private Double cgstPer;

	@JsonProperty("CGSTAmount")
	private Double cgstAmount;

	@JsonProperty("IGSTPer")
	private Double igstPer;

	@JsonProperty("IGSTAmount")
	private Double igstAmount;

	@JsonProperty("GSTCessPer")
	private Long gstCessPer;

	@JsonProperty("GSTCessAmount")
	private Double gstCessAmount;

	@JsonProperty("TPSGSTPer")
	private Double tpSGSTPer;

	@JsonProperty("TPSGSTAmount")
	private Double tpSGSTAmount;

	@JsonProperty("TPCGSTPer")
	private Double tpCGSTPer;

	@JsonProperty("TPCGSTAmount")
	private Double tpCGSTAmount;

	@JsonProperty("TPIGSTPer")
	private Double tpIGSTPer;

	@JsonProperty("TPIGSTAmount")
	private Double tpIGSTAmount;

}
