/**
 * 
 */
package com.vam.rsa.MiblWebService.entity;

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
@Entity
@Table(name = "TTRN_mibl_NEWRENEWAL_cancel")
@Setter
@Getter
@ToString
public class TTRNMiblNewRneCancel {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TTRNMIBLNEWRNECANSEQ")
	@SequenceGenerator(name = "TTRNMIBLNEWRNECANSEQ", sequenceName = "TTRNMIBLNEWRNECANSEQ")
	@Column(length = 18)
	private Long id;
	
	@Column(name = "INSPOLICYNO")
	private String insPolicyNo;
	
	@Column(name = "INSPOLICYCANDEALERCODE")
	private String insPolicyndDealercd;
	
	@Column(name = "CANCDATE")
	private String cancDate;
	
	@Column(name = "CANCTIME")
	private String cancTime;
	
	@Column(name = "CANCREASON")
	private String cancReason;
	
	@Column(name = "ISVEHICLEDELIVERED")
	private Integer isVechDelivered;
	
	@Column(name = "APPREFUNDAMT")
	private Integer appRefundAmt;
	
	@Column(name = "REFUNDINFAVOUROF")
	private String refundInfavourOf;
	
	@Column(name = "INFAVOUROFNAME")
	private String inFavourOfName;
	
	@Column(name = "CANCREMARKS")
	private String cancRemarks;
	
	@Column(name = "REQUEST_DATE")
	private String reqDate;
	
	@Column(name = "REQUEST_TIME")
	private String reqTime;
	
	@Column(name = "STATUS")
	private String status;
	
	@Column(name = "CANCEL_NO")
	private String cancelNo;
	
	@Column(name = "RES_TIME")
	private String resTime;
	
	@Column(name = "REQ_COUNT")
	private String reqCount;
	
}
