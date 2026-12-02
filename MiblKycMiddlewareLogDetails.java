package com.vam.rsa.MiblWebService.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vam.rsa.MiblWebService.util.CommonUtil;

import lombok.Data;

@Data
@Entity
@Table(name = "OEM_MIBL_KYC_SERVICE_LOG")
@JsonIgnoreProperties(ignoreUnknown = true)

public class MiblKycMiddlewareLogDetails implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "OEM_MIBL_KYC_SERVICE_LOG_SEQ")
	@SequenceGenerator(name = "OEM_MIBL_KYC_SERVICE_LOG_SEQ", sequenceName = "OEM_MIBL_KYC_SERVICE_LOG_SEQ", initialValue = 1, allocationSize = 1)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Lob
	@Column(name="REQUEST_JSON")
	private byte[] requestJson;

	@Lob
	@Column(name="RESPONSE_JSON")
	private byte[] responseJson;

	@Column(name = "REQUEST_TIME")
	@JsonFormat(pattern = CommonUtil.COMMON_DATE_TIME_FORMAT)
	private LocalDateTime requestTime;

	@Column(name = "RESPONSE_TIME")
	@UpdateTimestamp
	@JsonFormat(pattern = CommonUtil.COMMON_DATE_TIME_FORMAT)
	private LocalDateTime responseTime;

	@Column(name = "TRANSACTION_ID")
	private String transactionId;

	@Column(name = "VISOF_KYC_REQ_NO")
	private String visOfKycReqNo;

	@Column(name = "STATUS")
	private String status;
	
	@Column(name = "CUSTOMER_TYPE")
	private String customerType;
	
	@Column(name = "CUSTOMER_NAME")
	private String customerName;
	
	@Column(name = "ERROR_MESSAGE")
	private String errorMessage;
}
