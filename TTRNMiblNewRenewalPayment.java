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

import org.hibernate.annotations.Where;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author plakshmi01
 *
 */

@Entity
@Table(name = "ttrn_mibl_newrenewal_payment")
@Setter
@Getter
@ToString
public class TTRNMiblNewRenewalPayment {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TTRNMIBLNEWRNECANSEQ")
	@SequenceGenerator(name = "TTRNMIBLNEWRNECANSEQ", sequenceName = "TTRNMIBLNEWRNECANSEQ")
	@Column(length = 18)
	private Long id;
	
	@Column(name = "INSPOLICYNO")
	private String insPolicyNo;
	
	@Column(name = "INSPROPOSALNO")
	private String insProposalNo;
	
	@Column(name = "RECONCILEDCHEQUENO")
	private String reconciledCheqNo;
	
	@Column(name = "RECONCILEDCHEQUEDATE")
	private String reconciledCheqDate;
	
	@Column(name = "RECONCILEDCHEQUEBANK")
	private String reconciledCheqBank;
	
	@Column(name = "RECONCILEDCHEQUEBRANCH")
	private String reconciledCheqBranch;
	
	@Column(name = "RECONCILEDCHEQUEAMOUNT")
	private Integer reconciledCheqAmt;
	
	@Column(name = "RECONCILEDCHEQUEISSUEDBY")
	private String reconciledCheqIssusedBy;
	
	@Column(name = "PAYINSLIPNO")
	private String payInsliNo;
	
	@Column(name = "PAYINSLIPDATE")
	private String payInslipDate;
	
	@Column(name = "UNIQUEREFERENCENO")
	private String uniqueRefNo;
	
	@Column(name = "CHEQUEAMOUNT")
	private Integer chequeAmt;
	
	@Column(name = "REQUEST_TIME")
	private String reqTime;
	
	@Column(name = "STATUS")
	private String status;
	
	@Column(name = "RESPONSE_TIME")
	private String responseTime;
	
	@Column(name = "REQUEST_COUNT")
	private String reqCount;
	
	@Column(name = "PROPOSERPAYMENTMODE")
	private char proposerPaymentMode;
	
}
