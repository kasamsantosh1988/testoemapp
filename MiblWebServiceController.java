package com.vam.rsa.MiblWebService.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.vam.rsa.MiblWebService.PremiumCalculation.dto.MIBLQuoteRequestDto;
import com.vam.rsa.MiblWebService.dto.MIBLCPAInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLCancellationInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLPaymentInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLProposalInforReq;
import com.vam.rsa.MiblWebService.service.IMiblWebService;
import com.vam.rsa.MiblWebService.util.CommonUtil;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class MiblWebServiceController {

	@Autowired
	private IMiblWebService miblWebService;

	@PostMapping(value = "MIBLProposalInfo",consumes = {CommonUtil.MEDIA_TYPE_XML, MediaType.APPLICATION_XML_VALUE}, produces = {CommonUtil.MEDIA_TYPE_XML,MediaType.APPLICATION_XML_VALUE})
	public ResponseEntity<Object> miblProposalInfo(@RequestBody MIBLProposalInforReq proposalInforReq){
		log.info("--------------- START MIBLProposalInfo() ------------------");
		Object miblPro = miblWebService.MIBLProposalInfo(proposalInforReq); 
		log.info("--------------- END MIBLProposalInfo() ------------------");
		return new ResponseEntity<Object>(miblPro, HttpStatus.CREATED); 
	}  

	@PostMapping(value = "MIBLPaymentInfo" , consumes = {CommonUtil.MEDIA_TYPE_XML, MediaType.APPLICATION_XML_VALUE}, produces = {CommonUtil.MEDIA_TYPE_XML,MediaType.APPLICATION_XML_VALUE})
	public ResponseEntity<Object> miblPaymentInfo(@RequestBody MIBLPaymentInfoReq  paymentInfoReq){
		log.info("--------------START MIBLPaymentInfo()--------------"); 
		Object miblPay = miblWebService.MIBLPaymentInfo(paymentInfoReq);
		log.info("--------------- END MIBLPaymentInfo() ------------------"); 
		return new ResponseEntity<Object>(miblPay,HttpStatus.CREATED);  
	}

	@PostMapping(value= "MIBLCPAInfo", consumes= {CommonUtil.MEDIA_TYPE_XML, MediaType.APPLICATION_XML_VALUE}, produces = {CommonUtil.MEDIA_TYPE_XML,MediaType.APPLICATION_XML_VALUE})
	public ResponseEntity<Object> miblCPAInfo(@RequestBody MIBLCPAInfoReq cpaInfoReq){
		log.info("-------------START MIBLCPAInfo()----------"); 
		Object miblCpa=miblWebService.MIBLCPAInfo(cpaInfoReq); 
		log.info("--------------- END MIBLCPAInfo() ------------------"); 
		return new ResponseEntity<Object>(miblCpa,HttpStatus.CREATED);   
	}

	@PostMapping(value= "MIBLCancellationInfo", consumes= {CommonUtil.MEDIA_TYPE_XML, MediaType.APPLICATION_XML_VALUE}, produces = {CommonUtil.MEDIA_TYPE_XML,MediaType.APPLICATION_XML_VALUE})
	public ResponseEntity<Object> miblCancellationInfo(@RequestBody MIBLCancellationInfoReq miblCancellationInfoReq){
		log.info("-------------START MIBLCancellationInfo()----------"); 
		Object miblCancellation=miblWebService.MIBLCancellationInfo(miblCancellationInfoReq); 
		log.info("--------------- END MIBLCancellationInfo() ------------------"); 
		return new ResponseEntity<Object>(miblCancellation,HttpStatus.CREATED);   
	}

	@PostMapping(value = "/generateQuote", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> generateQuote(@RequestBody MIBLQuoteRequestDto miblQuoteRequestDto) {
		return new ResponseEntity<Object>(miblWebService.generateQuote(miblQuoteRequestDto), HttpStatus.CREATED);
	}

}
