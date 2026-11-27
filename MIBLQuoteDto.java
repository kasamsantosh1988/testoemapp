package com.vam.rsa.MiblWebService.PremiumCalculation.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import com.vam.rsa.MiblWebService.entity.MIBLQuoteDetails;
import com.vam.rsa.MiblWebService.entity.QuoteReqAddons;
import com.vam.rsa.MiblWebService.entity.QuoteReqIdvDetails;
import com.vam.rsa.MiblWebService.entity.QuoteResOdPremTenureWiseDtls;
import com.xerago.rsa.dto.request.FourWheelerCalculatePremiumRequest;
import com.xerago.rsa.dto.response.PremiumDetails;

import lombok.Data;

@Data
public class MIBLQuoteDto implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private MIBLQuoteRequestDto miblQuoteRequest;
	
	private MIBLQuoteDetails miblQuoteDetails;
	private List<QuoteReqAddons> quoteRequestAddons;
	private List<QuoteReqIdvDetails> quoteRequestIdvDetails;
	private List<QuoteResOdPremTenureWiseDtls> quoteResponseOdPremTenureWiseDtls;

	private MIBLQuoteResponseDto miblQuoteResponse;
	
	private FourWheelerCalculatePremiumRequest calculatePremiumRequest;
	private PremiumDetails premiumDetails;
	
	private LocalDateTime miblMiddlewareRequestTime;
	private LocalDateTime d2cIntegrationRequestTime;
	private LocalDateTime d2cIntegrationResponseTime;
	
	private String exceptionMsg;
	private String d2cErrMsg;
}
