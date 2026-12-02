/**
 * 
 */
package com.vam.rsa.MiblWebService.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author plakshmi01
 *
 */

@Getter
@Setter
@ToString
@Entity
@Table(name = "OEM_MIBL_CPA_INS")
public class TTRNMiblCPAService implements Serializable{/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "MIBLRSAServiceSeq")
	@SequenceGenerator(name = "MIBLRSAServiceSeq", sequenceName = "MIBL_Web_Service_Seq")
	@Column(length = 18)
	private Long id;
	
	@Column(name = "LEADBY")
	private String leadBy;
	
	@Column(name = "INSPOLICYTYPE")
	private String insPolicyType;
	
	@Column(name = "PROPOSALCREATEDDATE")
	private String proposalCreatedDate;
	
	@Column(name = "PROPOSALCREATEDTIME")
	private String proposalCreatedTime;
	
	@Column(name = "TRANSACTIONID")
	private String transcationId;
	
	@Column(name = "VISOFNUMBER")
	private String visOfNum;
	
	@Column(name = "INSPOLICYISSUINGDEALERCODE")
	private String insPolIssuDealerCd;
	
	@Column(name = "INSPOLICYEFFECTIVEDATE")
	private String insPolicyEffDate;
	
	@Column(name = "INSPOLICYEFFECTIVETIME")
	private String insPolicyEffTime;
	
	@Column(name = "INSPOLICYEXPIRYDATE")
	private String insPolicyExpDate;
	
	@Column(name = "SALUTATION")
	private String salutation;
	
	@Column(name = "FIRSTNAME")
	private String firstName;
	
	@Column(name = "MIDDLENAME")
	private String middleName;
	
	@Column(name = "LASTNAME")
	private String lastName;
	
	@Column(name = "GENDER")
	private String gender;
	
	@Column(name = "DATEOFBIRTH")
	private String dateOfBirth;
	
	@Column(name = "ADDRESS1")
	private String address1;
	
	@Column(name = "ADDRESS2")
	private String address2;
	
	@Column(name = "ADDRESS3")
	private String address3;
	
	@Column(name = "CITYCODE")
	private String cityCode;
	
	@Column(name = "STATECODE")
	private String stateCode;
	
	@Column(name = "PINCODE")
	private String pincode;
	
	@Column(name = "EMAIL")
	private String email;
	
	@Column(name = "PROPOSERPAN")
	private String proposerPan;
	
	@Column(name = "PAOWNDRIVERNOMNAME")
	private String paownDriverNomName;
	
	@Column(name = "PAOWNDRIVERNOMGENDER")
	private String paownDriverNomGender;
	
	@Column(name = "PAOWNDRIVERNOMAGE")
	private Integer paownDriverNomAge;
	
	@Column(name = "PAOWNDRIVERNOMRELEATION")
	private String paownDriverNomRelation;
	
	@Column(name = "PAOWNDRIVERAPPOINTEENAME")
	private String paownDriverAppointeeName;
	
	@Column(name = "PAOWNDRIVERAPPOINTEERELATION")
	private String paownDriverAppointeeRelation;
	
	@Column(name = "DISCPER")
	private Integer discPer;
	
	@Column(name = "NCBFLAG")
	private Integer NcbFlag;
	
	@Column(name = "NCBPER")
	private Integer NcbPer;
	
	@Column(name = "NCBAMOUNT")
	private Integer NcbAmount;
	
	@Column(name = "SCPACOVERPREMOWNERDRIVER")
	private Integer scpaCoverPreownerDriver;
	
	@Column(name = "TOTALPREMIUM")
	private Integer totalPremium;
	
	@Column(name = "GROSSPREMIUM")
	private Integer grossPremium;
	
	@Column(name = "PAYMENTID")
	private Integer paymentId;
	
	@Column(name = "PROPOSERPAYMENTMODE")
	private String proposerPaymentMode;
	
	@Column(name = "PREVPOLICYNO")
	private String prePolicyNo;
	
	@Column(name = "FIRSTISSINGDEALERCODE")
	private String firstIsSingDealerCode;
	
	@Column(name = "PREVPOLICYEFFECTIVEDATE")
	private String prePolicyEffectveDate;
	
	@Column(name = "PREVPOLICYEXPIRYDATE")
	private String prePolicyExpiryDate;
	
	@Column(name = "PREVINSURCOMPANYCODE")
	private String prevInsurCompanyCode;
	
	@Column(name = "PREVINSURCOMPANYNAME")
	private String prevInsurCompanyName;
	
	@Column(name = "PREVINSURCOMPANYADD")
	private String prevInsurCompanyAdd;
	
	@Column(name = "PSPNAME")
	private String pspName;
	
	@Column(name = "PSPAADHAARCARDNUMBER")
	private String pspAsdharCardNumber;
	
	@Column(name = "PSPPANNUMBER")
	private String pspPanNumber;
	
	@Column(name = "PSPUNIQUENO")
	private String psUniqueNo;
	
	@Column(name = "BUYERSTATECODE")
	private String buyersStateCode;

	@Column(name = "INSOFFICECODE")
	private String insOfficeCode;
	
	@Column(name = "INSSTATECODE")
	private String insStateCode;
	
	@Column(name = "BUYERGSTIN")
	private String buyersGstin;
	
	@Column(name = "SGSTPER")
	private Integer sgstPer;
	
	@Column(name = "SGSTAMOUNT")
	private Integer sgstAmount;
	
	@Column(name = "CGSTPER")
	private Integer cgstPer;
	
	@Column(name = "CGSTAMOUNT")
	private Integer cgstAmount;
	
	@Column(name = "IGSTPER")
	private Integer igstPer;
	
	@Column(name = "IGSTAMOUNT")
	private Integer igstAmount;
	
	@Column(name = "GSTCESSPER")
	private Integer gstCessPer;
	
	@Column(name = "GSTCESSAMOUNT")
	private Integer gstCessAmount;
	
	@Column(name = "MOBILENO")
	private Integer mobileNo;
	
	@Column(name = "MISPCODE")
	private String mispCode;
	
	@Column(name = "SOLICTATIONTYPE")
	private String solictationType;
	
	@Column(name = "PROPOSERAADHAARNUMBER")
	private Integer proposerAadharNumber;
	
	@Column(name = "PROPOSERAADHAAREID")
	private String proposerAadhaarEid;
	
	@Column(name = "ISPROPOSERFORM60")
	private Integer isProposerForm60;
	
	@Column(name = "PROPOSEREIA")
	private String proposerEia;
	
	@Column(name = "PSPOTHERIDTYPE")
	private String pspOtherIdType;
	
	@Column(name = "PSPOTHERIDNUMBER")
	private String pspOthIdNo;
	
	@Column(name = "ISPREVPOLICYVISOF")
	private Integer isPrePolIsOf;
	
	@Column(name = "SCPA_CURRENT_TENURE")
	private Integer scpaCurrTenure;
	
	@Column(name = "SCPA_PREVIOUS_TENURE")
	private Integer scpaPrevTenure;
	
	@Column(name = "SCPASUMINSURED")
	private Integer scpaSumInsured;
	
	@Column(name = "POLICYNO")
	private String policyNo;
	
	@Column(name = "PROPOSALNO")
	private String proposalNo;
	
	@Column(name = "INSPROCESSEDDATE")
	private String insProcessDate;
	
	@Column(name = "INSPROCESSEDTIME")
	private String insProcessTime;
	
	@Column(name = "PROPOSALSTATUS")
	private String proposalStatus;
	
	@Column(name = "REJECTIONMSG")
	private String rejectionMsg;
	
	@Column(name = "ICINVOICENO")
	private String icInVoiceNo;
	
	@Column(name = "REQUEST_DATE")
	private String reqDate;
	
	@Column(name = "REQUEST_TIME")
	private String reqTime;
	
	@Column(name = "REQUEST_COUNT")
	private String reqCount;
	
	@Column(name = "RESPONSE_TIME")
	private String resTime;
	
	
}
