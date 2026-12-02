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
@Table(name = "OEM_MIBL_QUOTE_REQ_IDV_DTLS")
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuoteReqIdvDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OEM_MIBL_QUOTE_REQ_IDV_SEQ")
	@SequenceGenerator(name = "OEM_MIBL_QUOTE_REQ_IDV_SEQ", sequenceName = "OEM_MIBL_QUOTE_REQ_IDV_SEQ", initialValue = 1, allocationSize = 1)
	@Column(name = "ID", nullable = false)
	private Long id;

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

	@Column(name = "VehicleIDV")
	private String vehicleIdv;

	@Column(name = "BodyIDV")
	private String bodyIdv;

	@Column(name = "TrailerIDV")
	private String trailerIdv;

	@Column(name = "ElectricAccIDV")
	private String electricAccIdv;

	@Column(name = "NonElectricAccIDV")
	private String nonElectricAccIdv;

	@Column(name = "BifuelKitIDV")
	private String biFuelKitIdv;

	@Column(name = "TotalIDV")
	private String totalIdv;

}
