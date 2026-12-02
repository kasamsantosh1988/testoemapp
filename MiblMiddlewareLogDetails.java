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
@Table(name = "MIBL_MIDDLEWARE_LOG_DETAILS")
@JsonIgnoreProperties(ignoreUnknown = true)

public class MiblMiddlewareLogDetails implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "MIBL_MIDDLEWARE_LOG_DETAILS_SQ")
	@SequenceGenerator(name = "MIBL_MIDDLEWARE_LOG_DETAILS_SQ", sequenceName = "MIBL_MIDDLEWARE_LOG_DETAILS_SQ", initialValue = 1, allocationSize = 1)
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

	@Column(name = "REQUEST_TYPE")
	private String requestType;

	@Column(name = "VISoFQuoteReqNo")
	private String visOfQuoteReqNo;

	@Column(name = "InsQuoteNo")
	private String insQuoteNo;

	@Column(name = "STATUS")
	private String status;
}
