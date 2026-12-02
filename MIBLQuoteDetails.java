package com.vam.rsa.MiblWebService.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vam.rsa.MiblWebService.util.CommonUtil;

import lombok.Data;

@Data
@Entity
@Table(name = "OEM_MIBL_QUOTE_DTLS")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MIBLQuoteDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OEM_MIBL_QUOTE_DTLS_SEQ")
	@SequenceGenerator(name = "OEM_MIBL_QUOTE_DTLS_SEQ", sequenceName = "OEM_MIBL_QUOTE_DTLS_SEQ", initialValue = 1, allocationSize = 1)
	@Column(name = "QUOTE_REQ_ID", nullable = false)
	private Long quoteReqId;

	@Column(name = "VISoFQuoteReqNo")
	private String visOfQuoteReqNo;

	@Column(name = "InsQuoteNo")
	private String insQuoteNo;

	@Column(name = "CREATED_TIME")
	@CreationTimestamp
	@JsonFormat(pattern = CommonUtil.COMMON_DATE_TIME_FORMAT)
	private LocalDateTime createdTime;

	@Column(name = "MODIFIED_TIME")
	@UpdateTimestamp
	@JsonFormat(pattern = CommonUtil.COMMON_DATE_TIME_FORMAT)
	private LocalDateTime modifiedTime;

	@Column(name = "VISoFQuoteReqDate")
	private String visOfQuoteReqDate;

	@Column(name = "VISoFQuoteReqTime")
	private String visOfQuoteReqTime;

	@Column(name = "InsPolicyType")
	private String insPolicyType;

	@Column(name = "InsCoverType")
	private String insCoverType;

	@Column(name = "Policy_OD_Tenure")
	private String policyOdTenure;

	@Column(name = "Policy_TP_Tenure")
	private String policyTpTenure;

	@Column(name = "PolicyODEffectiveDate")
	private String policyOdEffectiveDate;

	@Column(name = "PolicyODExpiryDate")
	private String policyOdExpiryDate;

	@Column(name = "PolicyTPEffectiveDate")
	private String policyTpEffectiveDate;

	@Column(name = "PolicyTPExpiryDate")
	private String policyTpExpiryDate;

	@Column(name = "IsCPACover")
	private String isCpaCover;

	@Column(name = "CPATenure")
	private String cpaTenure;

	@Column(name = "IsIMT46")
	private String isImt46;

	@Column(name = "IsPACoverPillionRider")
	private String isPaCoverPillionRider;

	@Column(name = "NoOfPaidDriverPA")
	private String noOfPaidDriverPa;

	@Column(name = "NoOfCleanerPA")
	private String noOfCleanerPa;

	@Column(name = "NoOfConductorPA")
	private String noOfConductorPa;

	@Column(name = "NoOfHelperPA")
	private String noOfHelperPa;

	@Column(name = "PASumInsuredPerEmployee")
	private String paSumInsuredPerEmployee;

	@Column(name = "PANoOfPerson")
	private String paNoOfPerson;

	@Column(name = "PASumInsuredPerUnnamedperson")
	private String paSumInsuredPerUnnamedPerson;

	@Column(name = "NoOfPaidDriverLL")
	private String noOfPaidDriverLl;

	@Column(name = "NoOfCleanerLL")
	private String noOfCleanerLl;

	@Column(name = "NoOfConductorLL")
	private String noOfConductorLl;

	@Column(name = "NoOfHelperLL")
	private String noOfHelperLl;

	@Column(name = "LLOtherEmpCount")
	private String llOtherEmpCount;

	@Column(name = "LLUnnamedPassCount")
	private String llUnnamedPassCount;

	@Column(name = "LLNFPPCount")
	private String llNfppCount;

	@Column(name = "IsExtTPPD")
	private String isExtTppd;

	@Column(name = "ISGeographicExtn")
	private String isGeographicExtn;

	@Column(name = "IsBangladeshCovered")
	private String isBangladeshCovered;

	@Column(name = "IsBhutanCovered")
	private String isBhutanCovered;

	@Column(name = "IsMaldivesCovered")
	private String isMaldivesCovered;

	@Column(name = "IsNepalCovered")
	private String isNepalCovered;

	@Column(name = "IsPakistanCovered")
	private String isPakistanCovered;

	@Column(name = "IsSriLankaCovered")
	private String isSriLankaCovered;

	@Column(name = "IsIMT23")
	private String isImt23;

	@Column(name = "IsIMT33")
	private String isImt33;

	@Column(name = "IsIMT34")
	private String isImt34;

	@Column(name = "IsIMT35")
	private String isImt35;

	@Column(name = "IsIMT43")
	private String isImt43;

	@Column(name = "IsIMT44")
	private String isImt44;

	@Column(name = "IsIMT45")
	private String isImt45;

	@Column(name = "IsOverturnCover")
	private String isOverturnCover;

	@Column(name = "ReqODDiscPer")
	private String reqOdDiscPer;

	@Column(name = "VoluntaryDeductible")
	private String voluntaryDeductible;

	@Column(name = "IsAAMembership")
	private String isAaMembership;

	@Column(name = "IsAntiTheftAttached")
	private String isAntiTheftAttached;

	@Column(name = "IsHandicapVehicle")
	private String isHandicapVehicle;

	@Column(name = "NCBFlag")
	private String ncbFlag;

	@Column(name = "NCBcarryforwardPer")
	private String ncbCarryForwardPer;

	@Column(name = "IsOwnPremises")
	private String isOwnPremises;

	@Column(name = "Telematics_Score")
	private String telematicsScore;

	@Column(name = "Telematics_Score_Date")
	private String telematicsScoreDate;

	@Column(name = "OdometerReading")
	private String odometerReading;

	@Column(name = "RequiredKM")
	private String requiredKm;

	@Column(name = "DealCode")
	private String dealCode;

	@Column(name = "EMICoverMonth")
	private String emiCoverMonth;

	@Column(name = "EMICoverInstlmntAmt")
	private String emiCoverInstlmntAmt;

	@Column(name = "EMICoverLoanAmt")
	private String emiCoverLoanAmt;

	@Column(name = "RTIcoverAmount")
	private String rtiCoverAmount;

	@Column(name = "DailyCashNoOfDays")
	private String dailyCashNoOfDays;

	@Column(name = "HelmetcoverSI")
	private String helmetCoverSi;

	@Column(name = "Helmetcoverinvoicedate")
	private String helmetCoverInvoiceDate;

	@Column(name = "IsPrevPolicyVISoF")
	private String isPrevPolicyVisOf;

	@Column(name = "PrevInsurCompanyCode")
	private String prevInsurCompanyCode;

	@Column(name = "PrevPolicyNo")
	private String prevPolicyNo;

	@Column(name = "PrevPolicyEffectiveDate")
	private String prevPolicyEffectiveDate;

	@Column(name = "PrevPolicyExpiryDate")
	private String prevPolicyExpiryDate;

	@Column(name = "PrevODpolicyTenure")
	private String prevOdPolicyTenure;

	@Column(name = "PrevTPPolicyTenure")
	private String prevTpPolicyTenure;

	@Column(name = "PrevNCBPer")
	private String prevNcbPer;

	@Column(name = "isBreakin")
	private String isBreakin;

	@Column(name = "IsTransferCase")
	private String isTransferCase;

	@Column(name = "ODClaims")
	private String odClaims;

	@Column(name = "LastClaimDate")
	private String lastClaimDate;

	@Column(name = "TotalClaimAmount")
	private String totalClaimAmount;

	@Column(name = "PrevPolicyEMICoverMonth")
	private String prevPolicyEmiCoverMonth;

	@Column(name = "PrevPolicyEMICoverInstlmntAmt")
	private String prevPolicyEmiCoverInstlmntAmt;

	@Column(name = "PrevPolicyEMICoverLoanAmt")
	private String prevPolicyEmiCoverLoanAmt;

	@Column(name = "PrevPolicyRTIcoverAmount")
	private String prevPolicyRtiCoverAmount;

	@Column(name = "PrevPolicyDailyCashNoOfDays")
	private String prevPolicyDailyCashNoOfDays;

	@Column(name = "PrevPolicyHelmetcoverSI")
	private String prevPolicyHelmetCoverSi;

	@Column(name = "PrevPolicyHelmetcoverinvoicedate")
	private String prevPolicyHelmetCoverInvoiceDate;

	@Column(name = "VehicleClass")
	private String vehicleClass;

	@Column(name = "VehicleType")
	private String vehicleType;

	@Column(name = "VehicleSubClass")
	private String vehicleSubClass;

	@Column(name = "CVMiscType")
	private String cvMiscType;

	@Column(name = "CarrierType")
	private String carrierType;

	@Column(name = "GVW")
	private String gvw;

	@Column(name = "SeatingCapacity")
	private String seatingCapacity;

	@Column(name = "VehicleInvoiceDate")
	private String vehicleInvoiceDate;

	@Column(name = "Make")
	private String make;

	@Column(name = "ModelCode")
	private String modelCode;

	@Column(name = "VariantCode")
	private String variantCode;

	@Column(name = "FuelType")
	private String fuelType;

	@Column(name = "IsHazardousUse")
	private String isHazardousUse;

	@Column(name = "ChassisNo")
	private String chassisNo;

	@Column(name = "CC")
	private String cc;

	@Column(name = "KW")
	private String kw;

	@Column(name = "NoOfWheels")
	private String noOfWheels;

	@Column(name = "NoOfTrailers")
	private String noOfTrailers;

	@Column(name = "IsNonAgricultureTrailer")
	private String isNonAgricultureTrailer;

	@Column(name = "YearOfManufacture")
	private String yearOfManufacture;

	@Column(name = "MIBLRequest_RTOZoneCode")
	private String miblRequestRtoZoneCode;

	@Column(name = "RTOCode")
	private String rtoCode;

	@Column(name = "RegistrationDate")
	private String registrationDate;

	@Column(name = "RegistrationNo")
	private String registrationNo;

	@Column(name = "IsBiFuelCompFitted")
	private String isBiFuelCompFitted;

	@Column(name = "IsTestDriveVehicle")
	private String isTestDriveVehicle;

	@Column(name = "IsFreeInsurance")
	private String isFreeInsurance;

	@Column(name = "ISCSD")
	private String isCsd;

	@Column(name = "ExShowRoomPrice")
	private String exShowroomPrice;

	@Column(name = "NonElectricAccInvoiceAmount")
	private String nonElectricAccInvoiceAmount;

	@Column(name = "ElectricAccInvoiceAmount")
	private String electricAccInvoiceAmount;

	@Column(name = "BiFuelKitValue")
	private String biFuelKitValue;

	@Column(name = "ProposerType")
	private String proposerType;

	@Column(name = "PINCode")
	private String pinCode;

	@Column(name = "BuyerStateCode")
	private String buyerStateCode;

	@Column(name = "InsStateCode")
	private String insStateCode;

	@Column(name = "LeadBy")
	private String leadBy;

	@Column(name = "InsPolicyIssuingDealerCode")
	private String insPolicyIssuingDealerCode;

	@Column(name = "QuoteStatus")
	private String quoteStatus;

	@Column(name = "ProcessedDate")
	private String processedDate;

	@Column(name = "ProcessedTime")
	private String processedTime;

	@Column(name = "QuoteValidUpto")
	private String quoteValidUpto;

	@Column(name = "Remarks")
	private String remarks;

	@Column(name = "Response_RTOZoneCode")
	private String responseRtoZoneCode;

	@Column(name = "TotalVehiclePremium")
	private String totalVehiclePremium;

	@Column(name = "TotalTrailerPremium")
	private String totalTrailerPremium;

	@Column(name = "TotalOverturnCover")
	private String totalOverturnCover;

	@Column(name = "TotalElectricAccPremium")
	private String totalElectricAccPremium;

	@Column(name = "TotalNonElectricAccPremium")
	private String totalNonElectricAccPremium;

	@Column(name = "TotalBifuelKitPremium")
	private String totalBiFuelKitPremium;

	@Column(name = "TotalNetODpremium")
	private String totalNetODpremium;

	@Column(name = "ExtTPPD")
	private String extTppd;

	@Column(name = "BasicTPL")
	private String basicTpl;

	@Column(name = "BifuelTPpremium")
	private String biFuelTpPremium;

	@Column(name = "GeographicExtnTPPremium")
	private String geographicExtnTpPremium;

	@Column(name = "IMT34TP")
	private String imt34Tp;

	@Column(name = "IMT45TP")
	private String imt45Tp;

	@Column(name = "IMT46TP")
	private String imt46Tp;

	@Column(name = "TotalTP")
	private String totalTp;

	@Column(name = "PACoverPremPaidDriver")
	private String paCoverPremPaidDriver;

	@Column(name = "PACoverPremOwnerDriver")
	private String paCoverPremOwnerDriver;

	@Column(name = "PACoverPremUnnamedPerson")
	private String paCoverPremUnnamedPerson;

	@Column(name = "PACoverPremConductor")
	private String paCoverPremConductor;

	@Column(name = "PACoverPremCleaner")
	private String paCoverPremCleaner;

	@Column(name = "PACoverPremHelper")
	private String paCoverPremHelper;

	@Column(name = "PACoverPillionRider")
	private String paCoverPillionRider;

	@Column(name = "PACoverUnnamedDriver")
	private String paCoverUnnamedDriver;

	@Column(name = "PATotalPremium")
	private String paTotalPremium;

	@Column(name = "LLPaidDrivPremium")
	private String llPaidDrivPremium;

	@Column(name = "LLCleanerPremium")
	private String llCleanerPremium;

	@Column(name = "LLConductorPremium")
	private String llConductorPremium;

	@Column(name = "LLHelperPremium")
	private String llHelperPremium;

	@Column(name = "LLNFPPPremium")
	private String llNfppPremium;

	@Column(name = "LLOtherEmpPremium")
	private String llOtherEmpPremium;

	@Column(name = "LLUnnamedPassPremium")
	private String llUnnamedPassPremium;

	@Column(name = "TotalLegalLiability")
	private String totalLegalLiability;

	@Column(name = "NetLiabilityPremiumB")
	private String netLiabilityPremiumB;

	@Column(name = "TotalPremium")
	private String totalPremium;

	@Column(name = "GrossPremium")
	private String grossPremium;

	@Column(name = "SGSTPer")
	private String sgstPer;

	@Column(name = "SGSTAmount")
	private String sgstAmount;

	@Column(name = "CGSTPer")
	private String cgstPer;

	@Column(name = "CGSTAmount")
	private String cgstAmount;

	@Column(name = "IGSTPer")
	private String igstPer;

	@Column(name = "IGSTAmount")
	private String igstAmount;

	@Column(name = "GSTCessPer")
	private String gstCessPer;

	@Column(name = "GSTCessAmount")
	private String gstCessAmount;

	@Column(name = "TPSGSTPer")
	private String tpSgstPer;

	@Column(name = "TPSGSTAmount")
	private String tpSgstAmount;

	@Column(name = "TPCGSTPer")
	private String tpCgstPer;

	@Column(name = "TPCGSTAmount")
	private String tpCgstAmount;

	@Column(name = "TPIGSTPer")
	private String tpIgstPer;

	@Column(name = "TPIGSTAmount")
	private String tpIgstAmount;

	@Column(name = "STATUS")
	private String status;

	@Column(name = "VISOF_PROGRAM_NAME")
	private String visofProgramName;
}
