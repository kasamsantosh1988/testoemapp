package com.vam.rsa.MiblWebService.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vam.rsa.MiblWebService.util.CommonUtil;

import lombok.Data;

@Data
@Entity
@Table(name = "OEM_MIBL_QUOTE_RES_ODPREM_DTLS")
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuoteResOdPremTenureWiseDtls implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OEM_MIBL_QUOTE_RES_ODPREM_SEQ")
	@SequenceGenerator(name = "OEM_MIBL_QUOTE_RES_ODPREM_SEQ", sequenceName = "OEM_MIBL_QUOTE_RES_ODPREM_SEQ", initialValue = 1, allocationSize = 1)
	@Column(name = "OD_PREM_ID", nullable = false)
	private Long odPremId;

	@Column(name = "QUOTE_REQ_ID")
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

	@Column(name = "Tenure")
	private String tenure;

	@Column(name = "TariffRate")
	private String tariffRate;

	@Column(name = "ODDiscPer")
	private String odDiscPer;

	@Column(name = "VehiclePremium")
	private String vehiclePremium;

	@Column(name = "TrailerPremium")
	private String trailerPremium;

	@Column(name = "OverturnCover")
	private String overturnCover;

	@Column(name = "ElectricAccPremium")
	private String electricAccPremium;

	@Column(name = "NonElectricAccPremium")
	private String nonElectricAccPremium;

	@Column(name = "BifuelKitPremium")
	private String biFuelKitPremium;

	@Column(name = "NetODpremium")
	private String netOdPremium;

	@Column(name = "GeogaphicExtnPremium")
	private String geogaphicExtnPremium;

	@Column(name = "HandicapDisPremium")
	private String handicapDisPremium;

	@Column(name = "IMT23Premium")
	private String imt23Premium;

	@Column(name = "IMT33Premium")
	private String imt33Premium;

	@Column(name = "IMT34Premium")
	private String imt34Premium;

	@Column(name = "IMT35Premium")
	private String imt35Premium;

	@Column(name = "IMT43Premium")
	private String imt43Premium;

	@Column(name = "IMT44Premium")
	private String imt44Premium;

	@Column(name = "VoluntaryDisc")
	private String voluntaryDisc;

	@Column(name = "AADiscAmount")
	private String aaDiscAmount;

	@Column(name = "AntiTheftDiscAmount")
	private String antiTheftDiscAmount;

	@Column(name = "NCBPer")
	private String ncbPer;

	@Column(name = "NCBAmount")
	private String ncbAmount;

	@Column(name = "Telematics_ODDiscPer")
	private String telematicsOdDiscPer;

	@Column(name = "AddonDiscountPer")
	private String addonDiscountPer;

	@Column(name = "BreakinLoadingPer")
	private String breakinLoadingPer;

	@Column(name = "LT_Discount_Percentage")
	private String ltDiscountPercentage;

	@Column(name = "CompDeductibles")
	private String compDeductibles;

	@Transient
	private List<QuoteResAddonPremiumDtls> quoteResponseAddonPremiumDtls;

}
