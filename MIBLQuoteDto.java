package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import com.vam.rsa.MiblWebService.entity.MIBLQuoteDetails;
import com.vam.rsa.MiblWebService.entity.QuoteReqAddons;
import com.vam.rsa.MiblWebService.entity.QuoteReqIdvDetails;
import com.vam.rsa.MiblWebService.entity.QuoteResOdPremTenureWiseDtls;
import com.xerago.rsa.dto.goodsandpassengercaryying.request.GoodsCarryingCalculatePremiumRequest;
import com.xerago.rsa.dto.goodsandpassengercaryying.request.PassengerCarryingCalculatePremiumRequest;
import com.xerago.rsa.dto.privatecar.request.CalculatePremiumRequest;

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

	private CalculatePremiumRequest privateCarCalculatePremiumRequest;
	private com.xerago.rsa.dto.privatecar.response.PremiumDetails privateCarPremiumDetails;

	//Goods Carrying Vehicle and Miscellaneous Vehicle has the similar Request and Response models and mappings w.r.t D2C
	private GoodsCarryingCalculatePremiumRequest goodsCarryingCalculatePremiumRequest;
	private com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails goodsCarryingPremiumDetails;

	private PassengerCarryingCalculatePremiumRequest passengerCarryingCalculatePremiumRequest;
	private com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails passengerCarryingPremiumDetails;

	private LocalDateTime miblMiddlewareRequestTime;
	private LocalDateTime d2cIntegrationRequestTime;
	private LocalDateTime d2cIntegrationResponseTime;
	private int d2CAttempts;

	private String exceptionMsg;
	private String d2cErrMsg;

	boolean hasRSA = false;
	boolean hasLAC = false;
	private String maintainedRSAPremium = "";
	private String maintainedLACPremium = "";

}
