package com.xerago.rsa.dto.privatecar.request;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModelProperty;

@JsonRootName("CALCULATEPREMIUMREQUEST")
public class CalculatePremiumRequest {
	
	@ApiModelProperty(value = "Process that should be held on server (While get Quote, the value should be 'getAQuote')", required = true, example = "CalucalutePremium")
	private String process;
	
	@ApiModelProperty(value = "Possible values are JSON/XML", required = true, example = "JSON")
	private String respType;
	
	@ApiModelProperty(value = "Possible values are JSON/XML", required = true, example = "JSON")
	private String reqType;
	
	@ApiModelProperty(value = "Possible values are Yes/No", required = true, example = "No")
	private String isproductcheck;
	
	@ApiModelProperty(value = "Possible values are Yes/No", required = true, example = "No")
	private String istranscheck; 
	
	@ApiModelProperty(value = "Possible values are Yes/No", required = true, example = "No")
	private String isNewUser;
	
	@ApiModelProperty(hidden = true)
	private double premium;
	
	@ApiModelProperty(hidden=true)
	private String quoteId;
	private String policyED;
	private String policySD;
	
	@NotNull
	@Valid
	@ApiModelProperty(value = "Authentication Details have to perform the request to application ", required = true, example = "")
	private AuthenticationDetails authenticationDetails;
	
	@NotNull
	@Valid
	@ApiModelProperty(value = "Proposer Details", required = true, example = "")
	private ProposerDetails proposerDetails;
	
	@ApiModelProperty(value = "Vehicle Details", required = true, example = "")
	private VehicleDetails vehicleDetails;
	
	@ApiModelProperty(value = "Possible values are Microsite/Webservice. For calulatepremium process, the values is Webservice and for UpdateVehicleDetails process the values is Microsite", required = true, example = "Microsite")
	private String source;
	
	/*Task #269726 External reference number in calculate premium request-148728*/
	private String externalReferenceNumber;
	/*Task #269726 External reference number in calculate premium request-148728*/
	
	// Task #278458 POS DETAILS RS 154761 - TECH
	@ApiModelProperty(value = "isPosOpted", required = false, example = "false")
	private String isPosOpted;
	
	@ApiModelProperty(name = "posCode", required = false, example = "MP000016")
	private String posCode;
	
	@ApiModelProperty(value = "only for POS details")
	private PosDetails posDetails;
	
	@ApiModelProperty(value = "Possible values are Yes/No", required = true, example = "No")
	private String isFinal;
	
	@ApiModelProperty(value = "Existing TP Policy Details", required = false, example = "")
	private ExistingTPPolicyDetails existingTPPolicyDetails;
	
	@ApiModelProperty(value = "Existing OD Policy Details", required = false, example = "")
	private ExistingODPolicyDetails existingODPolicyDetails;
	
	@ApiModelProperty(value = "Possible values are Yes / No", required = true, example = "No")
	private String autoSubmit;
	
	@ApiModelProperty(value ="utmSource")
	private String utmSource;

	@ApiModelProperty(value ="utmMedium")
	private String utmMedium;

	@ApiModelProperty(value ="utmCampign")
	private String utmCampign;

	@ApiModelProperty(value ="utmTerm")
	private String utmTerm;

	@ApiModelProperty(value ="utmContent")
	private String utmContent;

	@ApiModelProperty(value ="leadId")
	private String leadId;
	
	@ApiModelProperty(value ="oemPartner")
	private String oemPartner;
	
	// DCM-410
	@ApiModelProperty(value ="spCode",example="")
	private String spCode;
	
	@ApiModelProperty(value ="solCode")
	private String solCode;
	
	@ApiModelProperty(value ="employeeCode")
	private String employeeCode;

	@ApiModelProperty(value ="branchCode")
	private String branchCode;

	@ApiModelProperty(value ="empBranchCode")
	private String empBranchCode;

	@ApiModelProperty(value ="regionCode")
	private String regionCode;
	
	@ApiModelProperty(value ="gclid")
	private String gclid;
	
	@ApiModelProperty(value ="Possible values are Yes / No", example="Yes")
	private String freezQuote;

	private String dealerCode;

	public CalculatePremiumRequest() {
		super();	
	}
	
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
	public VehicleDetails getVehicleDetails() {
		return vehicleDetails;
	}
	public void setVehicleDetails(VehicleDetails vehicleDetails) {
		this.vehicleDetails = vehicleDetails;
	}
	public String getRespType() {
		return respType;
	}
	public void setRespType(String respType) {
		this.respType = respType;
	}
	public String getReqType() {
		return reqType;
	}
	public void setReqType(String reqType) {
		this.reqType = reqType;
	}
	public String getIsproductcheck() {
		return isproductcheck;
	}
	public void setIsproductcheck(String isproductcheck) {
		this.isproductcheck = isproductcheck;
	}
	public String getIstranscheck() {
		return istranscheck;
	}
	public void setIstranscheck(String istranscheck) {
		this.istranscheck = istranscheck;
	}
	public String getIsNewUser() {
		return isNewUser;
	}
	public void setIsNewUser(String isNewUser) {
		this.isNewUser = isNewUser;
	}
	public String getPolicyED() {
		return policyED;
	}
	public void setPolicyED(String policyED) {
		this.policyED = policyED;
	}
	public String getPolicySD() {
		return policySD;
	}
	public void setPolicySD(String policySD) {
		this.policySD = policySD;
	}
	public String getExternalReferenceNumber() {
		return externalReferenceNumber;
	}
	public void setExternalReferenceNumber(String externalReferenceNumber) {
		this.externalReferenceNumber = externalReferenceNumber;
	}
	public String getPosCode() {
		return posCode;
	}
	public void setPosCode(String posCode) {
		this.posCode = posCode;
	}
	public PosDetails getPosDetails() {
		return posDetails;
	}
	public void setPosDetails(PosDetails posDetails) {
		this.posDetails = posDetails;
	}
	public String getIsPosOpted() {
		return isPosOpted;
	}
	public void setIsPosOpted(String isPosOpted) {
		this.isPosOpted = isPosOpted;
	}

	@JsonProperty("isFinalCalculateCall")
	public String getIsFinal() {
		return isFinal;
	}

	@JsonProperty("isFinalCalculateCall")
	public void setIsFinal(String isFinal) {
		this.isFinal = isFinal;
	}

	public ExistingTPPolicyDetails getExistingTPPolicyDetails() {
		return existingTPPolicyDetails;
	}

	public void setExistingTPPolicyDetails(ExistingTPPolicyDetails existingTPPolicyDetails) {
		this.existingTPPolicyDetails = existingTPPolicyDetails;
	}
	
	public String getProcess() {
		return process;
	}

	public void setProcess(String process) {
		this.process = process;
	}
	public String getSource() {
		return source;
	}
	public void setSource(String source) {
		this.source = source;
	}
	
	public String getAutoSubmit() {
		return autoSubmit;
	}

	public void setAutoSubmit(String autoSubmit) {
		this.autoSubmit = autoSubmit;
	}
	public String getUtmSource() {
		return utmSource;
	}

	public void setUtmSource(String utmSource) {
		this.utmSource = utmSource;
	}

	public String getUtmMedium() {
		return utmMedium;
	}

	public void setUtmMedium(String utmMedium) {
		this.utmMedium = utmMedium;
	}

	public String getUtmCampign() {
		return utmCampign;
	}

	public void setUtmCampign(String utmCampign) {
		this.utmCampign = utmCampign;
	}

	public String getUtmTerm() {
		return utmTerm;
	}

	public void setUtmTerm(String utmTerm) {
		this.utmTerm = utmTerm;
	}

	public String getUtmContent() {
		return utmContent;
	}

	public void setUtmContent(String utmContent) {
		this.utmContent = utmContent;
	}

	public String getLeadId() {
		return leadId;
	}

	public void setLeadId(String leadId) {
		this.leadId = leadId;
	}
	
	public String getSpCode() {
		return spCode;
	}

	public void setSpCode(String spCode) {
		this.spCode = spCode;
	}
	
	public String getEmployeeCode() {
		return employeeCode;
	}

	public void setEmployeeCode(String employeeCode) {
		this.employeeCode = employeeCode;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getEmpBranchCode() {
		return empBranchCode;
	}

	public void setEmpBranchCode(String empBranchCode) {
		this.empBranchCode = empBranchCode;
	}

	public String getRegionCode() {
		return regionCode;
	}

	public void setRegionCode(String regionCode) {
		this.regionCode = regionCode;
	}
	
	public String getSolCode() {
		return solCode;
	}

	public void setSolCode(String solCode) {
		this.solCode = solCode;
	}
	
	public String getGclid() {
		return gclid;
	}

	public void setGclid(String gclid) {
		this.gclid = gclid;
	}
	
	public ExistingODPolicyDetails getExistingODPolicyDetails() {
		return existingODPolicyDetails;
	}

	public void setExistingODPolicyDetails(ExistingODPolicyDetails existingODPolicyDetails) {
		this.existingODPolicyDetails = existingODPolicyDetails;
	}
	
	public String getOemPartner() {
		return oemPartner;
	}
	
	public void setOemPartner(String oemPartner) {
		this.oemPartner = oemPartner;
	}
	public String getFreezQuote() {
		return freezQuote;
	}

	public void setFreezQuote(String freezQuote) {
		this.freezQuote = freezQuote;
	}

	public String getDealerCode() {
		return dealerCode;
	}

	public void setDealerCode(String dealerCode) {
		this.dealerCode = dealerCode;
	}

}


