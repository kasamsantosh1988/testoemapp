package com.vam.rsa.MiblWebService.service.impl;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.persistence.Tuple;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vam.rsa.MiblWebService.dao.IMiblWebServiceDao;
import com.vam.rsa.MiblWebService.dto.GetKycStatusDetailsRequest;
import com.vam.rsa.MiblWebService.dto.GetKycStatusDetailsResponse;
import com.vam.rsa.MiblWebService.dto.MIBLCPAInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLCPAInfoResponse;
import com.vam.rsa.MiblWebService.dto.MIBLCancellationInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLCancellationInfoResponse;
import com.vam.rsa.MiblWebService.dto.MIBLPaymentInfoReq;
import com.vam.rsa.MiblWebService.dto.MIBLPaymentInfoResponse;
import com.vam.rsa.MiblWebService.dto.MIBLProposalInfoResponse;
import com.vam.rsa.MiblWebService.dto.MIBLProposalInforReq;
import com.vam.rsa.MiblWebService.dto.MiblXMLthread;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.AddonsPremiumDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.IdvDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteDto;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteRequestDto;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteResponseDto;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.OdPremTenureWiseDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.QuoteResponseDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.TotalOdPremiumDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.TotalPremiumAndGstDetails;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.TpPremiumDetails;
import com.vam.rsa.MiblWebService.entity.MIBLQuoteDetails;
import com.vam.rsa.MiblWebService.entity.MiblKycMiddlewareLogDetails;
import com.vam.rsa.MiblWebService.entity.QuoteReqAddons;
import com.vam.rsa.MiblWebService.entity.QuoteReqIdvDetails;
import com.vam.rsa.MiblWebService.entity.QuoteResAddonPremiumDtls;
import com.vam.rsa.MiblWebService.entity.QuoteResOdPremTenureWiseDtls;
import com.vam.rsa.MiblWebService.props.WebServiceDataMiblProps;
import com.vam.rsa.MiblWebService.queries.MIBLQueries;
import com.vam.rsa.MiblWebService.service.IMiblWebService;
import com.vam.rsa.MiblWebService.util.CommonUtil;
import com.xerago.rsa.dto.goodsandpassengercaryying.request.GoodsCarryingCalculatePremiumRequest;
import com.xerago.rsa.dto.goodsandpassengercaryying.request.PassengerCarryingCalculatePremiumRequest;
import com.xerago.rsa.dto.privatecar.request.CalculatePremiumRequest;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MiblWebServiceImpl implements IMiblWebService {

	private static final SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
	private static final SimpleDateFormat sfD = new SimpleDateFormat("dd/MM/yyyy");
	private static final SimpleDateFormat sfT = new SimpleDateFormat("hh:mm:ss a");

	private static final SimpleDateFormat srcFormat = new SimpleDateFormat("MM/dd/yyyy");
	private static final SimpleDateFormat destFormat = new SimpleDateFormat("dd/MM/yyyy");

	private static final SimpleDateFormat srcFormat_1 = new SimpleDateFormat("yyyy-MM-dd");
	private static final SimpleDateFormat srcFormat_2 = new SimpleDateFormat("hh:mm:ss.sss");
	private static final SimpleDateFormat destFormat_1 = new SimpleDateFormat("hh:mm:ss");

	@Autowired
	private IMiblWebServiceDao miblWebServiceDao;

	@Autowired
	private WebServiceDataMiblProps miblProps;

	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private Environment environment;

	@Override
	public Object MIBLProposalInfo(MIBLProposalInforReq proposalInforReq) {

		String policyNo = "";
		String maanSeq = "";
		String query = "";
		String defaultParam = "";
		String ReqDate = "";
		String ReqTime = "";
		String requestTime = "";
		String insDetail = "";
		String Key = "";
		String returnValue = "";
		List webserviceF = null;
		String delimiterInput = null;
		String splitter = null;
		
		String userName = proposalInforReq.getHeaderDto().getUserName(); 
		String password = proposalInforReq.getHeaderDto().getPassword();

		try {
			delimiterInput = proposalInforReq.getMiblProposalData();
			splitter = miblProps.getSplitter();
			defaultParam = miblProps.getDelimiter();

			Date date = new Date();
			ReqDate = this.sfD.format(date);
			ReqTime = this.sfT.format(date);
			requestTime = this.sf.format(date);

			if(!commonUtil.isEmptyString(delimiterInput) && (delimiterInput.contains("MAAN0001"))) {
				maanSeq = miblWebServiceDao.generateMIBLNextSeq();
				delimiterInput = delimiterInput.replaceAll("MAAN0001", "MAAN" + maanSeq);
			}

			String Delimiter = delimiterInput + splitter + "S";
			String[] strarr = Delimiter.split(splitter);
			String[] delimitedString = new String[strarr.length - 1];

			for(int i = 0; i < strarr.length - 1; i++) {
				delimitedString[i] = strarr[i];
			}

			if(userName != null && password != null && AuthorizeUser(userName, password)) {
				if((delimitedString.length > 35) && ((delimitedString[34].equals("GCV")) || (delimitedString[34].equals("PCV")) || (delimitedString[34].equals("MIS")) || (delimitedString[34].equals("PCP")))) {
					defaultParam = environment.getProperty("mibl." + delimitedString[34]);
					String defaultParamNew = environment.getProperty("mibl." + delimitedString[34] + "_new");
					log.info("Default_Param = " + defaultParam);
					log.info("Default_Param_New = " + defaultParamNew);
					log.info("Vehicle Type= " + delimitedString[34]);

					if(((defaultParam != null) && (defaultParam.length() > 0)) || ((defaultParamNew != null) && (defaultParamNew.length() > 0))) {
						String[] def_par = defaultParam.split(splitter);
						String[] defParNew = defaultParamNew.split(splitter);

						int P_len = def_par.length;
						int pLenNew = defParNew.length;
						int V_len = delimitedString.length;
						log.info("Param Length=" + P_len + " New Param Length=" + pLenNew + " Input Length= " + V_len);

						if(((P_len != 0) && (V_len != 0) && (P_len == V_len)) || ((pLenNew != 0) && (V_len != 0) && (pLenNew == V_len))) {

							//ADO Ticket Id: 44150 - Blocking the Policy issuance based on observations identified by Audit team
							String auditErrMsg = blockPolicyIssuanceAtProposal(delimitedString, P_len, V_len, def_par, defParNew);

							if(StringUtils.isNotBlank(auditErrMsg)) {
								returnValue = auditErrMsg;
								log.info("The Return is ---->\t\t\t " + returnValue + "\n");
								query = "INSERT INTO " + miblProps.getStatusTable()
								+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
								+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

								miblWebServiceDao.isSavedObject(query);
							} else {

								Boolean ispolicyExpiryDateValid=true;
								if (StringUtils.isNotBlank(delimitedString[2])
										&& StringUtils.isNotBlank(delimitedString[34])
										&& (delimitedString[34]).equalsIgnoreCase(miblProps.getProductCode())
										&& StringUtils.isNotBlank(delimitedString[1])
										&& (delimitedString[1]).equalsIgnoreCase("S")) {
									if (!StringUtils.isNotBlank(delimitedString[349])
											|| !StringUtils.isNotBlank(delimitedString[10])) {
										ispolicyExpiryDateValid = false;
									} else {
										ispolicyExpiryDateValid = compareDates(delimitedString[349],
												delimitedString[10]);
									}

								}

								if(ispolicyExpiryDateValid) {
									//Quote Id Validation
									boolean quoteIdValStatus = true;
									if(StringUtils.isNotBlank(delimitedString[382])) {
										String quoteIdVal = "";
										String products = "";
										boolean isQuoteIdValReq = false;
										List<Tuple> tupleList = miblWebServiceDao.getQuoteApiDtls();
										if(tupleList != null && !tupleList.isEmpty()) {
											for(Tuple tuple : tupleList) {
												quoteIdVal = tuple.get(1) != null ? tuple.get(1).toString() : "";
												products = tuple.get(2) != null ? tuple.get(2).toString() : "";
											}
											if(StringUtils.isNotBlank(quoteIdVal) && StringUtils.isNotBlank(products) && StringUtils.isNotBlank(delimitedString[34])) {
												if("Y".equalsIgnoreCase(quoteIdVal)) {
													String[] arrayOfProducts = products.split("~~");
													String product = "";
													if("PCP".equalsIgnoreCase(delimitedString[34])) {
														product = "PCP";
													} else if("GCV".equalsIgnoreCase(delimitedString[34])) {
														product = "GCV";
													} else if("PCV".equalsIgnoreCase(delimitedString[34])) {
														product = "PCV";
													} else if("MIS".equalsIgnoreCase(delimitedString[34])) {
														product = "MIS";
													}
													for(int i = 0; i < arrayOfProducts.length; i++) {
														if(StringUtils.isNotBlank(arrayOfProducts[i]) && (product).equalsIgnoreCase(arrayOfProducts[i].trim())) {
															isQuoteIdValReq = true;
															break;
														}
													}
													if(isQuoteIdValReq) {
														int isQuoteIdAvailable = miblWebServiceDao.isQuoteIdAvailable(delimitedString[382]);
														if(isQuoteIdAvailable <= 0) {
															quoteIdValStatus = false;
														}
													}
												}
											} else {
												quoteIdValStatus = false;
											}
										} else {
											quoteIdValStatus = false;
										}
									}
									if(!quoteIdValStatus) {
										returnValue = "Quote Id Validation Error: Contact Insurance Company";
										log.info("The Return is ---->\t\t\t " + returnValue + "\n");
										query = "INSERT INTO " + miblProps.getStatusTable()
										+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
										+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

										miblWebServiceDao.isSavedObject(query);
									} else {

										//KYC Integration
										boolean kycStatus = true;
										String kycMiddlewareErrMsg = "";
										kycMiddlewareErrMsg = kycValidation(delimitedString);
										if(StringUtils.isNotBlank(kycMiddlewareErrMsg)) {
											kycStatus = false;
										}

										if(!kycStatus) {
											returnValue = StringUtils.isNotBlank(kycMiddlewareErrMsg) ? kycMiddlewareErrMsg : "KYC Validation Error";
											log.info("The Return is ---->\t\t\t " + returnValue + "\n");
											query = "INSERT INTO " + miblProps.getStatusTable()	+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','" + delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

											miblWebServiceDao.isSavedObject(query);
										} else {

											Map hmap = new HashMap();

											if((P_len != 0) && (V_len != 0) && (P_len == V_len)) {
												for (int i = 0; i < def_par.length; i++) {
													hmap.put(def_par[i], delimitedString[i]);
												}
											} else {
												for (int i = 0; i < defParNew.length; i++) {
													hmap.put(defParNew[i], delimitedString[i]);
												}
											}

											Map Hmap = new HashMap();

											Hmap.put("TRANSACTIONID", (String) hmap.get("TransactionID"));
											Hmap.put("STATUS", "ProposalSave");

											if((hmap.get("TransactionID") != null) && (!(hmap.get("TransactionID")).toString().contains("MAAN"))) {
												webserviceF = miblWebServiceDao.webServiceHit(Hmap);
											}

											log.info("WebserviceF=" + webserviceF);

											if((webserviceF != null) && (webserviceF.size() > 0)) {
												log.debug(webserviceF.toString());
												date = new Date();
												Hmap.put("RESPONSE_TIME", this.sf.format(date));
												boolean result = miblWebServiceDao.updateWebService(hmap, Hmap);
												if(result) {
													int webfSize = webserviceF.size() - 1;
													for(int k = 0; k < webfSize; k++) {
														returnValue = returnValue + webserviceF.get(k) + splitter;
													}
													returnValue = returnValue + webserviceF.get(webfSize);

													policyNo = webserviceF.get(0).toString();
													insDetail = "inserted";
												} else {
													returnValue = "Update Failed";

													query = "INSERT INTO " + miblProps.getStatusTable() 
													+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
													+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue
													+ "',SYSDATE,SYSDATE)";
													miblWebServiceDao.isSavedObject(query);
												}
											} else {
												query = "select TITLE from MASTER_WEB_MANDATORY_FIELDS where " + delimitedString[34] + "=1 and MONDATORY=1 and STATUS='Y' and MFR_ID='109' and TYPE_ID='1'";
												log.info("THE VALUE OF THE QUERY IS =====> " + query);
												List<String> mandatoryWebList = miblWebServiceDao.fetchBasicListQry(query, "TITLE");

												Boolean saveFlage = Boolean.valueOf(true);

												if(delimitedString.length > 3) {
													if((mandatoryWebList != null) && !mandatoryWebList.isEmpty()) {
														for(int i = 0; i < mandatoryWebList.size(); i++) {
															Key = mandatoryWebList.get(i) == null ? "" : mandatoryWebList.get(i).toString();

															if((Key == null) || (Key.length() <= 0)) {
																continue;
															}
															if((hmap.get(Key) != null) && (((String) hmap.get(Key)).length() != 0)) {
																continue;
															}
															saveFlage = Boolean.valueOf(false);
															returnValue = returnValue + "'" + Key + "', ";
														}
													} else {
														saveFlage = Boolean.valueOf(true);
													}
												}
												if(saveFlage.booleanValue()) {
													hmap.put("REQUEST_TIME", requestTime);
													String vehicleClass=hmap.get("VehicleClass").toString().trim();
													String vehicleType=hmap.get("VehicleType").toString().trim();
													String insPolicyType=hmap.get("InsPolicyType").toString().trim();
													Boolean isValidProposal=true;
													if(vehicleClass.equalsIgnoreCase("P") && vehicleType.equalsIgnoreCase("PCP")) {
														if(insPolicyType.equalsIgnoreCase("N")) {
															if(hmap.get("TPCURRENT_POLICY_TENURE") != null
																	&& !"".equals(hmap.get("TPCURRENT_POLICY_TENURE")) && hmap.get("Current_policy_Tenure") != null
																			&& !"".equals(hmap.get("Current_policy_Tenure"))
																	&& ("1".equals(hmap.get("Current_policy_Tenure")) || "3".equals(hmap.get("Current_policy_Tenure")))
																	&& "3".equals(hmap.get("TPCURRENT_POLICY_TENURE"))) {
																
															}else {
																isValidProposal=false;
															}
														}
													}
													if(isValidProposal) {

													List savelist = miblWebServiceDao.saveProposal(hmap, maanSeq);

													if((savelist != null) && (savelist.size() > 0)) {
														int savelistSize = savelist.size() - 1;
														for(int k = 0; k < savelistSize; k++) {
															returnValue = returnValue + savelist.get(k) + splitter;
														}
														returnValue = returnValue + savelist.get(savelistSize);
														policyNo = savelist.get(0).toString();
														insDetail = "inserted";
														log.info("The Return is ---->" + returnValue);
													} else {
														returnValue = "Insert Fails";
														log.info("The Return is ---->\t\t\t " + returnValue + "\n");
														query = "INSERT INTO " + miblProps.getStatusTable()
														+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
														+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue
														+ "',SYSDATE,SYSDATE)";
														miblWebServiceDao.isSavedObject(query);
													}
												}
												else {
													returnValue = "The CURRENT_POLICY_TENURE and TPCURRENT_POLICY_TENURE values are incorrect";
													log.info("The Return is ---->\t\t\t " + returnValue + "\n");
													query = "INSERT INTO " + miblProps.getStatusTable()
													+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
													+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue
													+ "',SYSDATE,SYSDATE)";
													miblWebServiceDao.isSavedObject(query);
												}
												} else {
													log.info("The Return is ---->\t\t\t Missing Values For " + returnValue + " ...!\n\n");
													query = "INSERT INTO " + miblProps.getStatusTable()
													+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
													+ delimitedString[5] + "','" + delimiterInput
													+ "','Missing Mandatory field values',SYSDATE,SYSDATE)";

													miblWebServiceDao.isSavedObject(query);
													returnValue = "Missing Values For " + returnValue + " ...!";
												}
											}
										}
									}
								} else {
									returnValue = "Requested Policy OD expiry date should be same as TP expiry date of existing policy";
									log.info("The Return is ---->\t\t\t " + returnValue + "\n");
									query = "INSERT INTO " + miblProps.getStatusTable()
									+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
									+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue
									+ "',SYSDATE,SYSDATE)";

									miblWebServiceDao.isSavedObject(query);
								}
							}
						} else {
							returnValue = "Invalid Parameter Length";
							log.info("The Return is ---->\t\t\t " + returnValue + "\n");
							query = "INSERT INTO " + miblProps.getStatusTable()
							+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
							+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue
							+ "',SYSDATE,SYSDATE)";

							miblWebServiceDao.isSavedObject(query);
						}
					} else {
						returnValue = "Invalid Parameter For Vehicle Type";
						log.info("The Return is ---->\t\t\t " + returnValue + "\n");
						query = "INSERT INTO " + miblProps.getStatusTable()
						+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
						+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

						miblWebServiceDao.isSavedObject(query);
					}
				} else {
					returnValue = "Invalid Parameter Length";
					log.info("The Return is ---->\t\t\t " + returnValue + "\n");
					query = "INSERT INTO " + miblProps.getStatusTable()
					+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
					+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

					miblWebServiceDao.isSavedObject(query);
				}
			} else {
				returnValue = "Invalid Login";
			}
		} catch(Exception ex) {
			log.error(ex.getMessage(), ex);
			returnValue = "Fail to Insert";
		}
		try {
			if(!delimiterInput.toString().contains("MAAN")) {
				MiblXMLthread miblXml = new MiblXMLthread();
				miblXml.setPolicyNo(policyNo);
				miblXml.setRequestTime(requestTime);
				miblXml.setRequestXML("<web:MIBLProposalInfo><soapHeader><password>"
						+ proposalInforReq.getHeaderDto().getPassword() + "</password><userName>"
						+ proposalInforReq.getHeaderDto().getUserName() + "</userName></soapHeader><miblProposalData>"
						+ delimiterInput + "</miblProposalData></web:MIBLProposalInfo>");
				miblXml.setResponseXML(returnValue);
				miblXml.setInsDetail(insDetail);
				miblXml.setRequestType("Policy");
				miblXml.setPolicyCommPref(miblProps.getXmlValue2());
				miblWebServiceDao.xmlThread(miblXml);
			}
		} catch(Exception e) {
			log.error(e.getMessage(), e);
		}

		log.info("Return Result ==>" + returnValue);
		return new MIBLProposalInfoResponse(returnValue);
	}

	@Override
	public Object MIBLCPAInfo(MIBLCPAInfoReq cpaInfoReq) {
		String policyNo = "";
		String maanSeq = "";
		String query = "";
		String defaultParam = "";
		String ReqDate = "";
		String ReqTime = "";
		String requestTime = "";
		String insDetail = "";
		String Key = "";
		String returnValue = "";
		List webserviceF = null;
		String DelimiterInput = "null";
		String splitter = "null";
		String userName = cpaInfoReq.getHeaderDto().getUserName(); 
		String password = cpaInfoReq.getHeaderDto().getPassword();
		try {
			Date date = new Date();
			ReqDate = this.sfD.format(date);
			ReqTime = this.sfT.format(date);
			requestTime = this.sf.format(date);

			DelimiterInput = cpaInfoReq.getMiblCPAData();
			splitter = miblProps.getSplitter();

			// LoginAuthentication auth = new LoginAuthentication();
			// boolean authenticated = auth.getAuthenticateLogin(soapHd.getUserName(),
			// soapHd.getPassword());

			if (miblProps.getStatus() == null) {
				log.info("mapAllDatas called in proposalInfo");

			}

			if ((DelimiterInput != null) && (!"".equals(DelimiterInput)) && (DelimiterInput.contains("MAAN0001"))) {
				maanSeq = miblWebServiceDao.generateMIBLNextSeq();
				DelimiterInput = DelimiterInput.replaceAll("MAAN0001", "MAAN" + maanSeq);
			}
			String Delimiter = DelimiterInput + splitter + "S";

			String[] strarr = Delimiter.split(splitter);
			String[] s = new String[strarr.length - 1];
			String[] delimitedString = new String[strarr.length - 1];
			for (int i = 0; i < strarr.length - 1; i++) {
				s[i] = strarr[i];
				delimitedString[i] = strarr[i];
			}

			// if (authenticated) {
			// ResourceBundle rs = ResourceBundle.getBundle("app_properties");
			defaultParam = miblProps.getCpa();
			log.info("defaultParam = " + defaultParam);
			if(userName != null && password != null && AuthorizeUser(userName, password)) {
			if ((defaultParam != null) && (defaultParam.length() > 0)) {
				String[] def_par = defaultParam.split(splitter);

				int P_len = def_par.length;
				int V_len = s.length;
				System.out.print("Param Length=" + P_len + " Input Length= " + V_len);

				if ((P_len != 0) && (V_len != 0) && (P_len == V_len)) {
					Map hmap = new HashMap<>();
					for (int i = 0; i < def_par.length; i++) {
						hmap.put(def_par[i], s[i]);
					}

					Map Hmap = new HashMap();

					Hmap.put("TRANSACTIONID", (String) hmap.get("TransactionID"));
					Hmap.put("STATUS", "CPASave");

					if ((hmap.get("TransactionID") != null)
							&& (!((String) hmap.get("TransactionID")).toString().contains("MAAN")))
						// webserviceF = this.mng.Web_Service_Hit(Hmap , miblProps);
						webserviceF = miblWebServiceDao.webServiceHit(Hmap);
					log.info("WebserviceF=" + webserviceF);
					if ((webserviceF != null) && (webserviceF.size() > 0)) {
						date = new Date();
						Hmap.put("RESPONSE_TIME", this.sf.format(date));
						boolean result = miblWebServiceDao.updateWebService(hmap, Hmap);
						if (result) {
							int webfSize = webserviceF.size() - 1;
							for (int k = 0; k < webfSize; k++) {
								returnValue = returnValue + webserviceF.get(k) + splitter;
							}
							returnValue = returnValue + webserviceF.get(webfSize);

							policyNo = webserviceF.get(0).toString();
							insDetail = "inserted";
						} else {
							returnValue = "Update Failed";

							query = "INSERT INTO " + miblProps.getStatusTable()
									+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('CPA Info','"
									+ s[4] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
							miblWebServiceDao.isSavedObject(query);
						}

					} else {
						hmap.put("REQUEST_TIME", requestTime);

						List savelist = miblWebServiceDao.SaveCPAProposal(hmap, maanSeq);

						if ((savelist != null) && (savelist.size() > 0)) {
							int savelistSize = savelist.size() - 1;
							for (int k = 0; k < savelistSize; k++) {
								returnValue = returnValue + savelist.get(k) + splitter;
							}
							returnValue = returnValue + savelist.get(savelistSize);
							policyNo = savelist.get(0).toString();
							insDetail = "inserted";
							log.info("The Return is ---->" + returnValue);
						} else {
							returnValue = "Insert Fails";
							log.info("The Return is ---->\t\t\t " + returnValue + "\n");
							query = "INSERT INTO " + miblProps.getStatusTable()
									+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('CPA Info','"
									+ s[4] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
							miblWebServiceDao.isSavedObject(query);
						}

					}

				} else {
					returnValue = "Invalid Parameter Length";
					log.info("The Return is ---->\t\t\t " + returnValue + "\n");
					query = "INSERT INTO " + miblProps.getStatusTable()
							+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('CPA Info','"
							+ s[4] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

					miblWebServiceDao.isSavedObject(query);
				}

			} else {
				returnValue = "Invalid Parameter For Vehicle Type";
				log.info("The Return is ---->\t\t\t " + returnValue + "\n");
				query = "INSERT INTO " + miblProps.getStatusTable()
						+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('CPA Info','"
						+ s[4] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

				miblWebServiceDao.isSavedObject(query);
			}
			}else {
				returnValue = "Invalid Login";
			}

			/*
			 * else { returnValue = "Invalid Login"; log.info("The Return is ---->\t\t\t " +
			 * returnValue + "\n"); query = "INSERT INTO " + miblProps.getStatusTable() +
			 * "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('CPA Info','"
			 * + s[4] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
			 * 
			 * miblWebServiceDao.isSavedObject(query); }
			 */

		} catch (Exception ex) {
			log.error(ex.getMessage(), ex);
			returnValue = "Fail to Insert";
		}
		try {
			if (!DelimiterInput.toString().contains("MAAN")) {
				MiblXMLthread miblXml = new MiblXMLthread();
				miblXml.setPolicyNo(policyNo);

				miblXml.setRequestTime(requestTime);
				miblXml.setRequestXML("<web:MIBLCPAInfo><soapHeader><password>"
						+ cpaInfoReq.getHeaderDto().getPassword() + "</password><userName>"
						+ cpaInfoReq.getHeaderDto().getUserName() + "</userName></soapHeader><miblCPAData>"
						+ DelimiterInput + "</miblCPAData></web:MIBLCPAInfo>");
				miblXml.setResponseXML(returnValue);
				miblXml.setInsDetail(insDetail);
				miblXml.setRequestType("CPA");
				miblXml.setPolicyCommPref(miblProps.getXmlValue2());
				miblWebServiceDao.xmlThread(miblXml);
				/*Thread xmlThread = new Thread();
				xmlThread.setDaemon(true);
				xmlThread.setName("MiblXMLinsert");
				xmlThread.start();*/
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		log.info("Return Result ==>" + returnValue);

		return new MIBLCPAInfoResponse(returnValue);
	}

	@Override
	public Object MIBLPaymentInfo(MIBLPaymentInfoReq paymentInfoReq) {
		String policyNo = "";
		String Key = "";
		String returnValue = "";
		String query = "";
		String Default_Param = "";
		String ReqDate = "";
		String ReqTime = "";
		String requestTime = "";
		String insDetail = "";
		String DelimiterInput = null;
		String splitter = null;
		List cancellationServiceList = null;
		String userName = paymentInfoReq.getHeaderDto().getUserName(); 
		String password = paymentInfoReq.getHeaderDto().getPassword();
		try {
			Date date = new Date();
			ReqDate = this.sfD.format(date);
			ReqTime = this.sfT.format(date);
			requestTime = this.sf.format(date);
			List webserviceF = null;

			DelimiterInput = paymentInfoReq.getMiblPaymentData();
			splitter = miblProps.getSplitter();

			if(miblProps.getStatus() == null) {
				log.info("mapAllDatas called in proposalInfo");
			}

			String[] s = DelimiterInput.split(splitter);

			if(userName != null && password != null && AuthorizeUser(userName, password)) {
				if((s.length == 12) || (s.length == 13)) {
					date = new Date();
					ReqTime = this.sf.format(date);
					if(s.length == 12) {
						Default_Param = miblProps.getPayment();
					} else if(s.length == 13) {
						Default_Param = miblProps.getPaymentnew();
					}
					if((Default_Param != null) && (Default_Param.length() > 0)) {
						String[] def_par = Default_Param.split(splitter);

						int P_len = def_par.length;
						int V_len = s.length;

						if((P_len != 0) && (V_len != 0) && (P_len == V_len)) {

							if(s != null && ((s.length == 13 && (s[8].toUpperCase().startsWith("EBM/HDFC") || s[8].toUpperCase().startsWith("TPR/HDFC") || s[8].toUpperCase().startsWith("EBM/ICICI")) && ("G".equalsIgnoreCase(s[12]) || "A".equalsIgnoreCase(s[12]))) || (s.length == 12 && (s[8].toUpperCase().startsWith("EBM/HDFC") || s[8].toUpperCase().startsWith("TPR/HDFC") || s[8].toUpperCase().startsWith("EBM/ICICI"))))) {
								String tempVar = s[2];
								s[2] = s[10];
								s[10] = tempVar;
							}

							//ADO Ticket Id: 44150 - Blocking the Policy issuance based on observations identified by Audit team
							String auditErrMsg = blockPolicyIssuanceAtPayment(s, def_par);

							if(StringUtils.isNotBlank(auditErrMsg)) {

								returnValue = auditErrMsg;
								query = "INSERT INTO " + miblProps.getStatusTable() + "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','" + s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
								miblWebServiceDao.isSavedObject(query);

							} else {

								Map<String,String> hmap = new HashMap<String,String>();
								for (int i = 0; i < def_par.length; i++) {
									hmap.put(def_par[i], s[i]);
								}

								policyNo = s[0];

								Map Hmap = new HashMap();

								Hmap.put("POLICY_NO", (String) hmap.get("InsPolicyNo"));
								Hmap.put("STATUS", "PaymentSave");

								webserviceF = miblWebServiceDao.webServiceHit(Hmap);

								if((webserviceF != null) && (webserviceF.size() > 0)) {
									date = new Date();

									Hmap.put("RESPONSE_TIME", this.sf.format(date));
									Hmap.put("PROCESS_TYPE", "Resent-PaymentSave");

									boolean result = miblWebServiceDao.updateWebServiceHit(Hmap);

									if(result) {
										insDetail = "inserted";
										log.info("The Return is ---->Acknowledgement : 1");
										returnValue = "1";
									} else {
										log.info("The Return is ---->Acknowledgement : 0");
										returnValue = "0";
										query = "INSERT INTO " + miblProps.getStatusTable()
										+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
										+ s[0] + "','" + DelimiterInput + "','Failed to Update',SYSDATE,SYSDATE)";

										miblWebServiceDao.isSavedObject(query);
									}
								} else {

									query = "select DB_COLUMN_NAME,EXCEL_HEADER_NAME from MASTER_WEB_FIELD_PARAM_DTLS where  MANDATORY_STATUS='Y' and Status='Y' and  TYPE_ID=2  and MFR_ID=109 order by FIELD_ID";
									log.info("THE PAYMENT VALUE OF THE QUERY IS =====> " + query);
									List lst = miblWebServiceDao.sequenceGeneratorNextVal(query);

									Boolean saveFlage = Boolean.valueOf(true);

									if((lst != null) && (lst.size() > 0)) {
										for(int i = 0; i < lst.size(); i++) {
											Map map = (Map) lst.get(i);

											Key = map.get("EXCEL_HEADER_NAME") == null ? "" : map.get("EXCEL_HEADER_NAME").toString();

											if((Key == null) || (Key.length() <= 0)) {
												continue;
											}
											if((hmap.get(Key) != null) && (((String) hmap.get(Key)).length() != 0)) {
												continue;
											}
											saveFlage = Boolean.valueOf(false);
											returnValue = returnValue + "'" + Key + "', ";
										}

									} else {
										saveFlage = Boolean.valueOf(true);
									}
									if(saveFlage.booleanValue()) {
										Map<String, String> cancellationHMap = new HashMap<>();
										cancellationHMap.put("POLICY_NO",hmap.get("InsPolicyNo"));
										cancellationHMap.put("STATUS", "ProposalCancel");
										cancellationServiceList = miblWebServiceDao.webServiceHit(cancellationHMap);
										if(cancellationServiceList != null && !cancellationServiceList.isEmpty() ) {
											returnValue = "Cancellation was done, Unable to do payment!";
											query = "INSERT INTO " + miblProps.getStatusTable()
											+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
											+ s[0] + "','" + DelimiterInput + "','Cancellation was done!',SYSDATE,SYSDATE)";
											miblWebServiceDao.isSavedObject(query);
										} else {
											hmap.put("REQUEST_DATE", ReqDate);
											hmap.put("REQUEST_TIME", requestTime);

											int save = miblWebServiceDao.savePaymetDetail(hmap);

											if(save > 0) {
												insDetail = "inserted";
												returnValue = "1";
												log.info("The Return is ---->Acknowledgement : 1");
											} else {
												returnValue = "0";
												log.info("The Return is ---->Acknowledgement : 0");
												query = "INSERT INTO " + miblProps.getStatusTable()
												+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
												+ s[0] + "','" + DelimiterInput + "','Failed to Insert',SYSDATE,SYSDATE)";

												miblWebServiceDao.isSavedObject(query);
											}
										}
									} else {
										returnValue = "Missing Values For " + returnValue + " ...!";

										query = "INSERT INTO " + miblProps.getStatusTable()
										+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
										+ s[0] + "','" + DelimiterInput
										+ "','Missing Mandatory values',SYSDATE,SYSDATE)";

										miblWebServiceDao.isSavedObject(query);
									}
								}
							}
						} else {
							returnValue = "Invalid Parameter Length";
							query = "INSERT INTO " + miblProps.getStatusTable() + "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','" + s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
							miblWebServiceDao.isSavedObject(query);
						}
					} else {
						returnValue = "Invalid Parameter For Vehicle Type";
						query = "INSERT INTO " + miblProps.getStatusTable()
						+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
						+ s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
						miblWebServiceDao.isSavedObject(query);
					}
				} else {
					returnValue = "Invalid Parameter Length";
					query = "INSERT INTO " + miblProps.getStatusTable()
					+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
					+ s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
					miblWebServiceDao.isSavedObject(query);
				}
			} else {
				returnValue = "Invalid Login";
			}
		} catch (Exception ex) {
			log.error(ex.getMessage(), ex);
		}
		try {
			Date date1 = new Date();
			String respTime = this.sf.format(date1);
			MiblXMLthread miblXml = new MiblXMLthread();
			miblXml.setPolicyNo(policyNo);
			miblXml.setRequestDate(ReqDate);
			miblXml.setRequestTime(ReqTime);
			miblXml.setRequestXML("<web:MIBLPaymentInfo><soapHeader><password>"
					+ paymentInfoReq.getHeaderDto().getPassword() + "</password><userName>"
					+ paymentInfoReq.getHeaderDto().getUserName() + "</userName></soapHeader><miblPaymentData>"
					+ DelimiterInput + "</miblPaymentData></web:MIBLPaymentInfo>");
			miblXml.setResponseXML(returnValue);
			miblXml.setInsDetail(insDetail);
			miblXml.setResponseTime(respTime);
			miblXml.setRequestType("Payment");
			miblWebServiceDao.xmlThread(miblXml);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		log.info("The Return is ---->" + returnValue);
		return new MIBLPaymentInfoResponse(returnValue);
	}
	
	@Override
	public Object MIBLCancellationInfo(MIBLCancellationInfoReq miblCancellationInfoReq) {
		String policyNo="";
		boolean CancelF = false;
		String insDetail="";
		String pdfStatus= "";
		String reqDate="";
		String reqTime="";
		String defaultParam = "";
		List serviceList = null;
		String returnValue = "";
		String query="";
		String key = "";
		Date date = null;
		List paymentServiceList = null;
		String userName = miblCancellationInfoReq.getHeaderDto().getUserName(); 
		String password = miblCancellationInfoReq.getHeaderDto().getPassword();
		
		if(userName != null && password != null && AuthorizeUser(userName, password)) {		
			try {
				date = new Date();
				reqDate = sfD.format(date);
				reqTime = sfT.format(date);
				
				String[] delimiterLength = miblCancellationInfoReq.getMiblCancellationData().split("~~");
					if (delimiterLength.length == 10) {
						defaultParam = miblProps.getCancel();
						if (defaultParam != null && defaultParam.length() > 0) {
							String[] defpar = defaultParam.split("~~");
							int plen = defpar.length;
							int vlen = delimiterLength.length;
							if (plen != 0 && vlen != 0 && plen == vlen) {
								Map<String, String> hmap = new HashMap<>();

								for (int i = 0; i < defpar.length; ++i) {
									hmap.put(defpar[i], delimiterLength[i]);
								}

								policyNo = delimiterLength[0];
								Map<String, String> hMap = new HashMap<>();
								hMap.put("POLICY_NO",  hmap.get("InsPolicyNo"));
								hMap.put("STATUS", "ProposalCancel");
								serviceList = miblWebServiceDao.webServiceHit(hMap);
								if (serviceList != null && !serviceList.isEmpty() ) {
									date = new Date();
									hMap.put("RESPONSE_TIME", sf.format(date));
									boolean result = miblWebServiceDao.updateWebService(hmap, hMap);
									if (result) {
										insDetail = "INSERTED";
										pdfStatus = "Y";
										log.info("The Return is ---->Acknowledgement : 1");
										for (int k = 0; k < serviceList.size(); ++k) {
											if (k == serviceList.size() - 1) {
												returnValue = returnValue + serviceList.get(k);
											} else {
												returnValue = returnValue + serviceList.get(k) + "~~";
											}
										}
										log.info("The Return is ---->" + returnValue);
									} else {
										log.info("The Return is ---->Acknowledgement : 0");
										log.info("The Return is ---->\t\t\t Cancel Fails...!\n");
										query = "INSERT INTO " + miblProps.getStatusTable()
												+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
												+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "','Cancel Fails to update',SYSDATE,SYSDATE)";

										miblWebServiceDao.isSavedObject(query);
										returnValue="Cancel Fails...!";
									}								
								}else {
									Object[] obj = new Object[]{hmap.get("InsPolicyNo")};
									query = "select RESPONSE_TIME from OEM_MIBL_INS where POLICYNO='"+obj[0].toString()+"'";
									List<String> lst2 = miblWebServiceDao.fetchBasicListQry(query,"RESPONSE_TIME");
									if (lst2 != null && !lst2.isEmpty()) {
										CancelF = true;
										String res_time=lst2.get(0);
										obj = new Object[]{res_time == null ? "" : res_time.toString(),hmap.get("InsPolicyNo")};	
										insDetail = "INSERTED";
										pdfStatus = "Y";
									}else {
										CancelF = false;
										obj = new Object[]{"", hmap.get("InsPolicyNo")};
									}
									if (!CancelF) {
										log.info("The Return is ---->\t\t\t Policy Number Not Exist To Cancel...!\n\n");
										query = "INSERT INTO " + miblProps.getStatusTable()
										+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
										+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "','Policy Number Not Exist To Cancel',SYSDATE,SYSDATE)";
										miblWebServiceDao.isSavedObject(query);										
										returnValue="Policy Number Not Exist To Cancel...!";
									}else {
										System.out.println("PN is "+obj[1].toString());
										query = "Select decode(count(*),0,'N','Y') status from OEM_MIBL_INS where to_char(to_date(RESPONSE_TIME,'DD/MM/YYYY HH12:MI:SS PM')) = to_char(to_date('"+sf.format(date)+"','DD/MM/YYYY HH12:MI:SS PM')) and policyno='"+obj[1].toString()+"'";										
										System.out.println("query is "+query);
										List<String> lst1= miblWebServiceDao.fetchBasicListQry(query,"status");
										if (lst1 != null && !lst1.isEmpty()) {
											String status=lst1.get(0);
											System.out.println("status is "+status);
											CancelF = true;
											if (status == null || !status.equals("Y")) {
												log.info("The Return is ---->\t\t\t Policy Number Not Same Date To Cancel...!\n\n");
												CancelF = false;
												returnValue="Policy Number Not in Same Date To Cancel...!";
												query = "INSERT INTO " + miblProps.getStatusTable()
												+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
												+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "','Policy Number Not in Same Date To Cancel',SYSDATE,SYSDATE)";
												miblWebServiceDao.isSavedObject(query);
											}
										} else {
											CancelF = false;
										}
										if (CancelF) {
											query = "select DB_COLUMN_NAME from MASTER_WEB_FIELD_PARAM_DTLS where  MANDATORY_STATUS='Y' and Status='Y' and  TYPE_ID=3  and MFR_ID=109 order by FIELD_ID";
											log.info("THE PAYMENT VALUE OF THE QUERY IS =====> " + query);
											List<String> lst = miblWebServiceDao.fetchBasicListQry(query,"DB_COLUMN_NAME");
											log.info("THE VALUE OF THE QUERY IS =====> " + query);
											Boolean saveFlage = true;
											if (lst != null && !lst.isEmpty()) {
												for (String qryStr : lst) {
													key =qryStr== null ? "" : qryStr;
													if (key != null && key.length() > 0 && (hmap.get(key) == null|| ( hmap.get(key)).length() == 0)) {
														saveFlage = false;
														returnValue = returnValue + "'" + key + "', ";
													}
												}
											} else {
												saveFlage = true;
											}
											if (!saveFlage) {
												log.info("The Return is ---->\t\t\t Missing Values For " + returnValue + " ...!\n\n");
												query = "INSERT INTO " + miblProps.getStatusTable()
												+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
												+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "','Missing Mandatory field values',SYSDATE,SYSDATE)";
												miblWebServiceDao.isSavedObject(query);																						
												returnValue="Missing Values For " + returnValue + " ...!";
											}else {
												Map<String, String> paymentHMap = new HashMap<>();
												paymentHMap.put("POLICY_NO",hmap.get("InsPolicyNo"));
												paymentHMap.put("STATUS", "PaymentSave");
												paymentServiceList = miblWebServiceDao.webServiceHit(paymentHMap);
												if (paymentServiceList != null && !paymentServiceList.isEmpty() ) {
													query = "INSERT INTO " + miblProps.getStatusTable()
													+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
													+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "','Payment was done',SYSDATE,SYSDATE)";
													miblWebServiceDao.isSavedObject(query);
													returnValue = "Payment was done, Unable to cancel!";
												}else {
													hmap.put("REQUEST_DATE", reqDate);
													hmap.put("REQUEST_TIME", reqTime);
													List savelist = miblWebServiceDao.CancelPolicy(hmap);
													if (savelist != null && savelist.size() > 0) {
														for (int k = 0; k < savelist.size(); ++k) {
															if (k == savelist.size() - 1) {
																returnValue = returnValue + savelist.get(k);
															} else {
																returnValue = returnValue + savelist.get(k) + "~~";
															}
														}
														log.info("The Return is ---->" + returnValue);
													}else {
														log.info("The Return is ---->\t\t\t Cancel Fails...!\n");
														returnValue="Cancel Fails...!";
														query = "INSERT INTO " + miblProps.getStatusTable()
														+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
														+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "',"+returnValue+",SYSDATE,SYSDATE)";
														miblWebServiceDao.isSavedObject(query);														
													}
												}
											}
										}
									}
								}
							}
						}else {
							returnValue = "Invalide Parameter For Vehicle Type ...!";
							query = "INSERT INTO " + miblProps.getStatusTable()
							+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
							+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "',"+returnValue+",SYSDATE,SYSDATE)";
							miblWebServiceDao.isSavedObject(query);
						}
						
					}else {
						returnValue = "Invalide Parameter Length";
						query = "INSERT INTO " + miblProps.getStatusTable()
						+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
						+ policyNo + "','" + miblCancellationInfoReq.getMiblCancellationData() + "',"+returnValue+",SYSDATE,SYSDATE)";
						miblWebServiceDao.isSavedObject(query);	
					}
			}catch (Exception e) {
				log.error(e.getMessage(), e);
			}	
			
		}else {
			returnValue = "Invalid Login";
		}
		try {
			if (!miblCancellationInfoReq.getMiblCancellationData().contains("MAAN")) {
				MiblXMLthread miblXml = new MiblXMLthread();
				miblXml.setPolicyNo(policyNo);
				miblXml.setRequestDate(reqDate);
				miblXml.setRequestTime(reqTime);
				miblXml.setResponseTime(sf.format(date));
				miblXml.setRequestXML("<web:MIBLCancellationInfo><web:soapHd><web:password>" + miblCancellationInfoReq.getHeaderDto().getPassword()
						+ "</web:password><web:userName>" + miblCancellationInfoReq.getHeaderDto().getUserName()
						+ "</web:userName></web:soapHd><web:DelimiterInput>" + miblCancellationInfoReq.getMiblCancellationData()
						+ "</web:DelimiterInput></web:MIBLCancellationInfo>");
				miblXml.setResponseXML("<MIBLCancellationInfoReturn>" + returnValue + "</MIBLCancellationInfoReturn>");
				miblXml.setInsDetail(insDetail);
				miblXml.setRequestType("Cancellation");
				miblWebServiceDao.xmlThread(miblXml);				
			}
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}		
		System.out.println("value of return"+returnValue);
		return new MIBLCancellationInfoResponse(returnValue);
	}

	/*
	 * public String MIBLCancellationInfo(SoapHeaderDto soapHd, String
	 * DelimiterInput) { boolean CancelF = false; String Key = ""; String
	 * returnValue = ""; String query = ""; String Default_Param = ""; String
	 * ReqDate = ""; String ReqTime = ""; String requestTime = ""; String insDetail
	 * = ""; String policyNo = ""; try { List webserviceF = null;
	 * 
	 * Date date = new Date(); ReqDate = this.sfD.format(date); ReqTime =
	 * this.sfT.format(date); requestTime = this.sf.format(date);
	 * 
	 * LoginAuthentication auth = new LoginAuthentication(); boolean authenticated =
	 * auth.getAuthenticateLogin(soapHd.getUserName(), soapHd.getPassword());
	 * String[] s = DelimiterInput.split(SPLITTER); String str1; if (authenticated)
	 * { if (s.length == 10) { ResourceBundle rs =
	 * ResourceBundle.getBundle("app_properties"); date = new Date(); ReqTime =
	 * this.sf.format(date);
	 * 
	 * Default_Param = rs.getString("CANCEL");
	 * 
	 * if ((Default_Param != null) && (Default_Param.length() > 0)) { String[]
	 * def_par = Default_Param.split(SPLITTER);
	 * 
	 * int P_len = def_par.length; int V_len = s.length;
	 * 
	 * if ((P_len != 0) && (V_len != 0) && (P_len == V_len)) { Map hmap = new
	 * HashMap(); for (int i = 0; i < def_par.length; i++) { hmap.put(def_par[i],
	 * s[i]); }
	 * 
	 * Map Hmap = new HashMap(); policyNo = (String)hmap.get("InsPolicyNo");
	 * Hmap.put("POLICY_NO", (String)hmap.get("InsPolicyNo")); Hmap.put("STATUS",
	 * "ProposalCancel");
	 * 
	 * webserviceF = this.mng.Web_Service_Hit(Hmap, allDataMap);
	 * 
	 * if ((webserviceF != null) && (webserviceF.size() > 0)) { date = new Date();
	 * Hmap.put("RESPONSE_TIME", this.sf.format(date));
	 * 
	 * boolean result = this.mng.Update_Web_Service(hmap, Hmap, allDataMap); if
	 * (result) { for (int k = 0; k < webserviceF.size(); k++) { if (k ==
	 * webserviceF.size() - 1) { returnValue = returnValue + webserviceF.get(k); }
	 * else { returnValue = returnValue + webserviceF.get(k) + SPLITTER; } }
	 * log.info("The Return is ---->" + returnValue); str1 = returnValue; Date
	 * date1; String respTime; MiblXMLthread miblXml; Thread xmlThread; return str1;
	 * }
	 * 
	 * log.info("The Return is ---->\t\t\t Cancel Fails...!\n"); returnValue =
	 * "Cancel Fails...!"; query = "INSERT INTO " + allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput + "','Cancel Fails',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * Object[] obj = new Object[1]; obj[0] = hmap.get("InsPolicyNo");
	 * 
	 * query = "select * from " + allDataMap.get("servicetable").toString() +
	 * "  where POLICYNO=?";
	 * 
	 * List lst = this.mytemplate.queryForList(query, obj);
	 * 
	 * if ((lst != null) && (lst.size() > 0)) CancelF = true; else { CancelF =
	 * false; } if (CancelF) { obj = new Object[1]; obj[0] =
	 * hmap.get("InsPolicyNo");
	 * 
	 * query = "select * from " + allDataMap.get("servicetable").toString() +
	 * "  where POLICYNO=?";
	 * 
	 * List lst2 = this.mytemplate.queryForList(query, obj); if ((lst2 != null) &&
	 * (lst2.size() > 0)) { Map map = (Map)lst2.get(0);
	 * 
	 * obj = new Object[2]; obj[0] = (map.get("RESPONSE_TIME") == null ? "" :
	 * map.get("RESPONSE_TIME").toString()); obj[1] = hmap.get("InsPolicyNo"); }
	 * else { obj = new Object[2]; obj[0] = ""; obj[1] = hmap.get("InsPolicyNo"); }
	 * 
	 * query = "Select decode(count(*),0,'N','Y') status from " +
	 * allDataMap.get("servicetable").toString() +
	 * "  where to_date(?,'DD/MM/YYYY HH12:MI:SS PM') " +
	 * " between to_date(RESPONSE_TIME,'DD/MM/YYYY HH12:MI:SS PM') " +
	 * " and to_date(Substr(RESPONSE_TIME,1,10)|| ' 11:59:59 PM','DD/MM/YYYY HH12:MI:SS pm') "
	 * + " and POLICYNO=?";
	 * 
	 * List lst1 = this.mytemplate.queryForList(query, obj);
	 * 
	 * if ((lst1 != null) && (lst1.size() > 0)) { Map map = (Map)lst1.get(0);
	 * 
	 * if ((map.get("STATUS") != null) && (map.get("STATUS").equals("Y"))) { CancelF
	 * = true; } else { log.
	 * info("The Return is ---->\t\t\t Policy Number Not Same Date To Cancel...!\n\n"
	 * ); returnValue = "Policy Number Not in Same Date To Cancel...!"; CancelF =
	 * false; str1 = returnValue; Date date1; String respTime; MiblXMLthread
	 * miblXml; Thread xmlThread; return str1; } } else { CancelF = false; } if
	 * (CancelF) { query =
	 * "select DB_COLUMN_NAME from TMAS_WEB_FIELD_PARAM where  MANDATORY_STATUS='Y' and Status='Y' and  TYPE_ID=3 and MFR_ID=109 order by FIELD_ID"
	 * ; log.info("THE VALUE OF THE QUERY IS =====> " + query); lst =
	 * this.mytemplate.queryForList(query);
	 * 
	 * Boolean saveFlage = Boolean.valueOf(true);
	 * 
	 * if ((lst != null) && (lst.size() > 0)) { for (int i = 0; i < lst.size(); i++)
	 * { Map map = (Map)lst.get(i);
	 * 
	 * Key = map.get("TITLE") == null ? "" : map.get("TITLE").toString();
	 * 
	 * if ((Key == null) || (Key.length() <= 0)) continue; if ((hmap.get(Key) !=
	 * null) && (((String)hmap.get(Key)).length() != 0)) continue; saveFlage =
	 * Boolean.valueOf(false); returnValue = returnValue + "'" + Key + "', "; }
	 * 
	 * } else { saveFlage = Boolean.valueOf(true); } if (saveFlage.booleanValue()) {
	 * date = new Date();
	 * 
	 * ReqDate = this.sfD.format(date); ReqTime = this.sfT.format(date);
	 * 
	 * hmap.put("REQUEST_DATE", ReqDate); hmap.put("REQUEST_TIME", ReqTime);
	 * 
	 * List savelist = this.mng.CancelPolicy(hmap, allDataMap);
	 * 
	 * if ((savelist != null) && (savelist.size() > 0)) { for (int k = 0; k <
	 * savelist.size(); k++) { if (k == savelist.size() - 1) { returnValue =
	 * returnValue + savelist.get(k); } else { returnValue = returnValue +
	 * savelist.get(k) + SPLITTER; } } log.info("The Return is ---->" +
	 * returnValue); str1 = returnValue; Date date1; String respTime; MiblXMLthread
	 * miblXml; Thread xmlThread; return str1; }
	 * 
	 * log.info("The Return is ---->\t\t\t Cancel Fails...!\n"); returnValue =
	 * "Cancel Fails...!"; query = "INSERT INTO " + allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput + "','Cancel Fails',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * log.info("The Return is ---->\t\t\t Missing Values For " + returnValue +
	 * " ...!\n\n"); returnValue = "Missing Values For " + returnValue + " ...!";
	 * query = "INSERT INTO " + allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput +
	 * "','Missing Mandatory field values',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * } else { log.
	 * info("The Return is ---->\t\t\t Policy Number Not Exist To Cancel...!\n\n");
	 * returnValue = "Policy Number Not Exist To Cancel...!"; query = "INSERT INTO "
	 * + allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput +
	 * "','Policy Number Not Exist To Cancel',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; } } } else {
	 * log.
	 * info("The Return is ---->\t\t\t Invalide Parameter For Vehicle Type ...!\n");
	 * returnValue = "Invalide Parameter For Vehicle Type ...!"; query =
	 * "INSERT INTO " + allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput +
	 * "','Invalide Parameter For Vehicle Type',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * } else {
	 * log.info("The Return is ---->\t\t\t Invalide Parameter Length ...!\n");
	 * returnValue = "Invalide Parameter Length ...!"; query = "INSERT INTO " +
	 * allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput +
	 * "','Invalide Parameter Length',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * } else { log.info("The Return is ---->\t\t\t Invalid Login ...!\n");
	 * returnValue = "Invalid Login ...!"; query = "INSERT INTO " +
	 * allDataMap.get("statustable") +
	 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Cancellation Info','"
	 * + s[0] + "','" + DelimiterInput + "','Invalid Login',SYSDATE,SYSDATE)";
	 * 
	 * this.mytemplate.update(query); str1 = returnValue; Date date1; String
	 * respTime; MiblXMLthread miblXml; Thread xmlThread; return str1; }
	 * 
	 * } catch (Exception ex) { ex.printStackTrace(); } finally { try { Date date1 =
	 * new Date(); String respTime = this.sf.format(date1); MiblXMLthread miblXml =
	 * new MiblXMLthread(); miblXml.setPolicyNo(policyNo);
	 * miblXml.setRequestDate(ReqDate); miblXml.setRequestTime(requestTime);
	 * miblXml.setRequestXML("<web:MIBLCancellationInfo><soapHeader><password>" +
	 * soapHd.getPassword() + "</password><userName>" + soapHd.getUserName() +
	 * "</userName></soapHeader><miblCancellationData>" + DelimiterInput +
	 * "</miblCancellationData></web:MIBLCancellationInfo>");
	 * miblXml.setResponseXML(returnValue); miblXml.setInsDetail(insDetail);
	 * miblXml.setResponseTime(respTime); miblXml.setRequestType("Cancel"); Thread
	 * xmlThread = new Thread(miblXml); xmlThread.setDaemon(true);
	 * xmlThread.setName("MiblXMLCancelinsert"); xmlThread.start(); } catch
	 * (Exception e) { log.error(e); e.printStackTrace(); } } try { Date date1 = new
	 * Date(); String respTime = this.sf.format(date1); MiblXMLthread miblXml = new
	 * MiblXMLthread(); miblXml.setPolicyNo(policyNo);
	 * miblXml.setRequestDate(ReqDate); miblXml.setRequestTime(requestTime);
	 * miblXml.setRequestXML("<web:MIBLCancellationInfo><soapHeader><password>" +
	 * soapHd.getPassword() + "</password><userName>" + soapHd.getUserName() +
	 * "</userName></soapHeader><miblCancellationData>" + DelimiterInput +
	 * "</miblCancellationData></web:MIBLCancellationInfo>");
	 * miblXml.setResponseXML(returnValue); miblXml.setInsDetail(insDetail);
	 * miblXml.setResponseTime(respTime); miblXml.setRequestType("Cancel"); Thread
	 * xmlThread = new Thread(miblXml); xmlThread.setDaemon(true);
	 * xmlThread.setName("MiblXMLCancelinsert"); xmlThread.start(); } catch
	 * (Exception e) { log.error(e); e.printStackTrace(); }
	 * 
	 * return "Fail To Cancel"; }
	 */

	@PostConstruct
	public void postConstructIntializer() {
		log.info("dataMiblProps:: " + miblProps);
		miblProps.setSplitter(miblProps.getDelimiter());
	}
	
	public boolean AuthorizeUser(String userName, String password) {
		if(userName.equals(miblProps.getUserName()) && password.equals(miblProps.getPassword())) {
			return true;
		}else {return false;}
					
	}

	private GetKycStatusDetailsResponse getKycStatus(String transactionId, String visOfKycReqNo, int mfrId, String proposerType, String firstName, String middleName, String lastName, String corporateName) {
		GetKycStatusDetailsResponse response = new GetKycStatusDetailsResponse();
		String jsonRequest = null;
		String jsonResponse = null;
		LocalDateTime requestTime = LocalDateTime.now();
		LocalDateTime responseTime = null;
		String customerName = "";
		boolean saveMIBLKycLog = true;
		try {
			ObjectMapper mapper = new ObjectMapper();
			RestTemplate restTemplate = new RestTemplate();
			String kycStatusURL = miblProps.getKycStatusUrl();

			GetKycStatusDetailsRequest getKycStatusDetailsRequest = new GetKycStatusDetailsRequest();
			getKycStatusDetailsRequest.setUniqueId(StringUtils.isNotBlank(visOfKycReqNo) ? visOfKycReqNo : "");
			getKycStatusDetailsRequest.setCustomerName(customerName);
			jsonRequest = mapper.writeValueAsString(getKycStatusDetailsRequest);

			if(StringUtils.isBlank(visOfKycReqNo)) {
				response.setErrMsg("KYC Validation Error: VISoF_KYC_Req_No is Mandatory");
				jsonResponse = "KYC Validation Error: VISoF_KYC_Req_No is Mandatory";
				saveMIBLKycLog = false;
				return response;
			}
			if("Individual".equalsIgnoreCase(proposerType)) {
				if(StringUtils.isBlank(firstName)) {
					response.setErrMsg("KYC Validation Error: First Name is Mandatory");
					jsonResponse = "KYC Validation Error: First Name is Mandatory";
					saveMIBLKycLog = false;
					return response;
				}
			}

			if("Corporate".equalsIgnoreCase(proposerType)) {
				customerName = null;
			} else {
				if(StringUtils.isNotBlank(firstName)) {
					customerName += firstName.trim();
				}
				if(StringUtils.isNotBlank(middleName)) {
					if(customerName.length() > 0) {
						customerName += " " + middleName.trim();
					}
				}
				if(StringUtils.isNotBlank(lastName)) {
					if(customerName.length() > 0) {
						customerName += " " + lastName.trim();
					}
				}
			}

			getKycStatusDetailsRequest.setCustomerName(customerName);
			jsonRequest = mapper.writeValueAsString(getKycStatusDetailsRequest);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(jsonRequest, headers);

			requestTime = LocalDateTime.now();

			ResponseEntity<GetKycStatusDetailsResponse> kycStatusDtlsResponse = restTemplate.exchange(kycStatusURL, HttpMethod.POST, entity, GetKycStatusDetailsResponse.class);

			responseTime = LocalDateTime.now();

			if(kycStatusDtlsResponse != null && kycStatusDtlsResponse.getStatusCode() != null && kycStatusDtlsResponse.getStatusCode().value() == 200 && kycStatusDtlsResponse.getBody() != null) {
				jsonResponse =  mapper.writeValueAsString(kycStatusDtlsResponse.getBody());
				if(StringUtils.isNotBlank(kycStatusDtlsResponse.getBody().getApplicationStatus()) && "Success".equalsIgnoreCase(kycStatusDtlsResponse.getBody().getApplicationStatus())) {
					return kycStatusDtlsResponse.getBody();
				} else if(StringUtils.isNotBlank(kycStatusDtlsResponse.getBody().getApplicationStatus()) && !"Success".equalsIgnoreCase(kycStatusDtlsResponse.getBody().getApplicationStatus())) {
					response = kycStatusDtlsResponse.getBody();
					response.setErrMsg("KYC Validation Error: " + kycStatusDtlsResponse.getBody().getErrMessage());
					return response;
				} else {
					response.setErrMsg("KYC Validation Error: Failed to perform KYC Validation");
					jsonResponse = "KYC Validation Error: Failed to perform KYC Validation";
					return response;
				}
			} else {
				response.setErrMsg("KYC Validation Error: Failed to perform KYC Validation");
				jsonResponse = "KYC Validation Error: Failed to fetch the KYC Status from the KYC Middleware Services";
				return response;
			}
		} catch(Exception e) {
			log.error("KYC Validation Error: Exception occurred while fetching the KYC Status ==> " + e.getMessage(), e);
			jsonResponse = "KYC Validation Error: Exception occurred while fetching the KYC Status from the KYC Middleware Services";
			response.setErrMsg("KYC Validation Error: Exception occurred while performing KYC validation");
			return response;
		} finally {
			if(saveMIBLKycLog) {
				MiblKycMiddlewareLogDetails miblKycMiddlewareLogDetails = new MiblKycMiddlewareLogDetails();

				miblKycMiddlewareLogDetails.setTransactionId(transactionId);
				miblKycMiddlewareLogDetails.setVisOfKycReqNo(visOfKycReqNo);
				miblKycMiddlewareLogDetails.setCustomerType(proposerType);
				miblKycMiddlewareLogDetails.setCustomerName(customerName);
				miblKycMiddlewareLogDetails.setRequestJson(jsonRequest != null ? jsonRequest.getBytes() : null);
				miblKycMiddlewareLogDetails.setResponseJson(jsonResponse != null ? jsonResponse.getBytes(): null);
				miblKycMiddlewareLogDetails.setRequestTime(requestTime);
				miblKycMiddlewareLogDetails.setResponseTime(responseTime != null ? responseTime : LocalDateTime.now());
				miblKycMiddlewareLogDetails.setErrorMessage(response.getErrMsg());
				if(StringUtils.isNotBlank(response.getErrMsg())) {
					miblKycMiddlewareLogDetails.setStatus("Failure");
				} else {
					miblKycMiddlewareLogDetails.setStatus("Success");
				}

				miblWebServiceDao.saveMiblKycMiddlewareLogDetails(miblKycMiddlewareLogDetails);
			}
		}
	}

	/*private OemMiblOvdIntegrationDtls getKycStatusDtls(String transactionId, String visOfKycReqNo) {
		OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls = new OemMiblOvdIntegrationDtls();
		String jsonRequest = null;
		String jsonResponse = null;
		LocalDateTime requestTime = LocalDateTime.now();
		LocalDateTime responseTime = null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			RestTemplate restTemplate = new RestTemplate();
			String kycStatusDtlsUrl = miblProps.getKycStatusDtlsUrl();

			GetKycStatusDetailsRequest getKycStatusDetailsRequest = new GetKycStatusDetailsRequest();
			getKycStatusDetailsRequest.setMibl_unique_id(visOfKycReqNo);

			jsonRequest = mapper.writeValueAsString(getKycStatusDetailsRequest);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(jsonRequest, headers);

			requestTime = LocalDateTime.now();

			ResponseEntity<Object> kycStatusDtlsResponse = restTemplate.exchange(kycStatusDtlsUrl, HttpMethod.POST, entity, Object.class);

			responseTime = LocalDateTime.now();

			if(kycStatusDtlsResponse != null && kycStatusDtlsResponse.getStatusCode() != null && kycStatusDtlsResponse.getStatusCode().value() == 200 && kycStatusDtlsResponse.getBody() != null) {
				jsonResponse = mapper.writeValueAsString(kycStatusDtlsResponse.getBody());
				JSONObject jsonObject = new JSONObject(jsonResponse.toString());
				boolean success = jsonObject.getBoolean("success");
				if(success) {
					oemMiblOvdIntegrationDtls.setRemarks("Success");
				} else {
					oemMiblOvdIntegrationDtls.setRemarks("KYC Validation Error: KYC is not verified");
				}
			} else {
				jsonResponse = "KYC Validation Error: Failed to fetch the KYC Status Dtls from the KYC Middleware Services";
				oemMiblOvdIntegrationDtls.setRemarks("KYC Validation Error: Failed to perform KYC Validation");
			}
		} catch(Exception e) {
			log.error("Exception occurred while fetching the KYC Status Dtls ==> " + e.getMessage(), e);
			jsonResponse = "KYC Validation Error: Exception occurred while fetching the KYC Status Dtls from the KYC Middleware Services";
			oemMiblOvdIntegrationDtls.setRemarks("KYC Validation Error: Exception occurred while performing KYC validation");
		} finally {
			oemMiblOvdIntegrationDtls.setTransactionId(transactionId);
			oemMiblOvdIntegrationDtls.setRequestJson(jsonRequest != null ? jsonRequest.getBytes() : null);
			oemMiblOvdIntegrationDtls.setResponseJson(jsonResponse != null ? jsonResponse.getBytes(): null);
			oemMiblOvdIntegrationDtls.setRequestTime(requestTime);
			oemMiblOvdIntegrationDtls.setResponseTime(responseTime != null ? responseTime : LocalDateTime.now());
			oemMiblOvdIntegrationDtls.setVisOfKycReqNo(visOfKycReqNo);

			miblWebServiceDao.saveMiblOvdIntegrationLogDetails(oemMiblOvdIntegrationDtls);
		}
		return oemMiblOvdIntegrationDtls;
	}*/

	@Override
	public MIBLQuoteResponseDto generateQuote(MIBLQuoteRequestDto quoteRequest) {
		MIBLQuoteResponseDto quoteResponse = null;
		MIBLQuoteDto miblQuoteDto = new MIBLQuoteDto();
		String validationMsg = "";
		String quoteApiValErr = "";
		try {
			log.info("----- START Process of Quote Generation -----");

			miblQuoteDto.setMiblMiddlewareRequestTime(LocalDateTime.now());
			miblQuoteDto.setMiblQuoteRequest(quoteRequest);
			
			//Prepare the Entities to save the Quote Request and Response Details in the tables namely, "OEM_MIBL_QUOTE_DTLS", "OEM_MIBL_QUOTE_REQ_ADDONS_DTL", "OEM_MIBL_QUOTE_REQ_IDV_DTLS", "OEM_MIBL_QUOTE_RES_ODPREM_DTLS", and, "OEM_MIBL_QUOTE_RES_ADDONPREM"
			miblQuoteDto = prepareMiblQuoteDetails(miblQuoteDto, "Request");

			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}
			
			//Quote API Validations
			quoteApiValErr = quoteApiValidation(quoteRequest);
			if(StringUtils.isNotBlank(quoteApiValErr)) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(quoteApiValErr);
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			//Mandatory Fields and other Miscellaneous Validations
			validationMsg = mandatoryFieldsAndOtherMiscValidations(quoteRequest);
			if(StringUtils.isNotBlank(validationMsg)) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(validationMsg);
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			/*Transformation Layer (MIBL to D2C and from D2C to MIBL)*/

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {

				//D2C Request Model for Calculate Premium
				CalculatePremiumRequest calculatePremiumRequest = new CalculatePremiumRequest();
				com.xerago.rsa.dto.privatecar.request.VehicleDetails vehicleDetails = new com.xerago.rsa.dto.privatecar.request.VehicleDetails();
				calculatePremiumRequest.setVehicleDetails(vehicleDetails);
				com.xerago.rsa.dto.privatecar.request.ProposerDetails proposerDetails = new com.xerago.rsa.dto.privatecar.request.ProposerDetails();
				calculatePremiumRequest.setProposerDetails(proposerDetails);

				//D2C Response Model for Premium Details
				com.xerago.rsa.dto.privatecar.response.PremiumDetails premiumDetails = new com.xerago.rsa.dto.privatecar.response.PremiumDetails();

				miblQuoteDto.setPrivateCarCalculatePremiumRequest(calculatePremiumRequest);
				miblQuoteDto.setPrivateCarPremiumDetails(premiumDetails);

			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {

				//D2C Request Model for Calculate Premium
				GoodsCarryingCalculatePremiumRequest calculatePremiumRequest = new GoodsCarryingCalculatePremiumRequest();
				com.xerago.rsa.dto.goodsandpassengercaryying.request.GoodsCarryingVehicleDetails vehicleDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.GoodsCarryingVehicleDetails();
				calculatePremiumRequest.setVehicleDetails(vehicleDetails);
				com.xerago.rsa.dto.goodsandpassengercaryying.request.ProposerDetails proposerDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ProposerDetails();
				calculatePremiumRequest.setProposerDetails(proposerDetails);

				//D2C Response Model for Premium Details
				com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails premiumDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails();

				miblQuoteDto.setGoodsCarryingCalculatePremiumRequest(calculatePremiumRequest);
				miblQuoteDto.setGoodsCarryingPremiumDetails(premiumDetails);

			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {

				//D2C Request Model for Calculate Premium
				PassengerCarryingCalculatePremiumRequest calculatePremiumRequest = new PassengerCarryingCalculatePremiumRequest();
				com.xerago.rsa.dto.goodsandpassengercaryying.request.PassengercarryingVehicleDetails vehicleDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.PassengercarryingVehicleDetails();
				calculatePremiumRequest.setVehicleDetails(vehicleDetails);
				com.xerago.rsa.dto.goodsandpassengercaryying.request.ProposerDetails proposerDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ProposerDetails();
				calculatePremiumRequest.setProposerDetails(proposerDetails);

				//D2C Response Model for Premium Details
				com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails premiumDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails();

				miblQuoteDto.setPassengerCarryingCalculatePremiumRequest(calculatePremiumRequest);
				miblQuoteDto.setPassengerCarryingPremiumDetails(premiumDetails);

			} else {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks("Failed to process the Quote Request");
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			MIBLQuoteResponseDto miblQuoteResponseDto = new MIBLQuoteResponseDto();
			QuoteResponseDetails quoteResponseDtls = new QuoteResponseDetails();
			TotalOdPremiumDetails totalOdPremiumDetails = new TotalOdPremiumDetails();
			TpPremiumDetails tpPremiumDetails = new TpPremiumDetails();
			TotalPremiumAndGstDetails totalPremiunAndGstDetails = new TotalPremiumAndGstDetails();
			miblQuoteResponseDto.setQuoteResponseDetails(quoteResponseDtls);
			miblQuoteResponseDto.setTotalOdPremiumDetails(totalOdPremiumDetails);
			miblQuoteResponseDto.setTpPremiumDetails(tpPremiumDetails);
			miblQuoteResponseDto.setTotalPremiumAndGST(totalPremiunAndGstDetails);
			miblQuoteDto.setMiblQuoteResponse(miblQuoteResponseDto);

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				miblQuoteDto = mapPrivateCarMiblRequestToD2CRequest(miblQuoteDto);
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				//Goods Carrying Vehicle and Miscellaneous Vehicle has the similar Request and Response models and mappings w.r.t D2C
				miblQuoteDto = mapGoodsCarryingMiblRequestToD2CRequest(miblQuoteDto);
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				miblQuoteDto = mapPassengerCarryingMiblRequestToD2CRequest(miblQuoteDto);
			} else {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks("Failed to process the Quote Request");
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}
			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			miblQuoteDto.setD2cIntegrationRequestTime(LocalDateTime.now());
			miblQuoteDto = d2cIntegrationApi(miblQuoteDto);
			miblQuoteDto.setD2cIntegrationResponseTime(LocalDateTime.now());

			if(StringUtils.isNotBlank(miblQuoteDto.getD2cErrMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getRemarks());
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				miblQuoteDto = mapPrivateCarD2CResponseToMiblResponse(miblQuoteDto);
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				//Goods Carrying Vehicle and Miscellaneous Vehicle has the similar Request and Response models and mappings w.r.t D2C
				miblQuoteDto = mapGoodsCarryingD2CResponseToMiblResponse(miblQuoteDto);
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				miblQuoteDto = mapPassengerCarryingD2CResponseToMiblResponse(miblQuoteDto);
			}
			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus(0);
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
				quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				quoteResponseDetails.setInsQuoteNo("");
				quoteResponseDetails.setProcessedDate("");
				quoteResponseDetails.setProcessedTime("");
				quoteResponseDetails.setQuoteValidUpto("");
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			quoteResponse = new MIBLQuoteResponseDto();
			QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
			quoteResponseDetails.setQuoteStatus(0);
			quoteResponseDetails.setRemarks("Exception occurred while generating the Quote");
			quoteResponseDetails.setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
			quoteResponseDetails.setInsQuoteNo("");
			quoteResponseDetails.setProcessedDate("");
			quoteResponseDetails.setProcessedTime("");
			quoteResponseDetails.setQuoteValidUpto("");https://dev.azure.com/Royalsundaram/OEM%20BAU/_git/MiblWebService
			quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
			miblQuoteDto.setMiblQuoteResponse(quoteResponse);
		} finally {
			if(miblQuoteDto != null && miblQuoteDto.getMiblQuoteResponse() != null && miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getRemarks())) {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks(quoteResponse.getQuoteResponseDetails().getRemarks() + ". Please reach out to 'supporthub@royalsundaram.in' for any clarifications.");
			}

			
				miblQuoteDto = prepareMiblQuoteDetails(miblQuoteDto, "Response");

				//Persist Mibl Quote Details
				miblWebServiceDao.saveMiblQuoteDetails(miblQuoteDto);
			

			//Persist Mibl D2C Integration Log Details
			if(miblQuoteDto.getD2CAttempts() > 0) {
			miblWebServiceDao.saveMiblD2CIntegrationLogDetails(miblQuoteDto);
			}

			//Save Mibl Middleware Log Details
			miblWebServiceDao.saveMiblMiddlewareLogDetails(miblQuoteDto);

			log.info("----- END Process of Quote Generation -----");
		}
		return miblQuoteDto.getMiblQuoteResponse();
	}

	private String quoteApiValidation(MIBLQuoteRequestDto quoteRequest) {
		String quoteApiVal = "";
		String products = "";
		boolean flag = false;
		try {
			List<Tuple> tupleList = miblWebServiceDao.getQuoteApiDtls();
			if(tupleList != null && !tupleList.isEmpty()) {
				for(Tuple tuple : tupleList) {
					quoteApiVal = tuple.get(0) != null ? tuple.get(0).toString() : "";
					products = tuple.get(2) != null ? tuple.get(2).toString() : "";
				}

				if(StringUtils.isNotBlank(quoteApiVal) && StringUtils.isNotBlank(products)) {
					if("N".equalsIgnoreCase(quoteApiVal)) {
						return "Quote API is disabled, please reach out to 'supporthub@royalsundaram.in' for any clarifications";
					} else {
						String[] arrayOfProducts = products.split("~~");
						String product = "";
						if(quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && "PCP".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())) {
							product = "PCP";
						} else if(quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && "GCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())) {
							product = "GCV";
						} else if(quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && "PCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())) {
							product = "PCV";
						} else if(quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && "MIS".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())) {
							product = "MIS";
						} else {
							return "Failed to process the Quote generation request";
						}

						for(int i = 0; i < arrayOfProducts.length; i++) {
							if(StringUtils.isNotBlank(arrayOfProducts[i]) && (product).equalsIgnoreCase(arrayOfProducts[i].trim())) {
								flag = true;
								break;
							}
						}

						if(!flag) {
							return "Quote API is disabled for " + product + ", please check with the support team";
						} else {
							return "";
						}
					}
				} else {
					return "Failed to process the Quote generation request";
				}
			} else {
				return "Failed to process the Quote generation request";
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			return "Exception occurred while generating the Quote";
		}
	}

	private String mandatoryFieldsAndOtherMiscValidations(MIBLQuoteRequestDto quoteRequest) {
		try {
			//Validation to block Hearse Van vehicle of Miscellaneous Product
			if(quoteRequest != null && quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleClass()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleSubClass()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getCVMiscType()) && "C".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass()) && "MIS".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) && "Hearse Van".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleSubClass()) && "Hearse Van".equalsIgnoreCase(quoteRequest.getVehicleDetails().getCVMiscType())) {
				return "Hearse Van Quote couldn’t be given by RSA";
			}

			//Validation to block the Quote for Passenger Carrying Vehicle (PCV) when Vehicle Subclass is School Bus
			if(quoteRequest != null && quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleClass()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleSubClass()) && "C".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) && "School Bus".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleSubClass())) {
				return "School Bus Quote couldn’t be given by RSA";
			}

			//Validation to block the Quote for Passenger Carrying Vehicle (PCV) when No of Wheels is 3 and Seating Capacity is greater than 6
			if(quoteRequest != null && quoteRequest.getVehicleDetails() != null && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleClass()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getNoOfWheels()) && StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getSeatingCapacity()) && "C".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) && Integer.parseInt(quoteRequest.getVehicleDetails().getNoOfWheels()) == 3 && Integer.parseInt(quoteRequest.getVehicleDetails().getSeatingCapacity()) > 6) {
				return "Quote couldn’t be given by RSA for 3W Passenger Carrying Vehicle (PCV) with Seating Capacity greater than 6";
			}

			//Legal Liability to Paid Driver Validation
			if(quoteRequest != null && quoteRequest.getLiabilityDetails() != null && StringUtils.isNotBlank(quoteRequest.getLiabilityDetails().getNoOfPaidDriverLL()) && Integer.parseInt(quoteRequest.getLiabilityDetails().getNoOfPaidDriverLL()) > 2) {
				return "Legal Liability to Paid Driver can't be more than 2";
			}

			//Mandatory Fields Validation
			if(quoteRequest.getQuoteRequestDetails() == null || quoteRequest.getPolicyDetails() == null || quoteRequest.getPreviousPolicyDetails() == null || quoteRequest.getVehicleDetails() == null || quoteRequest.getProposerDetails() == null || quoteRequest.getInsuranceCompanyDetails() == null || quoteRequest.getDealer() == null) {
				return "Quote, Policy, Previous Policy, Vehicle, Proposer, Insurance Company, and, Dealer Details are Mandatory";
			} else if(StringUtils.isBlank(quoteRequest.getVehicleDetails().getVehicleType()) || StringUtils.isBlank(quoteRequest.getPolicyDetails().getInsCoverType())) {
				return "Mandatory Fields: InsCoverType,VehicleType";
			} else if((quoteRequest.getVehicleDetails() != null) && (quoteRequest.getPolicyDetails() != null) && (("N".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsPolicyType())) && ("L".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType()) || "O".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType())) && ("P".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass())) && ("PCP".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())))) {
				return "Liability Only and Standalone for Private Car New Business is not applicable";
			} else if((quoteRequest.getVehicleDetails() != null) && (quoteRequest.getPolicyDetails() != null) && (("N".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsPolicyType()) || "R".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsPolicyType())) && ("O".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType())) && ("C".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass())) && ("GCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) || "PCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())))) {
				return "Standalone for Commercial is not applicable";
			} else {
				if("PCP".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) || "GCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) || "PCV".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType())) {
					if("P".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType()) || "O".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType()) || "L".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType())) {
						String valMsg = "";
						valMsg += StringUtils.isNotBlank(quoteRequest.getQuoteRequestDetails().getVISoFQuoteReqNo()) ? "" : "VISoFQuoteReqNo,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getQuoteRequestDetails().getVISoFQuoteReqDate()) ? "" : "VISoFQuoteReqDate,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getQuoteRequestDetails().getVISoFQuoteReqTime()) ? "" : "VISoFQuoteReqTime,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getInsPolicyType()) ? "" : "InsPolicyType,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getPreviousPolicyDetails().getIsBreakin()) ? "" : "IsBreakin,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getPreviousPolicyDetails().getIsTransferCase()) ? "" : "IsTransferCase,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleClass()) ? "" : "VehicleClass,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVehicleInvoiceDate()) ? "" : "VehicleInvoiceDate,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getMake()) ? "" : "Make,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getModelCode()) ? "" : "ModelCode,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getVariantCode()) ? "" : "VariantCode,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getFuelType()) ? "" : "FuelType,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getCC()) ? "" : "CC,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getNoOfWheels()) ? "" : "NoOfWheels,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getYearOfManufacture()) ? "" : "YearOfManufacture,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getRTOZoneCode()) ? "" : "RTOZoneCode,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getRTOCode()) ? "" : "RTOCode,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getIsBiFuelCompFitted()) ? "" : "IsBiFuelCompFitted,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getISCSD()) ? "" : "ISCSD,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getProposerDetails().getProposerType()) ? "" : "ProposerType,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getInsuranceCompanyDetails().getInsStateCode()) ? "" : "InsStateCode,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getDealer().getLeadBy()) ? "" : "LeadBy,";
						valMsg += StringUtils.isNotBlank(quoteRequest.getDealer().getInsPolicyIssuingDealerCode()) ? "" : "InsPolicyIssuingDealerCode,";
						if("P".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType()) || "O".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType())) {
							valMsg += StringUtils.isNotBlank(quoteRequest.getPreviousPolicyDetails().getODClaims()) ? "" : "ODClaims,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getVehicleDetails().getIsTestDriveVehicle()) ? "" : "IsTestDriveVehicle,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getProposerDetails().getBuyerStateCode()) ? "" : "BuyerStateCode,";
							if(quoteRequest.getIdvDetails() == null || quoteRequest.getIdvDetails().isEmpty()) {
								return "IDV Details are Mandatory";
							} else if(quoteRequest.getIdvDetails().get(0) == null) {
								return "IDV Details are Mandatory";
							}
							valMsg += StringUtils.isNotBlank(quoteRequest.getIdvDetails().get(0).getTenure()) ? "" : "Tenure,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getIdvDetails().get(0).getVehicleIDV()) ? "" : "VehicleIDV,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getIdvDetails().get(0).getBodyIDV()) ? "" : "BodyIDV,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getIdvDetails().get(0).getTrailerIDV()) ? "" : "TrailerIDV,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getIdvDetails().get(0).getElectricAccIDV()) ? "" : "ElectricAccIDV,";
						} else if("L".equalsIgnoreCase(quoteRequest.getPolicyDetails().getInsCoverType())) {
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicy_OD_Tenure()) ? "" : "Policy_OD_Tenure,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicy_TP_Tenure()) ? "" : "Policy_TP_Tenure,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicyODEffectiveDate()) ? "" : "PolicyODEffectiveDate,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicyODExpiryDate()) ? "" : "PolicyODExpiryDate,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicyTPEffectiveDate()) ? "" : "PolicyTPEffectiveDate,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPolicyDetails().getPolicyTPExpiryDate()) ? "" : "PolicyTPExpiryDate,";
							valMsg += StringUtils.isNotBlank(quoteRequest.getPreviousPolicyDetails().getPrevTPPolicyTenure()) ? "" : "PrevTPPolicyTenure,";
						} 

						if(StringUtils.isNotBlank(valMsg)) {
							valMsg = StringUtils.chop(valMsg);
							return ("Mandatory Fields: " + valMsg);
						} else {
							return "";
						}
					} else {
						return "Failed to process the Quote generation request";
					}
				} else {
					return "Failed to process the Quote generation request";
				}
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			return "Exception occurred while generating the Quote";
		}
	}

	private MIBLQuoteDto prepareMiblQuoteDetails(MIBLQuoteDto miblQuoteDto, String requestResponseDtls) {
		try {
			if("Request".equalsIgnoreCase(requestResponseDtls)) {
				MIBLQuoteDetails miblQuoteDetails = new MIBLQuoteDetails();
				List<QuoteReqAddons> quoteReqAddonsList = new ArrayList<QuoteReqAddons>();
				List<QuoteReqIdvDetails> quoteReqIdvDetailsList = new ArrayList<QuoteReqIdvDetails>();

				if((miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails()) != null) {
					miblQuoteDetails.setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
					miblQuoteDetails.setVisOfQuoteReqDate(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqDate());
					miblQuoteDetails.setVisOfQuoteReqTime(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqTime());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails()) != null) {
					miblQuoteDetails.setInsPolicyType(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType());
					miblQuoteDetails.setInsCoverType(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType());
					miblQuoteDetails.setPolicyOdTenure(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicy_OD_Tenure());
					miblQuoteDetails.setPolicyTpTenure(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicy_TP_Tenure());
					miblQuoteDetails.setPolicyOdEffectiveDate(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicyODEffectiveDate());
					miblQuoteDetails.setPolicyOdExpiryDate(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicyODExpiryDate());
					miblQuoteDetails.setPolicyTpEffectiveDate(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicyTPEffectiveDate());
					miblQuoteDetails.setPolicyTpExpiryDate(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getPolicyTPExpiryDate());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails()) != null) {
					miblQuoteDetails.setIsCpaCover(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover());
					miblQuoteDetails.setCpaTenure(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getCPATenure());
					miblQuoteDetails.setIsImt46(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsIMT46());
					miblQuoteDetails.setIsPaCoverPillionRider(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsPACoverPillionRider());
					miblQuoteDetails.setNoOfPaidDriverPa(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverPA());
					miblQuoteDetails.setNoOfCleanerPa(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfCleanerPA());
					miblQuoteDetails.setNoOfConductorPa(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfConductorPA());
					miblQuoteDetails.setNoOfHelperPa(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfHelperPA());
					miblQuoteDetails.setPaSumInsuredPerEmployee(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee());
					miblQuoteDetails.setPaNoOfPerson(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPANoOfPerson());
					miblQuoteDetails.setPaSumInsuredPerUnnamedPerson(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerUnnamedperson());
					miblQuoteDetails.setNoOfPaidDriverLl(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL());
					miblQuoteDetails.setNoOfCleanerLl(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfCleanerLL());
					miblQuoteDetails.setNoOfConductorLl(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfConductorLL());
					miblQuoteDetails.setNoOfHelperLl(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfHelperLL());
					miblQuoteDetails.setLlOtherEmpCount(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLOtherEmpCount());
					miblQuoteDetails.setLlUnnamedPassCount(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLUnnamedPassCount());
					miblQuoteDetails.setLlNfppCount(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount());
					miblQuoteDetails.setIsExtTppd(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsExtTPPD());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails()) != null) {
					miblQuoteDetails.setIsGeographicExtn(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn());
					miblQuoteDetails.setIsBangladeshCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsBangladeshCovered());
					miblQuoteDetails.setIsBhutanCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsBhutanCovered());
					miblQuoteDetails.setIsMaldivesCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsMaldivesCovered());
					miblQuoteDetails.setIsNepalCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsNepalCovered());
					miblQuoteDetails.setIsPakistanCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsPakistanCovered());
					miblQuoteDetails.setIsSriLankaCovered(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsSriLankaCovered());
					miblQuoteDetails.setIsImt23(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT23());
					miblQuoteDetails.setIsImt33(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT33());
					miblQuoteDetails.setIsImt34(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT34());
					miblQuoteDetails.setIsImt35(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT35());
					miblQuoteDetails.setIsImt43(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT43());
					miblQuoteDetails.setIsImt44(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT44());
					miblQuoteDetails.setIsImt45(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT45());
					miblQuoteDetails.setIsOverturnCover(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsOverturnCover());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getDiscountDetails()) != null) {
					miblQuoteDetails.setReqOdDiscPer(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer());
					miblQuoteDetails.setVoluntaryDeductible(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getVoluntaryDeductible());
					miblQuoteDetails.setIsAaMembership(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAAMembership());
					miblQuoteDetails.setIsAntiTheftAttached(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached());
					miblQuoteDetails.setIsHandicapVehicle(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsHandicapVehicle());
					miblQuoteDetails.setNcbFlag(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBFlag());
					miblQuoteDetails.setNcbCarryForwardPer(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer());
					miblQuoteDetails.setIsOwnPremises(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsOwnPremises());
					miblQuoteDetails.setTelematicsScore(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getTelematics_Score());
					miblQuoteDetails.setTelematicsScoreDate(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getTelematics_Score_Date());
					miblQuoteDetails.setOdometerReading(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getOdometerReading());
					miblQuoteDetails.setRequiredKm(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getRequiredKM());
					miblQuoteDetails.setDealCode(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getDealCode());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
					miblQuoteDetails.setIsPrevPolicyVisOf(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsPrevPolicyVISoF());
					miblQuoteDetails.setPrevInsurCompanyCode(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode());
					miblQuoteDetails.setPrevPolicyNo(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyNo());
					miblQuoteDetails.setPrevPolicyEffectiveDate(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyEffectiveDate());
					miblQuoteDetails.setPrevPolicyExpiryDate(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate());
					miblQuoteDetails.setPrevOdPolicyTenure(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevODpolicyTenure());
					miblQuoteDetails.setPrevTpPolicyTenure(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevTPPolicyTenure());
					miblQuoteDetails.setPrevNcbPer(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer());
					miblQuoteDetails.setIsBreakin(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsBreakin());
					miblQuoteDetails.setIsTransferCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase());
					miblQuoteDetails.setOdClaims(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims());
					miblQuoteDetails.setLastClaimDate(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getLastClaimDate());
					miblQuoteDetails.setTotalClaimAmount(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getTotalClaimAmount());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails()) != null) {
					miblQuoteDetails.setVehicleClass(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass());
					miblQuoteDetails.setVehicleType(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType());
					miblQuoteDetails.setVehicleSubClass(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleSubClass());
					miblQuoteDetails.setCvMiscType(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCVMiscType());
					miblQuoteDetails.setCarrierType(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType());
					miblQuoteDetails.setGvw(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getGVW());
					miblQuoteDetails.setSeatingCapacity(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getSeatingCapacity());
					miblQuoteDetails.setVehicleInvoiceDate(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleInvoiceDate());
					miblQuoteDetails.setMake(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getMake());
					miblQuoteDetails.setModelCode(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getModelCode());
					miblQuoteDetails.setVariantCode(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVariantCode());
					miblQuoteDetails.setFuelType(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getFuelType());
					miblQuoteDetails.setIsHazardousUse(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsHazardousUse());
					miblQuoteDetails.setChassisNo(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
					miblQuoteDetails.setCc(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCC());
					miblQuoteDetails.setKw(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getKW());
					miblQuoteDetails.setNoOfWheels(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getNoOfWheels());
					miblQuoteDetails.setNoOfTrailers(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getNoOfTrailers());
					miblQuoteDetails.setIsNonAgricultureTrailer(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsNonAgricultureTrailer());
					miblQuoteDetails.setYearOfManufacture(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getYearOfManufacture());
					miblQuoteDetails.setMiblRequestRtoZoneCode(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode());
					miblQuoteDetails.setRtoCode(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOCode());
					miblQuoteDetails.setRegistrationDate(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationDate());
					miblQuoteDetails.setRegistrationNo(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationNo());
					miblQuoteDetails.setIsBiFuelCompFitted(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted());
					miblQuoteDetails.setIsTestDriveVehicle(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsTestDriveVehicle());
					miblQuoteDetails.setIsFreeInsurance(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsFreeInsurance());
					miblQuoteDetails.setIsCsd(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getISCSD());
					miblQuoteDetails.setExShowroomPrice(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getExShowRoomPrice());
					miblQuoteDetails.setNonElectricAccInvoiceAmount(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getNonElectricAccInvoiceAmount());
					miblQuoteDetails.setElectricAccInvoiceAmount(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getElectricAccInvoiceAmount());
					miblQuoteDetails.setBiFuelKitValue(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getProposerDetails()) != null) {
					miblQuoteDetails.setProposerType(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType());
					miblQuoteDetails.setPinCode(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getPINCode());
					miblQuoteDetails.setBuyerStateCode(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getBuyerStateCode());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getInsuranceCompanyDetails()) != null) {
					miblQuoteDetails.setInsStateCode(miblQuoteDto.getMiblQuoteRequest().getInsuranceCompanyDetails().getInsStateCode());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getDealer()) != null) {
					miblQuoteDetails.setLeadBy(miblQuoteDto.getMiblQuoteRequest().getDealer().getLeadBy());
					miblQuoteDetails.setInsPolicyIssuingDealerCode(miblQuoteDto.getMiblQuoteRequest().getDealer().getInsPolicyIssuingDealerCode());
				}
				if((miblQuoteDto.getMiblQuoteRequest().getTieUpCodeDetails()) != null) {
					miblQuoteDetails.setVisofProgramName(miblQuoteDto.getMiblQuoteRequest().getTieUpCodeDetails().getVisofProgramName());
				}
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
						for(HashMap<String, String> addonCode : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
							QuoteReqAddons quoteReqAddons = new QuoteReqAddons();
							quoteReqAddons.setAddonCode(addonCode.get("AddonCode"));
							quoteReqAddons.setIsPrevPolicyAddon("0");

							quoteReqAddonsList.add(quoteReqAddons);
						}
						miblQuoteDto.setQuoteRequestAddons(quoteReqAddonsList);
					}
					if((miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getEMIcoverdetails()) != null) {
						miblQuoteDetails.setEmiCoverMonth(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getEMIcoverdetails().getEMICoverMonth());
						miblQuoteDetails.setEmiCoverInstlmntAmt(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getEMIcoverdetails().getEMICoverInstlmntAmt());
						miblQuoteDetails.setEmiCoverLoanAmt(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getEMIcoverdetails().getEMICoverLoanAmt());
					}
					if((miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getRTIdetails()) != null) {
						miblQuoteDetails.setRtiCoverAmount(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getRTIdetails().getRTIcoverAmount());
					}
					if((miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getDailyCashdetails()) != null) {
						miblQuoteDetails.setDailyCashNoOfDays(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getDailyCashdetails().getDailyCashNoOfDays());
					}
					if((miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getHelmetcoverdetails()) != null) {
						miblQuoteDetails.setHelmetCoverSi(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getHelmetcoverdetails().getHelmetcoverSI());
						miblQuoteDetails.setHelmetCoverInvoiceDate(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getHelmetcoverdetails().getHelmetcoverinvoicedate());
					}
				}
				if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null) {
					if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails()) != null) {
						if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList().isEmpty()) {
							for(HashMap<String, String> addonCode : (miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList())) {
								QuoteReqAddons quoteReqAddons = new QuoteReqAddons();
								quoteReqAddons.setAddonCode(addonCode.get("AddonCode"));
								quoteReqAddons.setIsPrevPolicyAddon("1");

								quoteReqAddonsList.add(quoteReqAddons);
							}
							miblQuoteDto.setQuoteRequestAddons(quoteReqAddonsList);
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails()) != null) {
							miblQuoteDetails.setPrevPolicyEmiCoverMonth(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverMonth());
							miblQuoteDetails.setPrevPolicyEmiCoverInstlmntAmt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverInstlmntAmt());
							miblQuoteDetails.setPrevPolicyEmiCoverLoanAmt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverLoanAmt());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getRTIdetails()) != null) {
							miblQuoteDetails.setPrevPolicyRtiCoverAmount(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getRTIdetails().getRTIcoverAmount());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getDailyCashdetails()) != null) {
							miblQuoteDetails.setPrevPolicyDailyCashNoOfDays(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getDailyCashdetails().getDailyCashNoOfDays());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails()) != null) {
							miblQuoteDetails.setPrevPolicyHelmetCoverSi(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails().getHelmetcoverSI());
							miblQuoteDetails.setPrevPolicyHelmetCoverInvoiceDate(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails().getHelmetcoverinvoicedate());
						}
					}
				}

				if(miblQuoteDto.getMiblQuoteRequest().getIdvDetails() != null && !miblQuoteDto.getMiblQuoteRequest().getIdvDetails().isEmpty()) {
					for(IdvDetails idvDetail : (miblQuoteDto.getMiblQuoteRequest().getIdvDetails())) {
						QuoteReqIdvDetails quoteReqIdvDetails = new QuoteReqIdvDetails();

						quoteReqIdvDetails.setTenure(idvDetail.getTenure());
						quoteReqIdvDetails.setVehicleIdv(idvDetail.getVehicleIDV());
						quoteReqIdvDetails.setBodyIdv(idvDetail.getBodyIDV());
						quoteReqIdvDetails.setTrailerIdv(idvDetail.getTrailerIDV());
						quoteReqIdvDetails.setElectricAccIdv(idvDetail.getElectricAccIDV());
						quoteReqIdvDetails.setNonElectricAccIdv(idvDetail.getNonElectricAccIDV());
						quoteReqIdvDetails.setBiFuelKitIdv(idvDetail.getBifuelKitIDV());
						quoteReqIdvDetails.setTotalIdv(idvDetail.getTotalIDV());

						quoteReqIdvDetailsList.add(quoteReqIdvDetails);
					}
					miblQuoteDto.setQuoteRequestIdvDetails(quoteReqIdvDetailsList);
				}

				miblQuoteDto.setMiblQuoteDetails(miblQuoteDetails);

			} else {
				List<QuoteResOdPremTenureWiseDtls> quoteResponseOdPremTenureWiseDtlsList = new ArrayList<QuoteResOdPremTenureWiseDtls>();
				List<QuoteResAddonPremiumDtls> quoteResAddonPremiumDtlsList = new ArrayList<QuoteResAddonPremiumDtls>();

				if((miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails()) == null || StringUtils.isBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo())) {
					miblQuoteDto.getMiblQuoteDetails().setStatus("Error");
				} else {
					miblQuoteDto.getMiblQuoteDetails().setStatus("Success");
				}

				if((miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setCreatedTime(LocalDateTime.now());
					miblQuoteDto.getMiblQuoteDetails().setModifiedTime(LocalDateTime.now());
					miblQuoteDto.getMiblQuoteDetails().setInsQuoteNo(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo());
					miblQuoteDto.getMiblQuoteDetails().setQuoteStatus((miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getQuoteStatus() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getQuoteStatus())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setProcessedDate(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate());
					miblQuoteDto.getMiblQuoteDetails().setProcessedTime(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedTime());
					miblQuoteDto.getMiblQuoteDetails().setQuoteValidUpto(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getQuoteValidUpto());
					miblQuoteDto.getMiblQuoteDetails().setRemarks(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getRemarks());
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setResponseRtoZoneCode(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getRtoZoneCode());
					miblQuoteDto.getMiblQuoteDetails().setTotalVehiclePremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalVehiclePremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalVehiclePremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalTrailerPremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalTrailerPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalTrailerPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalOverturnCover((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalOverturnCover() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalOverturnCover())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalElectricAccPremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalElectricAccPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalElectricAccPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalNonElectricAccPremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNonElectricAccPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNonElectricAccPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalBiFuelKitPremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalBifuelKitPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalBifuelKitPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalNetODpremium((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNetODpremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNetODpremium())) : "0");
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setExtTppd((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getExtTPPD() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getExtTPPD())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setBasicTpl((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setBiFuelTpPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setGeographicExtnTpPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setImt34Tp((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setImt45Tp((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setImt46Tp((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremPaidDriver((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremOwnerDriver((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremUnnamedPerson((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremConductor((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremCleaner((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremHelper((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPillionRider((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaCoverUnnamedDriver((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setPaTotalPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaTotalPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaTotalPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlPaidDrivPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlCleanerPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlConductorPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlHelperPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlNfppPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlOtherEmpPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setLlUnnamedPassPremium((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlUnnamedPassPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlUnnamedPassPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTotalLegalLiability((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getTotalLegalLiability() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getTotalLegalLiability())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setNetLiabilityPremiumB((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getNetLiabilityPremiumB() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getNetLiabilityPremiumB())) : "0");
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setTotalPremium((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTotalPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTotalPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setGrossPremium((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGrossPremium() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGrossPremium())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setSgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setSgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setCgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setCgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setIgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setIgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setGstCessPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGstCessPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGstCessPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setGstCessAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGstCessAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getGstCessAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpSgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpSgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpCgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpCgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTAmount())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpIgstPer((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTPer() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTPer())) : "0");
					miblQuoteDto.getMiblQuoteDetails().setTpIgstAmount((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTAmount() != null) ? (String.valueOf(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTAmount())) : "0");
				}

				if((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails() != null) && (miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise() != null && !miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().isEmpty())) {
					for(OdPremTenureWiseDetails dtl : (miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise())) {
						QuoteResOdPremTenureWiseDtls quoteResOdPremTenureWiseDtls = new QuoteResOdPremTenureWiseDtls();
						quoteResOdPremTenureWiseDtls.setTenure((dtl.getTenure() != null) ? (String.valueOf(dtl.getTenure())) : "0");
						quoteResOdPremTenureWiseDtls.setTariffRate((dtl.getTariffRate() != null) ? (String.valueOf(dtl.getTariffRate() != null)) : "0");
						quoteResOdPremTenureWiseDtls.setOdDiscPer((dtl.getOdDiscPer() != null) ? (String.valueOf(dtl.getOdDiscPer())) : "0");
						quoteResOdPremTenureWiseDtls.setVehiclePremium((dtl.getVehiclePremium() != null) ? (String.valueOf(dtl.getVehiclePremium())) : "0");
						quoteResOdPremTenureWiseDtls.setTrailerPremium((dtl.getTrailerPremium() != null) ? (String.valueOf(dtl.getTrailerPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setOverturnCover((dtl.getOverturnCover() != null) ? (String.valueOf(dtl.getOverturnCover())) : "0");
						quoteResOdPremTenureWiseDtls.setElectricAccPremium((dtl.getElectricAccPremium() != null) ? (String.valueOf(dtl.getElectricAccPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setNonElectricAccPremium((dtl.getNonElectricAccPremium() != null) ? (String.valueOf(dtl.getNonElectricAccPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setBiFuelKitPremium((dtl.getBifuelKitPremium() != null) ? (String.valueOf(dtl.getBifuelKitPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setNetOdPremium((dtl.getNetODpremium() != null) ? (String.valueOf(dtl.getNetODpremium())) : "0");
						quoteResOdPremTenureWiseDtls.setGeogaphicExtnPremium((dtl.getGeogaphicExtnPremium() != null) ? (String.valueOf(dtl.getGeogaphicExtnPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setHandicapDisPremium((dtl.getHandicapDisPremium() != null) ? (String.valueOf(dtl.getHandicapDisPremium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt23Premium((dtl.getImt23Premium() != null) ? (String.valueOf(dtl.getImt23Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt33Premium((dtl.getImt33Premium() != null) ? (String.valueOf(dtl.getImt33Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt34Premium((dtl.getImt34Premium() != null) ? (String.valueOf(dtl.getImt34Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt35Premium((dtl.getImt35Premium() != null) ? (String.valueOf(dtl.getImt35Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt43Premium((dtl.getImt43Premium() != null) ? (String.valueOf(dtl.getImt43Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setImt44Premium((dtl.getImt44Premium() != null) ? (String.valueOf(dtl.getImt44Premium())) : "0");
						quoteResOdPremTenureWiseDtls.setVoluntaryDisc((dtl.getVoluntaryDisc() != null) ? (String.valueOf(dtl.getVoluntaryDisc())) : "0");
						quoteResOdPremTenureWiseDtls.setAaDiscAmount((dtl.getAaDiscAmount() != null) ? (String.valueOf(dtl.getAaDiscAmount())) : "0");
						quoteResOdPremTenureWiseDtls.setAntiTheftDiscAmount((dtl.getAntiTheftDiscAmount() != null) ? (String.valueOf(dtl.getAntiTheftDiscAmount())) : "0");
						quoteResOdPremTenureWiseDtls.setNcbPer((dtl.getNcbPer() != null) ? (String.valueOf(dtl.getNcbPer())) : "0");
						quoteResOdPremTenureWiseDtls.setNcbAmount((dtl.getNcbAmount() != null) ? (String.valueOf(dtl.getNcbAmount())) : "0");
						quoteResOdPremTenureWiseDtls.setAddonDiscountPer((dtl.getAddonDiscountPer() != null) ? (String.valueOf(dtl.getAddonDiscountPer())) : "0");
						quoteResOdPremTenureWiseDtls.setBreakinLoadingPer((dtl.getBreakinLoadingPer() != null) ? (String.valueOf(dtl.getBreakinLoadingPer())) : "0");
						quoteResOdPremTenureWiseDtls.setLtDiscountPercentage((dtl.getLtDiscountPercentage() != null) ? (String.valueOf(dtl.getLtDiscountPercentage())) : "0");
						quoteResOdPremTenureWiseDtls.setCompDeductibles((dtl.getCompDeductibles() != null) ? (String.valueOf(dtl.getCompDeductibles())) : "0");
						if(dtl.getAddonsPremium() != null && !dtl.getAddonsPremium().isEmpty()) {
							for(AddonsPremiumDetails addonPremium : dtl.getAddonsPremium()) {
								QuoteResAddonPremiumDtls quoteResAddonPremiumDtls = new QuoteResAddonPremiumDtls();
								quoteResAddonPremiumDtls.setAddonCode(addonPremium.getAddonCode());
								quoteResAddonPremiumDtls.setIsPackage(addonPremium.getIsPackage());
								quoteResAddonPremiumDtls.setPackageName(addonPremium.getPackageName());
								quoteResAddonPremiumDtls.setAddonName(addonPremium.getAddonName());
								quoteResAddonPremiumDtls.setAddonPremAmt((addonPremium.getAddonPremAmt() != null) ? (String.valueOf(addonPremium.getAddonPremAmt())) : "0");
								quoteResAddonPremiumDtls.setUin(addonPremium.getUin());
								quoteResAddonPremiumDtls.setCalculatedOn(addonPremium.getCalculatedOn());
								quoteResAddonPremiumDtls.setAddonRate(addonPremium.getAddonRate() != null ? String.valueOf(addonPremium.getAddonRate()) : "");
								quoteResAddonPremiumDtls.setFixedAmt(addonPremium.getFixedAmt() != null ? String.valueOf(addonPremium.getFixedAmt()) : "");

								quoteResAddonPremiumDtlsList.add(quoteResAddonPremiumDtls);
							}
							quoteResOdPremTenureWiseDtls.setQuoteResponseAddonPremiumDtls(quoteResAddonPremiumDtlsList);
						}

						quoteResponseOdPremTenureWiseDtlsList.add(quoteResOdPremTenureWiseDtls);
					}
					miblQuoteDto.setQuoteResponseOdPremTenureWiseDtls(quoteResponseOdPremTenureWiseDtlsList);
				}
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto mapPrivateCarMiblRequestToD2CRequest(MIBLQuoteDto miblQuoteDto) {
		try {

			HashMap<String, String> hashMap = new HashMap<String, String>();
			hashMap.put("vehicleModelCode", ""); //Based on ModelCode and VariantCode
			hashMap.put("rtoName", ""); //Based on RTOCode
			hashMap.put("carRegisteredCity", ""); //Based on RTOCode
			hashMap.put("previousInsurerName", ""); //Based on Previous Insurer Company Code
			hashMap.put("roadSideAssistancePlan1", "");
			hashMap.put("roadSideAssistancePlan2", "");
			hashMap.put("roadSideAssistancePlan3", "");
			hashMap.put("roadSideAssistancePlan4", "");
			hashMap.put("roadSideAssistancePlan5", "");
			hashMap.put("roadSideAssistancePlan7", "");
			hashMap.put("roadSideAssistancePlan8", "");
			hashMap.put("maintainedRSAPremium", "");
			hashMap.put("maintainedLACPremium", "");
			hashMap.put("fullInvoicePrice", "");
			hashMap.put("fullInvoicePriceRoadtax", "");
			hashMap.put("fullInvoicePriceRegCharges", "");
			hashMap.put("fullInvoicePriceInsuranceCost", "");
			hashMap.put("agentId", ""); //Based on InsPolicyIssuingDealerCode
			hashMap.put("insurerState", ""); //Based on InsStateCode
			hashMap.put("insuredState", ""); //Based on BuyerStateCode
			hashMap.put("evProtectionPlan1", "");
			hashMap.put("evProtectionPlan2", "");
			hashMap.put("dealerCode", ""); //Based on InsPolicyIssuingDealerCode

			HashMap<String, String> latestHashMap = miblWebServiceDao.fetchMasterData(hashMap, miblQuoteDto, miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType(), null);

			if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) || StringUtils.isBlank(latestHashMap.get("agentId")) || StringUtils.isBlank(latestHashMap.get("insurerState")) || StringUtils.isBlank(latestHashMap.get("insuredState")) 
					|| (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode"))) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity"))) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId"))) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState"))) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
				String errMsg = "";
				if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Model Code and Variant Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "RTO Code";
				}
				if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Previous Insurer Company Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("agentId")) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Ins Policy Issuing Dealer Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("insurerState")) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Insurer State";
				}
				if(StringUtils.isBlank(latestHashMap.get("insuredState")) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Buyer State";
				}
				if(errMsg.length() > 0) {
					miblQuoteDto.setExceptionMsg("Please maintain the Master Data for provided " + errMsg);
					return miblQuoteDto;
				}
			}

			//Authentication Details
			com.xerago.rsa.dto.privatecar.request.AuthenticationDetails authenticationDetails = new com.xerago.rsa.dto.privatecar.request.AuthenticationDetails();
			authenticationDetails.setApikey(miblProps.getApiKey());
			authenticationDetails.setAgentId(latestHashMap.get("agentId"));

			miblQuoteDto.getPrivateCarCalculatePremiumRequest().setAuthenticationDetails(authenticationDetails);

			miblQuoteDto.getPrivateCarCalculatePremiumRequest().setOemPartner("OEM");
			miblQuoteDto.getPrivateCarCalculatePremiumRequest().setProcess("CalucalutePremium");
			miblQuoteDto.getPrivateCarCalculatePremiumRequest().setDealerCode(latestHashMap.get("dealerCode"));

			//Map Private Car Mibl Request To D2C Request.

			miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleSubLine("privatePassengerCar");

			if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setProductName("BrandNewCar");
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("Bundled");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("LiabilityOnly");
				} else if("O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("standalone");
				}
			} else if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setProductName("RollOverCar");
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("Comprehensive");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("LiabilityOnly");
				} else if("O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTypeOfCover("standalone");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails()) != null) {
				com.xerago.rsa.dto.privatecar.request.CPACoverDetails cpaCoverDetails = new com.xerago.rsa.dto.privatecar.request.CPACoverDetails();
				cpaCoverDetails.setCpaCoverWithInternalAgent(false);
				cpaCoverDetails.setStandalonePAPolicy(false);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover())){
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("Yes");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCpaPolicyTerm(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getCPATenure()) ? (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getCPATenure())) : 0);
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCpaSumInsured(Double.parseDouble("1500000"));
					cpaCoverDetails.setNoEffectiveDrivingLicense(false);
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("No");
					cpaCoverDetails.setNoEffectiveDrivingLicense(true);
				}
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCpaCoverDetails(cpaCoverDetails);

				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPersonalaccidentcoverforunnamedpassengers(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerUnnamedperson()) ? (miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerUnnamedperson()) : "");
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAccidentcoverforpaiddriver(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) ? (miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) : "");
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) && Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) > 0) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("Yes");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL());
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("No");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers("");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails()) != null) {
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setGeoExtension("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setGeoExtension("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getDiscountDetails()) != null) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTechnicalDiscount(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer())) : 0);
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVoluntarydeductible(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getVoluntaryDeductible());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAAMembership()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAAMembership())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAutomobileAssociationMembership("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAutomobileAssociationMembership("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsHandicapVehicle()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsHandicapVehicle())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPhysicallyChallenged("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPhysicallyChallenged("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPreviousInsurerName(latestHashMap.get("previousInsurerName"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPreviuosPolicyNumber(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyNo());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate())) {
					try {
						Date prevPolicyExpiryDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate());
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyExpiryDate(destFormat.format(prevPolicyExpiryDate));
					} catch (ParseException e) {
						log.error(e.getMessage(), e);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("No");
				}
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setClaimsReported(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims());
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setClaimAmountReceived(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getTotalClaimAmount());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) && (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) > 0)) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("Yes");
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("No");
				}
				if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) && ("RollOverCar".equalsIgnoreCase(miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().getProductName()))) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyType("Comprehensive");
				}
				if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList().isEmpty()) {
						String addOnsOptedInPreviousPolicy = "";
						boolean isInvoicePriceAdded = false; 
						for(HashMap<String, String> prevPolicyAddon : (miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList())) {
							if("NIL".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "depreciationWaiver";
							} else if("NCB".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "ncbprotector";
							} else if("ENG".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "AggravationCover_WithoutDeductibles";
							} else if("TYC".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "tyrecover";
							} else if("KEY".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "keyreplacement";
							} else if("PBG".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "lossOfBaggage";
							} else if("RSA".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								/*if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "roadSideAssistanceCover";*/
							} else if(("RTI".equalsIgnoreCase(prevPolicyAddon.get("AddonCode")) || "NVR".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) && !isInvoicePriceAdded) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "invoiceprice";
								isInvoicePriceAdded = true;
							} else if("EME".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "EmergencyMedicalExpensesCover";
							}
						}
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAddOnsOptedInPreviousPolicy(addOnsOptedInPreviousPolicy);
					}
				}
			}

			if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getDiscountDetails() != null) {
				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("NA");
					} else {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer());
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
				}
			}

			miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleManufacturerName("MAHINDRA");
			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails()) != null) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleModelCode(latestHashMap.get("vehicleModelCode"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setChassisNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setYearOfManufacture(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getYearOfManufacture());
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRtoName(latestHashMap.get("rtoName"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCarRegisteredCity(latestHashMap.get("carRegisteredCity"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getProposerDetails().setInsurerState(latestHashMap.get("insurerState"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getProposerDetails().setInsuredState(latestHashMap.get("insuredState"));
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getProposerDetails().setContactCity("null");
				if(miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getPINCode()) && (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getPINCode().length() == 6)) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getProposerDetails().setContactPincode(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getPINCode());
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getProposerDetails().setContactPincode("600001");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
					try {
						Date regDate = new Date();
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleregDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				} else {
					try {
						Date regDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleInvoiceDate());
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleregDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				}
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRegistrationNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationNo());
			}

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && miblQuoteDto.getMiblQuoteRequest().getIdvDetails() != null && !miblQuoteDto.getMiblQuoteRequest().getIdvDetails().isEmpty() && miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0) != null) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setOemIdv((StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV()) && Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV()) != 0) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV())) : null);

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKitYes("InBuilt");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				} else if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) && Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) > 0) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKitYes("ADD ON");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAddonValue(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) ? (miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) : "");
					} else {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("No");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKitYes("");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
					}
				} else {
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKitYes("");
					miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				}

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()) != 0) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCover_elec_acc("Yes");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setValueofelectricalaccessories("");

						com.xerago.rsa.dto.privatecar.request.ElectricalAccessoriesDetails electronicAccessoriesDetails = new com.xerago.rsa.dto.privatecar.request.ElectricalAccessoriesDetails();
						electronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()));
						List<com.xerago.rsa.dto.privatecar.request.ElectricalAccessoriesDetails> listOfElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.privatecar.request.ElectricalAccessoriesDetails>();
						listOfElectronicAccessoriesDetails.add(electronicAccessoriesDetails);
						com.xerago.rsa.dto.privatecar.request.ElectricalAccessories electricalAccessories = new com.xerago.rsa.dto.privatecar.request.ElectricalAccessories();
						electricalAccessories.setElectronicAccessoriesDetails(listOfElectronicAccessoriesDetails);

						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setElectricalAccessories(electricalAccessories);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()) != 0) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCover_non_elec_acc("Yes");
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setValueofnonelectricalaccessories("");

						com.xerago.rsa.dto.privatecar.request.NonElectricalAccessoriesDetails nonElectronicAccessoriesDetails = new com.xerago.rsa.dto.privatecar.request.NonElectricalAccessoriesDetails();
						nonElectronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()));
						List<com.xerago.rsa.dto.privatecar.request.NonElectricalAccessoriesDetails> listOfNonElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.privatecar.request.NonElectricalAccessoriesDetails>();
						listOfNonElectronicAccessoriesDetails.add(nonElectronicAccessoriesDetails);
						com.xerago.rsa.dto.privatecar.request.NonElectricalAccessories nonElectricalAccessories = new com.xerago.rsa.dto.privatecar.request.NonElectricalAccessories();
						nonElectricalAccessories.setNonelectronicAccessoriesDetails(listOfNonElectronicAccessoriesDetails);

						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setNonElectricalAccesories(nonElectricalAccessories);
					}
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null) && (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType() != null) && ("I".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType()))) {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Individual");
			} else {
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Company");
				miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setCompanyNameForCar("Dummy");
			}

			//ADDONS
			if(miblQuoteDto != null && miblQuoteDto.getMiblQuoteRequest() != null && miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
					boolean isVehicleReplacementCoverAdded = false;
					boolean hasRSA = false;
					boolean hasLAC = false;
					for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
						if("NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnDepreciation(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setDepreciationWaiver("on");
						} else if("CON".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setConsumableCover("on");
						} else if("ENG".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnProtector(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setEngineprotector("on");
						} else if("BAT".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setEvProtection("on");
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setEvProtectionPlan1(latestHashMap.get("evProtectionPlan1"));
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setEvProtectionPlan2(latestHashMap.get("evProtectionPlan2"));
						} else if("TYC".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnTyreCover("true");
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setTyreCover("on");
						} else if("KEY".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnKeyReplacement(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setKeyreplacement("on");
						} else if("PBG".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnLossOfBaggage(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setLossOfBaggage("on");
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setValueOfLossOfBaggage("20000");
						} else if("RSA".equalsIgnoreCase(addon.get("AddonCode"))) {
							hasRSA = true;
							miblQuoteDto.setHasRSA(true);
						} else if("LAC".equalsIgnoreCase(addon.get("AddonCode"))) {
							hasLAC = true;
							miblQuoteDto.setHasLAC(true);
						} else if(("RTI".equalsIgnoreCase(addon.get("AddonCode")) || "NVR".equalsIgnoreCase(addon.get("AddonCode"))) && !isVehicleReplacementCoverAdded) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnVehicleReplacementCover(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setVehicleReplacementCover("Yes");
							if("BrandNewCar".equalsIgnoreCase(miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().getProductName())) {
								miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePrice(latestHashMap.get("fullInvoicePrice"));
								miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceRoadtax(latestHashMap.get("fullInvoicePriceRoadtax"));
								miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceRegCharges(latestHashMap.get("fullInvoicePriceRegCharges"));
								miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceInsuranceCost(latestHashMap.get("fullInvoicePriceInsuranceCost"));
							} else {
								if("Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().getIsCarOwnershipChanged())) {
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setOwnerSerialNumber("2");
								} else {
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setOwnerSerialNumber("1");
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePrice(latestHashMap.get("fullInvoicePrice"));
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceRoadtax(latestHashMap.get("fullInvoicePriceRoadtax"));
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceRegCharges(latestHashMap.get("fullInvoicePriceRegCharges"));
									miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setFullInvoicePriceInsuranceCost(latestHashMap.get("fullInvoicePriceInsuranceCost"));
								}
							}
							isVehicleReplacementCoverAdded = true;
						} else if("EME".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnEmergencyMedical(true);
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setEmergencyMedical("on");
						}
					}
					//RSA & LAC
					if(hasRSA || hasLAC) {
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setHdnRoadSideAssistanceCover(true);
						miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistanceCover("on");
						if(hasRSA && hasLAC) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan8(latestHashMap.get("roadSideAssistancePlan8"));
							miblQuoteDto.setMaintainedRSAPremium(hashMap.get("maintainedRSAPremium"));
							miblQuoteDto.setMaintainedLACPremium(hashMap.get("maintainedLACPremium"));
						} else if(hasRSA) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan1(latestHashMap.get("roadSideAssistancePlan1"));
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan2(latestHashMap.get("roadSideAssistancePlan2"));
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan3(latestHashMap.get("roadSideAssistancePlan3"));
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan4(latestHashMap.get("roadSideAssistancePlan4"));
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan5(latestHashMap.get("roadSideAssistancePlan5"));
						} else if(hasLAC) {
							miblQuoteDto.getPrivateCarCalculatePremiumRequest().getVehicleDetails().setRoadSideAssistancePlan7(latestHashMap.get("roadSideAssistancePlan7"));
						}
					}
				}
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto mapGoodsCarryingMiblRequestToD2CRequest(MIBLQuoteDto miblQuoteDto) {
		try {

			HashMap<String, String> hashMap = new HashMap<String, String>();
			hashMap.put("vehicleModelCode", ""); //Based on ModelCode and VariantCode
			hashMap.put("rtoName", ""); //Based on RTOCode
			hashMap.put("carRegisteredCity", ""); //Based on RTOCode
			hashMap.put("previousInsurerName", ""); //Based on Previous Insurer Company Code
			hashMap.put("agentId", ""); //Based on InsPolicyIssuingDealerCode
			hashMap.put("insurerState", ""); //Based on InsStateCode
			hashMap.put("insuredState", ""); //Based on BuyerStateCode
			hashMap.put("dealerCode", ""); //Based on InsPolicyIssuingDealerCode

			HashMap<String, String> latestHashMap = miblWebServiceDao.fetchMasterData(hashMap, miblQuoteDto, miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType(), miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getMake());

			if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) || StringUtils.isBlank(latestHashMap.get("agentId")) || StringUtils.isBlank(latestHashMap.get("insurerState")) || StringUtils.isBlank(latestHashMap.get("insuredState")) 
					|| (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode"))) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity"))) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId"))) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState"))) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
				String errMsg = "";
				if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Model Code and Variant Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "RTO Code";
				}
				if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Previous Insurer Company Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("agentId")) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Ins Policy Issuing Dealer Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("insurerState")) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Insurer State";
				}
				if(StringUtils.isBlank(latestHashMap.get("insuredState")) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Buyer State";
				}
				if(errMsg.length() > 0) {
					miblQuoteDto.setExceptionMsg("Please maintain the Master Data for provided " + errMsg);
					return miblQuoteDto;
				}
			}

			//Authentication Details
			com.xerago.rsa.dto.goodsandpassengercaryying.request.AuthenticationDetails authenticationDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.AuthenticationDetails();
			authenticationDetails.setApikey(miblProps.getApiKey());
			authenticationDetails.setAgentId(latestHashMap.get("agentId"));

			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().setAuthenticationDetails(authenticationDetails);

			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().setOemPartner("OEM");
			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().setDealerCode(latestHashMap.get("dealerCode"));

			//Map Goods Carrying Vehicle (or) Miscellaneous Vehicle Mibl Request To D2C Request.

			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setFirstName("Dummy");
			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setEmailId("Dummy@Dummy.com");
			miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setMobileNo("9999999999");

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setTitle("Mr");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setDateOfBirth("01/01/1995");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setValidatePan("Yes");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setPanNumber("ABCDE1111A");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setUploadForm(new byte[0]);
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setEngineNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsValidDrivingLicenseAvailable("Yes");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setFileName("Dummy");
			}

			if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("Comprehensive");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("ThirdParty");
				}
			} else if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsPreviousPolicyHolder("true");
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("Comprehensive");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("ThirdParty");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails()) != null) {
				com.xerago.rsa.dto.goodsandpassengercaryying.request.CPACoverDetails cpaCoverDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.CPACoverDetails();
				cpaCoverDetails.setCpaCoverWithInternalAgent(false);
				cpaCoverDetails.setStandalonePAPolicy(false);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover())){
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("Yes");
					cpaCoverDetails.setNoEffectiveDrivingLicense(false);
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("No");
					cpaCoverDetails.setNoEffectiveDrivingLicense(true);
				}
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverDetails(cpaCoverDetails);
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAccidentcoverforpaiddriver(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) ? (miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) : "");
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) && Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) > 0) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("Yes");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL());
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("No");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers("");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsExtTPPD()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsExtTPPD())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTpriskStatutoryTPPD("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTpriskStatutoryTPPD("No");
				}
				if(StringUtils.isBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount()) || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNfppToNonEmployees(null);
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNfppToNonEmployees(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount());
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleSubClass()) && "Ambulance".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleSubClass()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsIMT46()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsIMT46())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfVehicle("Ambulances");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setLegalLiabilityToPassengers("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setLegalLiabilityToPassengers("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails()) != null) {
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setGeoExtension("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setGeoExtension("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT23()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT23())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTyreMudguard("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTyreMudguard("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && "GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT34()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT34())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageOfCommercialandPrivatePurpose("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageOfCommercialandPrivatePurpose("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsOverturnCover()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsOverturnCover())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("Commercial");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setOverTurningCover("Yes");
					
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setOverTurningCover("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getDiscountDetails()) != null) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTechnicalDiscount(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer())) : 0);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousInsurerName(latestHashMap.get("previousInsurerName"));
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyNo(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyNo());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate())) {
					try {
						Date prevPolicyExpiryDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate());
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyExpiryDate(destFormat.format(prevPolicyExpiryDate));
					} catch (ParseException e) {
						log.error(e.getMessage(), e);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("No");
				}
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsReported(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims());
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setClaimAmountReceived(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getTotalClaimAmount());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) && (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) > 0)) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("Yes");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("No");
				}
				if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyType("Comprehensive");
				}

				if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList().isEmpty()) {
						String addOnsOptedInPreviousPolicy = "";
						for(HashMap<String, String> prevPolicyAddon : (miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList())) {
							if("NIL".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "DepreciationWaiverClause";
							} else if("EMI".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "EMIProtectorCover";
							} else if("LOI".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "LossofIncomeCover";
							}
						}
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAddOnsOptedInPreviousPolicy(addOnsOptedInPreviousPolicy);
					}
				}
			}

			if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getDiscountDetails() != null) {
				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("NA");
					} else {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer());
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
				}
			}

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && ("MT".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getMake()) || "ST".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getMake()))) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleManufacturerName("SWARAJ");
			} else {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleManufacturerName("MAHINDRA");
			}

			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails()) != null) {
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType()) && "PVT".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("Private");
				} else if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType()) && "PUB".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("Commercial");
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("");
				}
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleModelCode(latestHashMap.get("vehicleModelCode"));
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setChassisNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setYearOfManufacture(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getYearOfManufacture());
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setRtoName(latestHashMap.get("rtoName"));
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setInsurerState(latestHashMap.get("insurerState"));
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getProposerDetails().setInsuredState(latestHashMap.get("insuredState"));
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
					try {
						Date regDate = new Date();
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegistrationDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				} else {
					try {
						Date regDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleInvoiceDate());
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegistrationDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				}
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setRegistrationNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationNo());
			}

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && miblQuoteDto.getMiblQuoteRequest().getIdvDetails() != null && !miblQuoteDto.getMiblQuoteRequest().getIdvDetails().isEmpty() && miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0) != null) {

				double vehicleIdv = StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV())) : 0;
				double bodyIdv = StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBodyIDV()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBodyIDV())) : 0;
				double oemIdv = vehicleIdv + bodyIdv;

				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setOemIdv(oemIdv != 0 ? oemIdv : null);

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("InBuilt");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				} else if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) && Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) > 0) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("ADD ON");
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) ? (miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) : "");
					} else {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("No");
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("");
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
					}
				} else {
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("");
					miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				}

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()) != 0) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCover_elec_acc("Yes");

						com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails electronicAccessoriesDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails();
						electronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()));
						List<com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails> listOfElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails>();
						listOfElectronicAccessoriesDetails.add(electronicAccessoriesDetails);
						com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessories electricalAccessories = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessories();
						electricalAccessories.setElectronicAccessoriesDetails(listOfElectronicAccessoriesDetails);

						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setElectricalAccessories(electricalAccessories);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()) != 0) {
						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCover_non_elec_acc("Yes");

						com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails nonElectronicAccessoriesDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails();
						nonElectronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()));
						List<com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails> listOfNonElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails>();
						listOfNonElectronicAccessoriesDetails.add(nonElectronicAccessoriesDetails);
						com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessories nonElectricalAccessories = new com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessories();
						nonElectricalAccessories.setNonelectronicAccessoriesDetails(listOfNonElectronicAccessoriesDetails);

						miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setNonElectricalAccesories(nonElectricalAccessories);
					}
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null) && (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType() != null) && ("I".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType()))) {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Individual");
			} else {
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Company");
				miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setCompanyNameForCar("Dummy");
			}

			//ADDONS
			if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
					for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
						if("NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getVehicleDetails().setDepreciationWaiver("on");
						} else if("EMI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						} else if("LOI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						}
					}
				}
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto mapPassengerCarryingMiblRequestToD2CRequest(MIBLQuoteDto miblQuoteDto) {
		try {

			HashMap<String, String> hashMap = new HashMap<String, String>();
			hashMap.put("vehicleModelCode", ""); //Based on ModelCode and VariantCode
			hashMap.put("rtoName", ""); //Based on RTOCode
			hashMap.put("carRegisteredCity", ""); //Based on RTOCode
			hashMap.put("previousInsurerName", ""); //Based on Previous Insurer Company Code
			hashMap.put("agentId", ""); //Based on InsPolicyIssuingDealerCode
			hashMap.put("insurerState", ""); //Based on InsStateCode
			hashMap.put("insuredState", ""); //Based on BuyerStateCode
			hashMap.put("dealerCode", ""); //Based on InsPolicyIssuingDealerCode

			HashMap<String, String> latestHashMap = miblWebServiceDao.fetchMasterData(hashMap, miblQuoteDto, miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType(), null);

			if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) || StringUtils.isBlank(latestHashMap.get("agentId")) || StringUtils.isBlank(latestHashMap.get("insurerState")) || StringUtils.isBlank(latestHashMap.get("insuredState")) 
					|| (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode"))) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity"))) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId"))) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState"))) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
				String errMsg = "";
				if(StringUtils.isBlank(latestHashMap.get("vehicleModelCode")) || (StringUtils.isNotBlank(latestHashMap.get("vehicleModelCode")) && "NA".equalsIgnoreCase(latestHashMap.get("vehicleModelCode")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Model Code and Variant Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("rtoName")) || StringUtils.isBlank(latestHashMap.get("carRegisteredCity")) || (StringUtils.isNotBlank(latestHashMap.get("rtoName")) && "NA".equalsIgnoreCase(latestHashMap.get("rtoName"))) || (StringUtils.isNotBlank(latestHashMap.get("carRegisteredCity")) && "NA".equalsIgnoreCase(latestHashMap.get("carRegisteredCity")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "RTO Code";
				}
				if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && "R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) && (StringUtils.isBlank(latestHashMap.get("previousInsurerName")) || (StringUtils.isNotBlank(latestHashMap.get("previousInsurerName")) && "NA".equalsIgnoreCase(latestHashMap.get("previousInsurerName"))))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Previous Insurer Company Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("agentId")) || (StringUtils.isNotBlank(latestHashMap.get("agentId")) && "NA".equalsIgnoreCase(latestHashMap.get("agentId")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Ins Policy Issuing Dealer Code";
				}
				if(StringUtils.isBlank(latestHashMap.get("insurerState")) || (StringUtils.isNotBlank(latestHashMap.get("insurerState")) && "NA".equalsIgnoreCase(latestHashMap.get("insurerState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Insurer State";
				}
				if(StringUtils.isBlank(latestHashMap.get("insuredState")) || (StringUtils.isNotBlank(latestHashMap.get("insuredState")) && "NA".equalsIgnoreCase(latestHashMap.get("insuredState")))) {
					if(errMsg.length() > 0) {
						errMsg += ", ";
					}
					errMsg += "Buyer State";
				}
				if(errMsg.length() > 0) {
					miblQuoteDto.setExceptionMsg("Please maintain the Master Data for provided " + errMsg);
					return miblQuoteDto;
				}
			}

			//Authentication Details
			com.xerago.rsa.dto.goodsandpassengercaryying.request.AuthenticationDetails authenticationDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.AuthenticationDetails();
			authenticationDetails.setApikey(miblProps.getApiKey());
			authenticationDetails.setAgentId(latestHashMap.get("agentId"));

			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().setAuthenticationDetails(authenticationDetails);

			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().setOemPartner("OEM");
			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().setDealerCode(latestHashMap.get("dealerCode"));

			//Map Mibl Request To D2C Request.

			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getProposerDetails().setFirstName("Dummy");
			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getProposerDetails().setEmailId("Dummy@Dummy.com");
			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getProposerDetails().setMobileNo("9999999999");

			if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("Comprehensive");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("ThirdParty");
				}
			} else if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsPreviousPolicyHolder("true");
				if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("Comprehensive");
				} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeofCover("ThirdParty");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails()) != null) {
				com.xerago.rsa.dto.goodsandpassengercaryying.request.CPACoverDetails cpaCoverDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.CPACoverDetails();
				cpaCoverDetails.setCpaCoverWithInternalAgent(false);
				cpaCoverDetails.setStandalonePAPolicy(false);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover())){
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("Yes");
					cpaCoverDetails.setNoEffectiveDrivingLicense(false);
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverisRequired("No");
					cpaCoverDetails.setNoEffectiveDrivingLicense(true);
				}
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCpaCoverDetails(cpaCoverDetails);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsExtTPPD()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsExtTPPD())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTpriskStatutoryTPPD("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTpriskStatutoryTPPD("No");
				}
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAccidentcoverforpaiddriver(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) ? (miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerEmployee()) : "");
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) && Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL()) > 0) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("Yes");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getNoOfPaidDriverLL());
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setLegalliabilitytopaiddriver("No");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNoOfDrivers("");
				}
				if(StringUtils.isBlank(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount()) || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNfppToNonEmployees(null);
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNfppToNonEmployees(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getLLNFPPCount());
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails()) != null) {
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getISGeographicExtn())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setGeoExtension("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setGeoExtension("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT23()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT23())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTyreMudguard("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTyreMudguard("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT43()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT43())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTheftConversionRisk("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTheftConversionRisk("No");
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT34()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getAdditionalOdCoversDetails().getIsIMT34())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setUsageOfCommercialandPrivatePurpose("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setUsageOfCommercialandPrivatePurpose("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getDiscountDetails()) != null) {
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTechnicalDiscount(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer())) : 0);
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAntiTheftAttached())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setFittedWithAntiTheftDevice("No");
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousInsurerName(latestHashMap.get("previousInsurerName"));
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyNo(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyNo());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate())) {
					try {
						Date prevPolicyExpiryDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate());
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyExpiryDate(destFormat.format(prevPolicyExpiryDate));
					} catch (ParseException e) {
						log.error(e.getMessage(), e);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsTransferCase())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsCarOwnershipChanged("No");
				}
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsReported(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims());
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setClaimAmountReceived(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getTotalClaimAmount());
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) && (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims()) > 0)) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("Yes");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setClaimsMadeInPreviousPolicy("No");
				}
				if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setPreviousPolicyType("Comprehensive");
				}

				if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList().isEmpty()) {
						String addOnsOptedInPreviousPolicy = "";
						for(HashMap<String, String> prevPolicyAddon : (miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getAddonsList())) {
							if("NIL".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "DepreciationWaiverClause";
							} else if("EMI".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "EMIProtectorCover";
							} else if("LOI".equalsIgnoreCase(prevPolicyAddon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(addOnsOptedInPreviousPolicy)) {
									addOnsOptedInPreviousPolicy += ",";
								}
								addOnsOptedInPreviousPolicy += "LossofIncomeCover";
							}
						}
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAddOnsOptedInPreviousPolicy(addOnsOptedInPreviousPolicy);
					}
				}
			}

			if(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null && miblQuoteDto.getMiblQuoteRequest().getDiscountDetails() != null) {
				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("NA");
					} else {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() == null || miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer());
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() != null && !miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer() == null || miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer().isEmpty() || "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer())) && (miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer() != null && !miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer().isEmpty() && !"0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer()))) {
					if("0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("20".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("0");
					} else if("25".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("20");
					} else if("35".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("25");
					} else if("45".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("35");
					} else if("50".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getNCBcarryforwardPer())) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious("45");
					} else {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
					}
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNcbprevious(null);
				}
			}

			miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleManufacturerName("MAHINDRA");

			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails()) != null) {
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType()) && "PVT".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("Private");
				} else if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType()) && "PUB".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getCarrierType())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("Commercial");
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setUsageType("");
				}
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleModelCode(latestHashMap.get("vehicleModelCode"));
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setChassisNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setYearOfManufacture(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getYearOfManufacture());
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setRtoName(latestHashMap.get("rtoName"));
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getProposerDetails().setInsurerState(latestHashMap.get("insurerState"));
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getProposerDetails().setInsuredState(latestHashMap.get("insuredState"));
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()) && "N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType())) {
					try {
						Date regDate = new Date();
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegistrationDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				} else {
					try {
						Date regDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleInvoiceDate());
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegistrationDate(destFormat.format(regDate));
					} catch (Exception e) {
						log.error(e.getMessage(), e);
					}
				}
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setRegistrationNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationNo());
			}

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && miblQuoteDto.getMiblQuoteRequest().getIdvDetails() != null && !miblQuoteDto.getMiblQuoteRequest().getIdvDetails().isEmpty() && miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0) != null) {

				double vehicleIdv = StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV())) : 0;
				double bodyIdv = StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBodyIDV()) ? (Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBodyIDV())) : 0;
				double oemIdv = vehicleIdv + bodyIdv;

				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setOemIdv(oemIdv != 0 ? oemIdv : null);

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("InBuilt");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				} else if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted()) && "0".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted())) {
					if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) && Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue()) > 0) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("Yes");
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("ADD ON");
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) ? (miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getBifuelKitIDV()) : "");
					} else {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("No");
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("");
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
					}
				} else {
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setIsBiFuelKit("");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setTypeOfBiFuelKit("");
					miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setAddonValue("");
				}

				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()) != 0) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCover_elec_acc("Yes");

						com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails electronicAccessoriesDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails();
						electronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getElectricAccIDV()));
						List<com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails> listOfElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessoriesDetails>();
						listOfElectronicAccessoriesDetails.add(electronicAccessoriesDetails);
						com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessories electricalAccessories = new com.xerago.rsa.dto.goodsandpassengercaryying.request.ElectricalAccessories();
						electricalAccessories.setElectronicAccessoriesDetails(listOfElectronicAccessoriesDetails);

						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setElectricalAccessories(electricalAccessories);
					}
				}
				if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV())) {
					if(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()) != 0) {
						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCover_non_elec_acc("Yes");

						com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails nonElectronicAccessoriesDetails = new com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails();
						nonElectronicAccessoriesDetails.setValue(Long.parseLong(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getNonElectricAccIDV()));
						List<com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails> listOfNonElectronicAccessoriesDetails = new ArrayList<com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessoriesDetails>();
						listOfNonElectronicAccessoriesDetails.add(nonElectronicAccessoriesDetails);
						com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessories nonElectricalAccessories = new com.xerago.rsa.dto.goodsandpassengercaryying.request.NonElectricalAccessories();
						nonElectricalAccessories.setNonelectronicAccessoriesDetails(listOfNonElectronicAccessoriesDetails);

						miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setNonElectricalAccesories(nonElectricalAccessories);
					}
				}
			}

			if((miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null) && (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType() != null) && ("I".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType()))) {
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Individual");
			} else {
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setVehicleRegisteredInTheNameOf("Company");
				miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setCompanyNameForCar("Dummy");
			}

			//ADDONS
			if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
					for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
						if("NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
							miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getVehicleDetails().setDepreciationWaiver("on");
						} else if("EMI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						} else if("LOI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						}
					}
				}
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto d2cIntegrationApi(MIBLQuoteDto miblQuoteDto) {
		try {
			//List of error messages for which ReHit to D2C API must happen.
			List<String> listOfErrMsgsForReHit = new ArrayList<String>();
			listOfErrMsgsForReHit.add("Failed to process the Quote Request");
			listOfErrMsgsForReHit.add("UNABLE TO PROCESS REQUEST");
			listOfErrMsgsForReHit.add("Premium Calculated Failed");
			listOfErrMsgsForReHit.add("Premium Calculated Failure");
			ObjectMapper mapper = new ObjectMapper();
			RestTemplate restTemplate = new RestTemplate();

			String jsonString = null;

			String url = "";
			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				url = miblProps.getD2cIntegrationPrivateCarQuoteUrl();
				jsonString = mapper.writeValueAsString(miblQuoteDto.getPrivateCarCalculatePremiumRequest());
			} else if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				url = miblProps.getD2cIntegrationGCVQuoteUrl();
				jsonString = mapper.writeValueAsString(miblQuoteDto.getGoodsCarryingCalculatePremiumRequest());
			} else if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				url = miblProps.getD2cIntegrationMISQuoteUrl();
				jsonString = mapper.writeValueAsString(miblQuoteDto.getGoodsCarryingCalculatePremiumRequest());
			} else if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				url = miblProps.getD2cIntegrationPCVQuoteUrl();
				jsonString = mapper.writeValueAsString(miblQuoteDto.getPassengerCarryingCalculatePremiumRequest());
			}

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(jsonString, headers);

			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {

				int initializer = 1;
				do {
					miblQuoteDto.setD2CAttempts(initializer);
					miblQuoteDto.setD2cIntegrationRequestTime(LocalDateTime.now());
					ResponseEntity<com.xerago.rsa.dto.privatecar.response.PremiumDetails> premiumDetailsResponse = null;
					try {
						premiumDetailsResponse = restTemplate.exchange(url, HttpMethod.POST, entity, com.xerago.rsa.dto.privatecar.response.PremiumDetails.class);
					} catch(Exception ex) {
						log.error("Exception occurred while D2C Integration == > " + ex.getMessage(), ex);
					}
					miblQuoteDto.setD2cIntegrationResponseTime(LocalDateTime.now());
				if(premiumDetailsResponse != null) {
					if(!"S-0002".equalsIgnoreCase(premiumDetailsResponse.getBody().getStatus().getStatusCode())) {
						miblQuoteDto.setPrivateCarPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg(premiumDetailsResponse.getBody().getStatus().getMessage());
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks(premiumDetailsResponse.getBody().getStatus().getMessage());
					} else {
						miblQuoteDto.setPrivateCarPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg("");
					}
				} else {
					miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request");
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request");
				}
				initializer += 1;
				} while(initializer <= 3 && org.apache.commons.lang3.StringUtils.isNotBlank(miblQuoteDto.getD2cErrMsg()) && listOfErrMsgsForReHit.contains(miblQuoteDto.getD2cErrMsg()));
				

			} else if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {

				int initializer = 1;
				do {
					miblQuoteDto.setD2CAttempts(initializer);
					miblQuoteDto.setD2cIntegrationRequestTime(LocalDateTime.now());
					ResponseEntity<com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails> premiumDetailsResponse = null;
					try {
						premiumDetailsResponse = restTemplate.exchange(url, HttpMethod.POST, entity, com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails.class);
					} catch(Exception ex) {
						log.error("Exception occurred while D2C Integration == > " + ex.getMessage(), ex);
					}
					miblQuoteDto.setD2cIntegrationResponseTime(LocalDateTime.now());
				if(premiumDetailsResponse != null) {
					if(!"S-0002".equalsIgnoreCase(premiumDetailsResponse.getBody().getStatus().getStatusCode())) {
						miblQuoteDto.setGoodsCarryingPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg(premiumDetailsResponse.getBody().getStatus().getMessage());
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks(premiumDetailsResponse.getBody().getStatus().getMessage());
					} else {
						miblQuoteDto.setGoodsCarryingPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg("");
					}
				} else {
					miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request");
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request");
				}
				initializer += 1;
			} while(initializer <= 3 && org.apache.commons.lang3.StringUtils.isNotBlank(miblQuoteDto.getD2cErrMsg()) && listOfErrMsgsForReHit.contains(miblQuoteDto.getD2cErrMsg()));

			} else if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {

				int initializer = 1;
				do {
					miblQuoteDto.setD2CAttempts(initializer);
					miblQuoteDto.setD2cIntegrationRequestTime(LocalDateTime.now());
					ResponseEntity<com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails> premiumDetailsResponse = null;
					try {
						premiumDetailsResponse = restTemplate.exchange(url, HttpMethod.POST, entity, com.xerago.rsa.dto.goodsandpassengercaryying.response.PremiumDetails.class);
					} catch(Exception ex) {
						log.error("Exception occurred while D2C Integration == > " + ex.getMessage(), ex);
					}
					miblQuoteDto.setD2cIntegrationResponseTime(LocalDateTime.now());
				if(premiumDetailsResponse != null) {
					if(!"S-0002".equalsIgnoreCase(premiumDetailsResponse.getBody().getStatus().getStatusCode())) {
						miblQuoteDto.setPassengerCarryingPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg(premiumDetailsResponse.getBody().getStatus().getMessage());
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
						miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks(premiumDetailsResponse.getBody().getStatus().getMessage());
					} else {
						miblQuoteDto.setPassengerCarryingPremiumDetails(premiumDetailsResponse.getBody());
						miblQuoteDto.setD2cErrMsg("");
					}
				} else {
					miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request");
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request");
				}
				initializer += 1;
			} while(initializer <= 3 && org.apache.commons.lang3.StringUtils.isNotBlank(miblQuoteDto.getD2cErrMsg()) && listOfErrMsgsForReHit.contains(miblQuoteDto.getD2cErrMsg()));

			}

		} catch(Exception e) {
			log.error("Exception occurred while D2C Integration == > " + e.getMessage(), e);
			miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request at D2C");
			miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
			miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request");
		}

		return miblQuoteDto;
	}

	private MIBLQuoteDto mapPrivateCarD2CResponseToMiblResponse(MIBLQuoteDto miblQuoteDto) {
		try {
			//Map Private Car D2C Response To Mibl Response

			DecimalFormat df = new DecimalFormat("#.##");

			if(miblQuoteDto.getPrivateCarPremiumDetails().getData() == null) {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed");
			} else {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getQuoteId()) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getQuoteId()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(1);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) ? (miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("");

				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setRtoZoneCode(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) : "");
				OdPremTenureWiseDetails odPremTenureWiseDetails = new OdPremTenureWiseDetails();
				List<OdPremTenureWiseDetails> odPremTenureWiseDetailsList = new ArrayList<OdPremTenureWiseDetails>();
				odPremTenureWiseDetailsList.add(odPremTenureWiseDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setOdPremTenureWise(odPremTenureWiseDetailsList);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTenure(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure()) ? (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOverturnCover(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt23Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt33Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt34Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt35Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt43Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt44Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTelematics_ODDiscPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonDiscountPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBreakinLoadingPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setLtDiscountPercentage(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTariffRate(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getTariffRate()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getTariffRate()) * (100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOdDiscPer(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getFinalDiscount()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getFinalDiscount()) * (-100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setCompDeductibles(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getCompDeductible()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getCompDeductible())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbAmount(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNoClaimBonus()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNoClaimBonus())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setHandicapDisPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getPhysicallyChallenged()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getPhysicallyChallenged())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setGeogaphicExtnPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAntiTheftDiscAmount(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getAntiTheftDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getAntiTheftDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVoluntaryDisc(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getVoluntaryDeductable()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getVoluntaryDeductable())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAaDiscAmount(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getAutomobileAssociationDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getAutomobileAssociationDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbPer(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSysNcb()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSysNcb())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalOverturnCover(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);

				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBasicTPL(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBifuelTPpremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getBiFuelKitCng()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getBiFuelKitCng())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setGeographicExtnTPPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getTpGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getTpGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremPaidDriver(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getPaCoverToPaidDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getPaCoverToPaidDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremOwnerDriver(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremUnnamedPerson(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getUnnamedPassengrs()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getUnnamedPassengrs())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlPaidDrivPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getToPaidDrivers()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getToPaidDrivers())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlOtherEmpPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getToEmployeses()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getToEmployeses())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setExtTPPD(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt34TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt45TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt46TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremConductor(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremCleaner(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremHelper(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPillionRider(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverUnnamedDriver(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlCleanerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlConductorPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlHelperPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlUnnamedPassPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlNFPPPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalTP((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP()));
				Long paTotalPremium = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaTotalPremium(paTotalPremium);
				Long totalLegalLiability = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium())+ (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlUnnamedPassPremium());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalLegalLiability(totalLegalLiability);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setNetLiabilityPremiumB(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getTotalLiabilityPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getLiability().getTotalLiabilityPremium())) : 0);

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTotalPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getPackagePremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getPackagePremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGrossPremium(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getGrossPremium()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getGrossPremium()))) : 0);

				double sGst = StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSgst()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSgst()))) : 0;
				double utGst = StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getUtgst()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getUtgst()))) : 0;
				if(sGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(sGst);
				} else if(utGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(utGst);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstAmount(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getCgst()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getCgst()))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstAmount(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getIgst()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getIgst()))) : 0);
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(9.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(0.0);
				}
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(9.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(0.0);
				}
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(18.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTPer(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTPer(0.0);

				//ADDONS
				List<AddonsPremiumDetails> listOfAddonsPremiumDetails = new ArrayList<AddonsPremiumDetails>();
				if(miblQuoteDto != null && miblQuoteDto.getMiblQuoteRequest() != null && miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null && miblQuoteDto.getPrivateCarPremiumDetails() != null && miblQuoteDto.getPrivateCarPremiumDetails().getData() != null && miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons() != null && miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
						boolean isVehicleReplacementCoverAdded = false;
						for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
							if(StringUtils.isNotBlank(addon.get("AddonCode")) && "NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getNilDepSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getNilDepSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getDepreciationWaiver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getDepreciationWaiver())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("DEPRECIATION_WAIVER");
									addonDtl.setAddonName("DEPRECIATION_WAIVER");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "CON".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getConsumableCoverSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getConsumableCoverSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getConsumableCover()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getConsumableCover())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("CONSUMABLE");
									addonDtl.setAddonName("CONSUMABLE");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getConsumableCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "ENG".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEngineProtectorSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEngineProtectorSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEngineProtector()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEngineProtector())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("ENGINE_PROTECTOR");
									addonDtl.setAddonName("ENGINE_PROTECTOR");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getAggravationFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "BAT".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEvProtectionSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEvProtectionSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEvProtectionCoverPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEvProtectionCoverPremium())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("BATTERY_COVER");
									addonDtl.setAddonName("BATTERY_COVER");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEvProtectionCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "TYC".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getTyreCoverSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getTyreCoverSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTyreCover()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getTyreCover())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("TYRE_COVER");
									addonDtl.setAddonName("TYRE_COVER");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getTyreCoverClauseCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "KEY".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getKeyReplacementSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getKeyReplacementSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getKeyReplacement()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getKeyReplacement())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("KEY_REPLACEMENT");
									addonDtl.setAddonName("KEY_REPLACEMENT");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getKeyReplacementCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "PBG".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getLossOfBaggageSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getLossOfBaggageSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getLossOfBaggage()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getLossOfBaggage())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("LOSS_OF_BAGGAGE");
									addonDtl.setAddonName("LOSS_OF_BAGGAGE");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getLossOfBaggageFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && ("RTI".equalsIgnoreCase(addon.get("AddonCode")) || "NVR".equalsIgnoreCase(addon.get("AddonCode"))) && !isVehicleReplacementCoverAdded) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getVehicleReplacementSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getVehicleReplacementSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode("RTI");
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getVehicleReplacementCover()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getVehicleReplacementCover())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("VEHICLE_REPLACEMENT_COVER");
									addonDtl.setAddonName("VEHICLE_REPLACEMENT_COVER");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getVehicleReplacementCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
								isVehicleReplacementCoverAdded = true;
							} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "EME".equalsIgnoreCase(addon.get("AddonCode"))) {
								if(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEmergencyMedicalExpensesCoverSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getEmergencyMedicalExpensesCoverSelected())) {
									AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
									addonDtl.setAddonCode(addon.get("AddonCode"));
									addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEmergencyMedicalExpensesCover()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getEmergencyMedicalExpensesCover())) : 0);
									addonDtl.setIsPackage("0");
									addonDtl.setPackageName("EMERGENCY_MEDICAL_EXPENSES_COVER");
									addonDtl.setAddonName("EMERGENCY_MEDICAL_EXPENSES_COVER");
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverUIN()) : "");
									addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverCalcOn()) : "");
									addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverRate())).setScale(5) : 0);
									addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getEmergencyMedicalExpensesCoverFixedAmt()) : 0);
									if((addonDtl.getFixedAmt().doubleValue()) > 0) {
										addonDtl.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl);
								}
							}
						}
						//RSA & LAC
						if((miblQuoteDto.isHasRSA() || miblQuoteDto.isHasLAC()) && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getRoadSideAssistanceSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddons().getRoadSideAssistanceSelected())) {
							if(miblQuoteDto.isHasRSA() && miblQuoteDto.isHasLAC()) {
								double rsa_lac_prm = StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getRoadSideAssistanceCover()) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getRoadSideAssistanceCover()) : 0;
								double maintainedRSAPremium = StringUtils.isNotBlank(miblQuoteDto.getMaintainedRSAPremium()) ? Double.parseDouble(miblQuoteDto.getMaintainedRSAPremium()) : 0;
								double maintainedLACPremium = StringUtils.isNotBlank(miblQuoteDto.getMaintainedLACPremium()) ? Double.parseDouble(miblQuoteDto.getMaintainedLACPremium()) : 0;

								if(rsa_lac_prm == (maintainedRSAPremium + maintainedLACPremium)) {
									double rsa_prm = rsa_lac_prm - maintainedLACPremium;
									double lac_prm = rsa_lac_prm - maintainedRSAPremium;
									AddonsPremiumDetails addonDtl_1 = new AddonsPremiumDetails();
									AddonsPremiumDetails addonDtl_2 = new AddonsPremiumDetails();
									addonDtl_1.setAddonPremAmt(Math.round(rsa_prm));
									addonDtl_1.setAddonRate(addonDtl_1.getAddonPremAmt());
									addonDtl_2.setAddonPremAmt(Math.round(lac_prm));
									addonDtl_2.setAddonRate(addonDtl_2.getAddonPremAmt());

									addonDtl_1.setAddonCode("RSA");
									addonDtl_1.setIsPackage("0");
									addonDtl_1.setPackageName("ROADSIDE_ASSISTANCE_COVER");
									addonDtl_1.setAddonName("ROADSIDE_ASSISTANCE_COVER");
									if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
										addonDtl_1.setUin(miblProps.getAddonRsaUinPackagePolicy());
									} else if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
										addonDtl_1.setUin(miblProps.getAddonRsaUinOdOnlyPolicy());
									} else {
										addonDtl_1.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverUIN()) : "");
									}
									addonDtl_1.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverCalcOn()) : "");
									addonDtl_1.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverFixedAmt()) : 0);
									if((addonDtl_1.getFixedAmt().doubleValue()) > 0) {
										addonDtl_1.setAddonRate(0);
									}

									addonDtl_2.setAddonCode("LAC");
									addonDtl_2.setIsPackage("0");
									addonDtl_2.setPackageName("LEGAL_ASSISTANCE_COVER");
									addonDtl_2.setAddonName("LEGAL_ASSISTANCE_COVER");
									addonDtl_2.setUin(addonDtl_1.getUin());
									addonDtl_2.setCalculatedOn(addonDtl_1.getCalculatedOn());
									addonDtl_2.setFixedAmt(addonDtl_1.getFixedAmt());
									if((addonDtl_2.getFixedAmt().doubleValue()) > 0) {
										addonDtl_2.setAddonRate(0);
									}

									listOfAddonsPremiumDetails.add(addonDtl_1);
									listOfAddonsPremiumDetails.add(addonDtl_2);
								}
							} else if(miblQuoteDto.isHasRSA() || miblQuoteDto.isHasLAC()) {
								AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();

								if(miblQuoteDto.isHasRSA()) {
									addonDtl.setAddonCode("RSA");
									addonDtl.setPackageName("ROADSIDE_ASSISTANCE_COVER");
									addonDtl.setAddonName("ROADSIDE_ASSISTANCE_COVER");
								} else if(miblQuoteDto.isHasLAC()) {
									addonDtl.setAddonCode("LAC");
									addonDtl.setPackageName("LEGAL_ASSISTANCE_COVER");
									addonDtl.setAddonName("LEGAL_ASSISTANCE_COVER");
								}
								addonDtl.setIsPackage("0");
								addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getRoadSideAssistanceCover()) ? Math.round(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getOdPremium().getRoadSideAssistanceCover())) : 0);
								if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
									addonDtl.setUin(miblProps.getAddonRsaUinPackagePolicy());
								} else if(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType()) && "O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
									addonDtl.setUin(miblProps.getAddonRsaUinOdOnlyPolicy());
								} else {
									addonDtl.setUin((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverUIN())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverUIN()) : "");
								}
								addonDtl.setCalculatedOn((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverCalcOn())) ? (miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverCalcOn()) : "");
								addonDtl.setAddonRate((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverRate())).setScale(5) : 0);
								addonDtl.setFixedAmt((miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPrivateCarPremiumDetails().getData().getSelectedAddonRates().getRoadSideAssistanceCoverFixedAmt()) : 0);
								if((addonDtl.getFixedAmt().doubleValue()) > 0) {
									addonDtl.setAddonRate(0);
								}

								listOfAddonsPremiumDetails.add(addonDtl);
							}
						}
					}
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonsPremium(listOfAddonsPremiumDetails);
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto mapGoodsCarryingD2CResponseToMiblResponse(MIBLQuoteDto miblQuoteDto) {
		try {
			//Map Goods Carrying Vehicle (or) Miscellaneous Vehicle D2C Response To Mibl Response

			DecimalFormat df = new DecimalFormat("#.##");

			if(miblQuoteDto.getGoodsCarryingPremiumDetails().getData() == null) {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed");
			} else {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getQuoteId()) ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getQuoteId()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(1);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) ? (miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("");

				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setRtoZoneCode(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) : "");
				OdPremTenureWiseDetails odPremTenureWiseDetails = new OdPremTenureWiseDetails();
				List<OdPremTenureWiseDetails> odPremTenureWiseDetailsList = new ArrayList<OdPremTenureWiseDetails>();
				odPremTenureWiseDetailsList.add(odPremTenureWiseDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setOdPremTenureWise(odPremTenureWiseDetailsList);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTenure(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure()) ? (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOverturnCover(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getOverturningPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getOverturningPremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setHandicapDisPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt33Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt35Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt43Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt44Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVoluntaryDisc(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAaDiscAmount(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAntiTheftDiscAmount(0l);
				List<AddonsPremiumDetails> listOfAddonsPremiumDetails = new ArrayList<AddonsPremiumDetails>();
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonsPremium(listOfAddonsPremiumDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTelematics_ODDiscPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonDiscountPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBreakinLoadingPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setLtDiscountPercentage(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTariffRate(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getTariffRate()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getTariffRate()) * (100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOdDiscPer(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getFinalDiscount()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getFinalDiscount()) * (-100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setGeogaphicExtnPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt23Premium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTyreMudguard()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTyreMudguard())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt34Premium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getUsageOfCommercialandPrivatePurposeOd()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getUsageOfCommercialandPrivatePurposeOd())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAntiTheftDiscAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getAntiTheftDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getAntiTheftDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbPer(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSysNcb()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSysNcb())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNoClaimBonus()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNoClaimBonus())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setCompDeductibles(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCompDeductible()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCompDeductible())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalOverturnCover(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getOverturningPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getOverturningPremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);

				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBasicTPL(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBifuelTPpremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getBiFuelKitCng()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getBiFuelKitCng())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setGeographicExtnTPPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTpGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTpGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setExtTPPD(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTppdStatutoryDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTppdStatutoryDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremPaidDriver(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getPaCoverToPaidDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getPaCoverToPaidDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremOwnerDriver(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremUnnamedPerson(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUnnamedPassengrs()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUnnamedPassengrs())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlPaidDrivPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getToPaidDrivers()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getToPaidDrivers())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlNFPPPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getNfppToNonEmployees()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getNfppToNonEmployees())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt34TP(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUsageOfCommercialandPrivatePurposeTp()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getUsageOfCommercialandPrivatePurposeTp())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt46TP(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getLegalliability_to_passengers()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getLegalliability_to_passengers())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt45TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremConductor(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremCleaner(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremHelper(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPillionRider(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverUnnamedDriver(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlCleanerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlConductorPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlHelperPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlOtherEmpPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlUnnamedPassPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalTP((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP()));
				Long paTotalPremium = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaTotalPremium(paTotalPremium);
				Long totalLegalLiability = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium())+ (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlUnnamedPassPremium());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalLegalLiability(totalLegalLiability);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setNetLiabilityPremiumB(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTotalLiabilityPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getLiability().getTotalLiabilityPremium())) : 0);

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTotalPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getPackagePremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getPackagePremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGrossPremium(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getGrossPremium()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getGrossPremium()))) : 0);

				double sGst = StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getsGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getsGST()))) : 0;
				double utGst = StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtGST()))) : 0;
				if(sGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(sGst);
				} else if(utGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(utGst);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getcGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getcGST()))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getiGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getiGST()))) : 0);

				double tpSGst = StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getsGST_Tp()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getsGST_Tp()))) : 0;
				double tpUtGst = StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtGST_Tp()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtGST_Tp()))) : 0;
				if(tpSGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTAmount(tpSGst);
				} else if(tpUtGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTAmount(tpUtGst);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTAmount(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getcGST_Tp()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getcGST_Tp()))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTAmount(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getiGST_Tp()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getiGST_Tp()))) : 0);

				if(miblQuoteDto != null && miblQuoteDto.getMiblQuoteRequest() != null && miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) && "GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {

					if(sGst != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSgstODRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSgstODRate().doubleValue()) : 0.0);
					} else if(utGst != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtgstODRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtgstODRate().doubleValue()) : 0.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(0.0);
					}
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCgstODRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCgstODRate().doubleValue()) : 0.0);
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getIgstODRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getIgstODRate().doubleValue()) : 0.0);

					if(tpSGst != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSgstTPRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSgstTPRate().doubleValue()) : 0.0);
					} else if(tpUtGst != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtgstTPRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getUtgstTPRate().doubleValue()) : 0.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(0.0);
					}
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCgstTPRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getCgstTPRate().doubleValue()) : 0.0);
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTPer(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getIgstTPRate() != null ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getIgstTPRate().doubleValue()) : 0.0);

				} else {
					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(9.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(0.0);
					}
					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(9.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(0.0);
					}
					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(18.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(0.0);
					}

					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpSGSTAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(6.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(0.0);
					}
					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpCGSTAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTPer(6.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTPer(0.0);
					}
					if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTpIGSTAmount() != 0) {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTPer(12.0);
					} else {
						miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTPer(0.0);
					}
				}

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessAmount(0.0);
			}

			//ADDONS
			List<AddonsPremiumDetails> listOfAddonsPremiumDetails = new ArrayList<AddonsPremiumDetails>();
			if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null && miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddons() != null && miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium() != null) {
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
					for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
						if(StringUtils.isNotBlank(addon.get("AddonCode")) && "NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
							if(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddons().getNilDepSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddons().getNilDepSelected())) {
								AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
								addonDtl.setAddonCode(addon.get("AddonCode"));
								addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getDepreciationWaiver()) ? Math.round(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getOdPremium().getDepreciationWaiver())) : 0);
								addonDtl.setIsPackage("0");
								addonDtl.setPackageName("DEPRECIATION_WAIVER");
								addonDtl.setAddonName("DEPRECIATION_WAIVER");
								addonDtl.setUin((miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN())) ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN()) : "");
								addonDtl.setCalculatedOn((miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn())) ? (miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn()) : "");
								addonDtl.setAddonRate((miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())).setScale(5) : 0);
								addonDtl.setFixedAmt((miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getGoodsCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt()) : 0);
								if((addonDtl.getFixedAmt().doubleValue()) > 0) {
									addonDtl.setAddonRate(0);
								}

								listOfAddonsPremiumDetails.add(addonDtl);
							}
						} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "EMI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "LOI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						}
					}
				}
			}
			miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonsPremium(listOfAddonsPremiumDetails);
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private MIBLQuoteDto mapPassengerCarryingD2CResponseToMiblResponse(MIBLQuoteDto miblQuoteDto) {
		try {
			//Map Passenger Carrying Vehicle D2C Response To Mibl Response

			DecimalFormat df = new DecimalFormat("#.##");

			if(miblQuoteDto.getPassengerCarryingPremiumDetails().getData() == null) {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(0);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto("");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed");
			} else {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) ? (miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getQuoteId()) ? (miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getQuoteId()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus(1);
				try {
					Date processedDate = srcFormat_1.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[0]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedDate(destFormat.format(processedDate));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				try {
					Date processedTime = srcFormat_2.parse((String.valueOf(miblQuoteDto.getD2cIntegrationRequestTime())).split("T")[1]);
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setProcessedTime(destFormat_1.format(processedTime));
				} catch (ParseException e) {
					log.error(e.getMessage(), e);
				}
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) ? (miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate()) : "");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("");

				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setRtoZoneCode(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode()) : "");
				OdPremTenureWiseDetails odPremTenureWiseDetails = new OdPremTenureWiseDetails();
				List<OdPremTenureWiseDetails> odPremTenureWiseDetailsList = new ArrayList<OdPremTenureWiseDetails>();
				odPremTenureWiseDetailsList.add(odPremTenureWiseDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setOdPremTenureWise(odPremTenureWiseDetailsList);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTenure(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure()) ? (Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getTenure())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOverturnCover(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setHandicapDisPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt33Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt35Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt44Premium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVoluntaryDisc(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAaDiscAmount(0l);
				List<AddonsPremiumDetails> listOfAddonsPremiumDetails = new ArrayList<AddonsPremiumDetails>();
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonsPremium(listOfAddonsPremiumDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTelematics_ODDiscPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonDiscountPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBreakinLoadingPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setLtDiscountPercentage(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setTariffRate(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getTariffRate()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getTariffRate()) * (100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOdDiscPer(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getFinalDiscount()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getFinalDiscount()) * (-100))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbAmount(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNoClaimBonus()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNoClaimBonus())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setGeogaphicExtnPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt23Premium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTyreMudguard()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTyreMudguard())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt34Premium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getUsageOfCommercialandPrivatePurposeOd()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getUsageOfCommercialandPrivatePurposeOd())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setImt43Premium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTheftConversionRisk()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTheftConversionRisk())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAntiTheftDiscAmount(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getAntiTheftDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getAntiTheftDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setCompDeductibles(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getCompDeductible()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getCompDeductible())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbPer(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSysNcb()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSysNcb())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalVehiclePremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalTrailerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalOverturnCover(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNonElectricAccPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getNonElectricalAccessories())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalBifuelKitPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getBiFuelKit())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setTotalNetODpremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getTotalOdPremium())) : 0);

				Long llUnnamedPassPremium = StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getLegalliability_to_passengers()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getLegalliability_to_passengers())) : 0;
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBasicTPL(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBasicTPL((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL()) + llUnnamedPassPremium);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBifuelTPpremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getBiFuelKitCng()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getBiFuelKitCng())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setGeographicExtnTPPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTpGeoExtension()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTpGeoExtension())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setExtTPPD(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTppdStatutoryDiscount()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTppdStatutoryDiscount())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremPaidDriver(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getPaCoverToPaidDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getPaCoverToPaidDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremOwnerDriver(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremUnnamedPerson(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUnnamedPassengrs()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUnnamedPassengrs())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlPaidDrivPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getToPaidDrivers()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getToPaidDrivers())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlNFPPPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getNfppToNonEmployees()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getNfppToNonEmployees())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt34TP(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUsageOfCommercialandPrivatePurposeTp()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getUsageOfCommercialandPrivatePurposeTp())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt45TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setImt46TP(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremConductor(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremCleaner(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremHelper(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPillionRider(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverUnnamedDriver(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlCleanerPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlConductorPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlHelperPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlUnnamedPassPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setLlOtherEmpPremium(0l);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalTP((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP()));
				Long paTotalPremium = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaTotalPremium(paTotalPremium);
				Long totalLegalLiability = (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalLegalLiability(totalLegalLiability);
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setNetLiabilityPremiumB(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTotalLiabilityPremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getLiability().getTotalLiabilityPremium())) : 0);

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTotalPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getPackagePremium()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getPackagePremium())) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGrossPremium(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getGrossPremium()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getGrossPremium()))) : 0);

				double sGst = StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getsGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getsGST()))) : 0;
				double utGst = StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getUtGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getUtGST()))) : 0;
				if(sGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(sGst);
				} else if(utGst != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(utGst);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstAmount(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstAmount(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getcGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getcGST()))) : 0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstAmount(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getiGST()) ? Double.parseDouble(df.format(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getiGST()))) : 0);
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(9.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setSgstPer(0.0);
				}
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(9.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setCgstPer(0.0);
				}
				if(miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != null && miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount() != 0) {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(18.0);
				} else {
					miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setIgstPer(0.0);
				}
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessPer(0l);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGstCessAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTPer(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpSGSTAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTPer(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpCGSTAmount(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTPer(0.0);
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setTpIGSTAmount(0.0);

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().setGrossPremium((miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getTotalPremium()) + (miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getSgstAmount()) + (miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getCgstAmount()) + (miblQuoteDto.getMiblQuoteResponse().getTotalPremiumAndGST().getIgstAmount()));
			}

			//ADDONS
			List<AddonsPremiumDetails> listOfAddonsPremiumDetails = new ArrayList<AddonsPremiumDetails>();
			if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null && miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddons() != null && miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium() != null) {
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
					for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
						if(StringUtils.isNotBlank(addon.get("AddonCode")) && "NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
							if(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddons().getNilDepSelected()) && "Yes".equalsIgnoreCase(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddons().getNilDepSelected())) {
								AddonsPremiumDetails addonDtl = new AddonsPremiumDetails();
								addonDtl.setAddonCode(addon.get("AddonCode"));
								addonDtl.setAddonPremAmt(StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getDepreciationWaiver()) ? Math.round(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getOdPremium().getDepreciationWaiver())) : 0);
								addonDtl.setIsPackage("0");
								addonDtl.setPackageName("DEPRECIATION_WAIVER");
								addonDtl.setAddonName("DEPRECIATION_WAIVER");
								addonDtl.setUin((miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN())) ? (miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverUIN()) : "");
								addonDtl.setCalculatedOn((miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn())) ? (miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverCalcOn()) : "");
								addonDtl.setAddonRate((miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())) ? BigDecimal.valueOf(Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverRate())).setScale(5) : 0);
								addonDtl.setFixedAmt((miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates() != null && StringUtils.isNotBlank(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt())) ? Double.parseDouble(miblQuoteDto.getPassengerCarryingPremiumDetails().getData().getSelectedAddonRates().getDepreciationWaiverFixedAmt()) : 0);
								if((addonDtl.getFixedAmt().doubleValue()) > 0) {
									addonDtl.setAddonRate(0);
								}

								listOfAddonsPremiumDetails.add(addonDtl);
							}
						} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "EMI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						} else if(StringUtils.isNotBlank(addon.get("AddonCode")) && "LOI".equalsIgnoreCase(addon.get("AddonCode"))) {
							//
						}
					}
				}
			}
			miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAddonsPremium(listOfAddonsPremiumDetails);
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	@SuppressWarnings("unchecked")
	public String blockPolicyIssuanceAtProposal(String[] delimitedInputString, int pLen, int vLen, String[] defPar, String[] defParNew) {
		String errMsg = "";
		try {
			Map<String, String> hMap = new HashMap<String, String>();
			if((pLen != 0) && (vLen != 0) && (pLen == vLen)) {
				for(int i = 0; i < defPar.length; i++) {
					hMap.put(defPar[i], delimitedInputString[i]);
				}
			} else {
				for(int i = 0; i < defParNew.length; i++) {
					hMap.put(defParNew[i], delimitedInputString[i]);
				}
			}

			List<String> columnsList = miblWebServiceDao.queryForList(MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_1);
			if(columnsList == null || columnsList.isEmpty() || columnsList.size() <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error occurred while validating the Transaction Id: '"+ delimitedInputString[5] +"'.");
				return errMsg = "Error";
			}

			Object[] obj = new Object[columnsList.size() + 4];

			String query = "";
			String key = "";
			String valueQuery = " values (";
			String insertQuery = "INSERT into OEM_MIBL_INS_TEMP (";

			for(int j = 0; j < columnsList.size(); ++j) {
				key = columnsList.get(j);
				obj[j] = hMap.get(key);
				insertQuery += key + ",";
				valueQuery += "?,";
			}

			obj[columnsList.size()] = "";
			obj[columnsList.size() + 1] = "";
			obj[columnsList.size() + 2] = "";
			obj[columnsList.size() + 3] = "";

			for(int j = 0; j < obj.length; ++j) {
				if(obj[j] == null) {
					obj[j] = "";
				}
			}

			insertQuery += "REQUEST_TIME,PROPOSAL_NO,POLICYNO,STATUS)";
			valueQuery += "?,?,?,?)";
			query = insertQuery + valueQuery;

			String tempQry = "SELECT COUNT(*) FROM OEM_MIBL_INS_TEMP WHERE TRANSACTIONID = '" + delimitedInputString[5] + "'";
			List<String> tempResultList = miblWebServiceDao.queryForList(tempQry);
			if(tempResultList != null && !tempResultList.isEmpty() && Integer.parseInt(String.valueOf(tempResultList.get(0))) > 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error === The given Transaction Id: '"+ delimitedInputString[5] +"' is already in process.");
				return errMsg = "Error";
			} else if(tempResultList != null && !tempResultList.isEmpty() && Integer.parseInt(String.valueOf(tempResultList.get(0))) <= 0) {
				//proceed for validation
			} else {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error occurred while validating the Transaction Id: '"+ delimitedInputString[5] +"'.");
				return errMsg = "Error";
			}

			int j = miblWebServiceDao.persistQryInfo(query, obj);
			if(j <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Failed to insert the given Proposal Details with Transaction Id: '"+ delimitedInputString[5] +"' in the OEM_MIBL_INS_TEMP table.");
				return errMsg = "Error";
			}

			String auditObservationsErrMsg = miblWebServiceDao.auditObservationsValidation(delimitedInputString[5], "Proposal");
			if(org.apache.commons.lang3.StringUtils.isNotBlank(auditObservationsErrMsg)) {
				errMsg = auditObservationsErrMsg;
			}

			//Delete from Temp Table
			int isTransactionIdDeletedFromTempTable = miblWebServiceDao.deleteTransactionIdFromTempTable(delimitedInputString[5], "Blocking the Policy issuance based on observations identified by Audit team");
			if(isTransactionIdDeletedFromTempTable <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Failed to delete the given Transaction Id: '"+ delimitedInputString[5] +"' from the OEM_MIBL_INS_TEMP table.");
			}
		} catch(Exception e) {
			log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Exception occurred while validating the Transaction Id: '"+ delimitedInputString[5] +"' ===> " + e.getMessage(), e);
			errMsg = "Error";
		}
		return errMsg;
	}

	@SuppressWarnings("unchecked")
	public String blockPolicyIssuanceAtPayment(String[] delimitedInputString, String[] defPar) {
		String errMsg = "";
		try {

			Map<String, String> hMap = new HashMap<String, String>();
			for (int i = 0; i < defPar.length; i++) {
				hMap.put(defPar[i], delimitedInputString[i]);
			}

			List<Object[]> columnsList = miblWebServiceDao.fetchTwoDimensionalData(MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_5);
			if(columnsList == null || columnsList.isEmpty() || columnsList.size() <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error occurred while validating the Ins Policy No: '"+ delimitedInputString[0] +"'.");
				return errMsg = "Error";
			}

			Object[] obj = new Object[columnsList.size() + 1];

			String query = "";
			String key = "";
			String mapField = "";
			String valueQuery = " values (";
			String insertQuery = "INSERT into OEM_MIBL_PAYMENT_TEMP (";

			for(int j = 0; j < columnsList.size(); ++j) {
				Object[] objects = columnsList.get(j);
				key = objects[0] != null ? String.valueOf(objects[0]) : "";
				mapField = objects[1] != null ? String.valueOf(objects[1]) : "";
				obj[j] = hMap.get(mapField);
				insertQuery += key + ",";
				valueQuery += "trim(?),";
			}

			obj[columnsList.size()] = "";

			for(int j = 0; j < obj.length; ++j) {
				if(obj[j] == null) {
					obj[j] = "";
				}
			}

			insertQuery += "REQUEST_TIME)";
			valueQuery += "?)";
			query = insertQuery + valueQuery;

			String tempQry = "SELECT COUNT(*) FROM OEM_MIBL_PAYMENT_TEMP WHERE INSPOLICYNO = '" + delimitedInputString[0] + "'";
			List<String> tempResultList = miblWebServiceDao.queryForList(tempQry);
			if(tempResultList != null && !tempResultList.isEmpty() && Integer.parseInt(String.valueOf(tempResultList.get(0))) > 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error === The given Ins Policy No: '"+ delimitedInputString[0] +"' is already in process.");
				return errMsg = "Error";
			} else if(tempResultList != null && !tempResultList.isEmpty() && Integer.parseInt(String.valueOf(tempResultList.get(0))) <= 0) {
				//proceed for validation
			} else {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Error occurred while validating the Ins Policy No: '"+ delimitedInputString[0] +"'.");
				return errMsg = "Error";
			}

			int j = miblWebServiceDao.persistQryInfo(query, obj);
			if(j <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Failed to insert the given Payment Details with Ins Policy No: '"+ delimitedInputString[0] +"' in the OEM_MIBL_PAYMENT_TEMP table.");
				return errMsg = "Error";
			}

			String auditObservationsErrMsg = miblWebServiceDao.auditObservationsValidation(delimitedInputString[0], "Payment");
			if(org.apache.commons.lang3.StringUtils.isNotBlank(auditObservationsErrMsg)) {
				errMsg = auditObservationsErrMsg;
			}

			//Delete from Temp Table
			int isTransactionIdDeletedFromTempTable = miblWebServiceDao.deleteInsPolicyNoFromTempTable(delimitedInputString[0], "Blocking the Policy issuance based on observations identified by Audit team");
			if(isTransactionIdDeletedFromTempTable <= 0) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Failed to delete the given Ins Policy No: '"+ delimitedInputString[0] +"' from the OEM_MIBL_PAYMENT_TEMP table.");
			}

		} catch(Exception e) {
			log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Exception occurred while validating the Ins Policy No: '"+ delimitedInputString[0] +"' ===> " + e.getMessage(), e);
			errMsg = "Error";
		}
		return errMsg;
	}


	private String kycValidation(String[] information) {
		String errMsg = "";
		try {
			String kycUniqueIdentifier = "";
			List<String> listOfProposerTypes = new ArrayList<String>();
			List<Tuple> kycValDtls = miblWebServiceDao.getKycValDtls("109");
			if(kycValDtls != null && !kycValDtls.isEmpty()) {
				String proposerTypes = "";
				for(Tuple kycValDtl : kycValDtls) {
					kycUniqueIdentifier = kycValDtl.get(0) != null ? kycValDtl.get(0).toString() : "";
					proposerTypes = kycValDtl.get(1) != null ? kycValDtl.get(1).toString() : "";
				}
				if(StringUtils.isNotBlank(kycUniqueIdentifier) && StringUtils.isNotBlank(proposerTypes)) {
					String[] stringOfProposerTypes = proposerTypes.split("~~");
					for(int pT = 0; pT < (stringOfProposerTypes.length); pT++) {
						listOfProposerTypes.add(stringOfProposerTypes[pT]);
					}
					if((listOfProposerTypes.stream().anyMatch("Corporate"::equalsIgnoreCase) || listOfProposerTypes.stream().anyMatch("Individual"::equalsIgnoreCase)) && ("Y".equalsIgnoreCase(kycUniqueIdentifier) || "N".equalsIgnoreCase(kycUniqueIdentifier))) {
						if(StringUtils.isNotBlank(information[11]) && ("C".equalsIgnoreCase(information[11]) || "I".equalsIgnoreCase(information[11]))) {
							String proposerType = "";
							if("C".equalsIgnoreCase(information[11])) {
								proposerType = "Corporate";
							} else if("I".equalsIgnoreCase(information[11])) {
								proposerType = "Individual";
							}
							if(listOfProposerTypes.stream().anyMatch((proposerType)::equalsIgnoreCase)) {
								GetKycStatusDetailsResponse getKycStatusDetailsResponse = getKycStatus(information[5], information[375], 109, proposerType, information[13], information[14], information[15], information[16]);
								if(getKycStatusDetailsResponse != null && StringUtils.isBlank(getKycStatusDetailsResponse.getErrMsg()) && StringUtils.isNotBlank(getKycStatusDetailsResponse.getApplicationStatus()) && "Success".equalsIgnoreCase(getKycStatusDetailsResponse.getApplicationStatus())) {
									//proceed for policy issuance
								} else if(getKycStatusDetailsResponse != null && StringUtils.isNotBlank(getKycStatusDetailsResponse.getErrMsg()) && StringUtils.isNotBlank(getKycStatusDetailsResponse.getApplicationStatus()) && !"Success".equalsIgnoreCase(getKycStatusDetailsResponse.getApplicationStatus())) {
									//OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls = getKycStatusDtls(information[5], information[375]);
									if("N".equalsIgnoreCase(kycUniqueIdentifier)) {
										//proceed for policy issuance
									} else if("Y".equalsIgnoreCase(kycUniqueIdentifier)) {
										errMsg = getKycStatusDetailsResponse.getErrMsg();
									}
								} else if(getKycStatusDetailsResponse != null && StringUtils.isNotBlank(getKycStatusDetailsResponse.getErrMsg())) {
									errMsg = getKycStatusDetailsResponse.getErrMsg();
								} else {
									errMsg = "KYC Validation Error: Failed to perform KYC Validation";
								}
							}
						} else {
							if(StringUtils.isBlank(information[11])) {
								errMsg = "KYC Validation Error: Proposer Type is mandatory";
							} else {
								errMsg = "KYC Validation Error: Proposer Type could be C/I";
							}
						}
					} else {
						errMsg = "KYC Validation Error: Please maintain the KYC validation flags correctly";
					}
				} else {
					errMsg = "KYC Validation Error: Please maintain the KYC validation flags";
				}
			} else {
				errMsg = "KYC Validation Error: Please maintain the KYC validation flags";
			}
		} catch(Exception e) {
			log.error("KYC Validation Error: Exception occurred while performing KYC validation ==> " + e.getMessage(), e);
			errMsg = "KYC Validation Error: Exception occurred while performing KYC validation";
		}
		return errMsg;
	}

	public Boolean compareDates(String dateString1, String dateString2) throws ParseException {
		Date date1 = stringToDate(dateString1);
		Date date2 = stringToDate(dateString2);

		if (date1.equals(date2)) {
			return true;
		} else {
			return false;
		}
	}

	public Date stringToDate(String dateString) throws ParseException {
		SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
		return formatter.parse(dateString);
	}
	
}