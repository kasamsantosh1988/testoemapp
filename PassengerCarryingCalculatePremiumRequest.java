package com.xerago.rsa.dto.goodsandpassengercaryying.request;

import com.fasterxml.jackson.annotation.JsonRootName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@JsonRootName("PassengerCarryingCalculatePremiumRequest")
@ApiModel(value="PassengerCarryingCalculatePremiumRequest", description = "TODO")
public class PassengerCarryingCalculatePremiumRequest {
	
	@ApiModelProperty(hidden=true)
	private String quoteId;
	private double premium;
	private String posCode;
	private String isPosOpted;
	private AuthenticationDetails authenticationDetails;
	private ProposerDetails proposerDetails;
	private PassengercarryingVehicleDetails vehicleDetails;
	private String oemPartner;
	private String dealerCode;
	private PosDetails posDetails;
	private String solCode;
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
	public PassengercarryingVehicleDetails getVehicleDetails() {
		return vehicleDetails;
	}
	public void setVehicleDetails(PassengercarryingVehicleDetails vehicleDetails) {
		this.vehicleDetails = vehicleDetails;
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

	public String getDealerCode() {
		return dealerCode;
	}

	public void setDealerCode(String dealerCode) {
		this.dealerCode = dealerCode;
	}
}
