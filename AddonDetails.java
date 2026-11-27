package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AddonDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("AddonsList")
	private List<HashMap<String, String>> AddonsList;

	@JsonProperty("EMIcoverdetails")
	private EmiCoverDetails EMIcoverdetails;

	@JsonProperty("RTIdetails")
	private RtiDetails RTIdetails;

	@JsonProperty("DailyCashdetails")
	private DailyCashDetails DailyCashdetails;

	@JsonProperty("Helmetcoverdetails")
	private HelmetCoverDetails Helmetcoverdetails;

}
