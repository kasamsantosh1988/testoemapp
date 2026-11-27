package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AdditionalODCoversDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("ISGeographicExtn")
	private String ISGeographicExtn;

	@JsonProperty("IsBangladeshCovered")
	private String IsBangladeshCovered;

	@JsonProperty("IsBhutanCovered")
	private String IsBhutanCovered;

	@JsonProperty("IsMaldivesCovered")
	private String IsMaldivesCovered;

	@JsonProperty("IsNepalCovered")
	private String IsNepalCovered;

	@JsonProperty("IsPakistanCovered")
	private String IsPakistanCovered;

	@JsonProperty("IsSriLankaCovered")
	private String IsSriLankaCovered;

	@JsonProperty("IsIMT23")
	private String IsIMT23;

	@JsonProperty("IsIMT33")
	private String IsIMT33;

	@JsonProperty("IsIMT34")
	private String IsIMT34;

	@JsonProperty("IsIMT35")
	private String IsIMT35;

	@JsonProperty("IsIMT43")
	private String IsIMT43;

	@JsonProperty("IsIMT44")
	private String IsIMT44;

	@JsonProperty("IsIMT45")
	private String IsIMT45;

	@JsonProperty("IsOverturnCover")
	private String IsOverturnCover;

}
