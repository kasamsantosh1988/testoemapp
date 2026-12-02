package com.xerago.rsa.dto.goodsandpassengercaryying.request;

import javax.xml.bind.annotation.XmlRootElement;

import io.swagger.annotations.ApiModelProperty;

@XmlRootElement(name = "Request")
public class MiscellaneousCalculatePremiumRequest {

	@ApiModelProperty(hidden = true)
	private String quoteId;

	@ApiModelProperty(value = "Premium for QuoteID", required = true, example = "17240")
	private double premium;

	@ApiModelProperty(value = "POS Code", required = true, example = "")
	private String posCode;

	@ApiModelProperty(value = "Is Pos Opted", allowableValues = "Yes, No", required = true, example = "Yes")
	private String isPosOpted;

	private AuthenticationDetails authenticationDetails;
	
	private ProposerDetails proposerDetails;
	
	private MiscellaneousVehicleDetails vehicleDetails;

	@ApiModelProperty(value = "solCode")
	private String solCode;

	@ApiModelProperty(value = "oemPartner")
	private String oemPartner;

	private PosDetails posDetails;

	@ApiModelProperty(value = "leadId")
	private String leadId;

	public String getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(String quoteId) {
		this.quoteId = quoteId;
	}

	public double getPremium() {
		return premium;
	}

	public void setPremium(double premium) {
		this.premium = premium;
	}

	public String getPosCode() {
		return posCode;
	}

	public void setPosCode(String posCode) {
		this.posCode = posCode;
	}

	public String getIsPosOpted() {
		return isPosOpted;
	}

	public void setIsPosOpted(String isPosOpted) {
		this.isPosOpted = isPosOpted;
	}

	public AuthenticationDetails getAuthenticationDetails() {
		return authenticationDetails;
	}

	public void setAuthenticationDetails(AuthenticationDetails authenticationDetails) {
		this.authenticationDetails = authenticationDetails;
	}

	public ProposerDetails getProposerDetails() {
		return proposerDetails;
	}

	public void setProposerDetails(ProposerDetails proposerDetails) {
		this.proposerDetails = proposerDetails;
	}

	public String getSolCode() {
		return solCode;
	}

	public void setSolCode(String solCode) {
		this.solCode = solCode;
	}

	public String getOemPartner() {
		return oemPartner;
	}

	public void setOemPartner(String oemPartner) {
		this.oemPartner = oemPartner;
	}

	public PosDetails getPosDetails() {
		return posDetails;
	}

	public void setPosDetails(PosDetails posDetails) {
		this.posDetails = posDetails;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}

	public MiscellaneousVehicleDetails getVehicleDetails() {
		return vehicleDetails;
	}

	public void setVehicleDetails(MiscellaneousVehicleDetails vehicleDetails) {
		this.vehicleDetails = vehicleDetails;
	}
}
