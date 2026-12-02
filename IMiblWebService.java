package com.vam.rsa.MiblWebService.service;

import org.springframework.stereotype.Component;

import com.vam.rsa.MiblWebService.dto.MIBLCPAInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLCancellationInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLPaymentInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLProposalInforReq;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteRequestDto;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteResponseDto;

@Component
public interface IMiblWebService {

	public Object MIBLProposalInfo(MIBLProposalInforReq proposalInforReq);
	public Object MIBLPaymentInfo(MIBLPaymentInfoReq  paymentInfoReq);
	public Object MIBLCPAInfo(MIBLCPAInfoReq cpaInfoReq);
	public Object MIBLCancellationInfo(MIBLCancellationInfoReq miblCancellationInfoReq);
	public MIBLQuoteResponseDto generateQuote(MIBLQuoteRequestDto miblQuoteRequestDto);
}
