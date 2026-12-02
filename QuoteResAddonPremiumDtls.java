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
@Table(name = "OEM_MIBL_QUOTE_RES_ADDONPREM")
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuoteResAddonPremiumDtls implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OEM_MIBL_QUOTE_RES_ADONPREM_SQ")
	@SequenceGenerator(name = "OEM_MIBL_QUOTE_RES_ADONPREM_SQ", sequenceName = "OEM_MIBL_QUOTE_RES_ADONPREM_SQ", initialValue = 1, allocationSize = 1)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "QUOTE_REQ_ID")
	private Long quoteReqId;

	@Column(name = "OD_PREM_ID")
	private Long odPremId;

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

	@Column(name = "ADDONCODE")
	private String addonCode;

	@Column(name = "isPackage")
	private String isPackage;

	@Column(name = "PACKAGENAME")
	private String packageName;

	@Column(name = "ADDONNAME")
	private String addonName;

	@Column(name = "ADDON_PREM_AMT")
	private String addonPremAmt;

	@Column(name = "UIN")
	private String uin;

	@Column(name = "CALCULATEDON")
	private String calculatedOn;

	@Column(name = "ADDONRATE")
	private String addonRate;

	@Column(name = "FIXEDAMT")
	private String fixedAmt;

}
