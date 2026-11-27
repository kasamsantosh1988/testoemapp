package com.vam.rsa.MiblWebService.service.impl;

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
import org.json.JSONObject;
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
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.AddonsPremiumDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.IdvDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.MIBLQuoteDto;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.MIBLQuoteRequestDto;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.MIBLQuoteResponseDto;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.OdPremTenureWiseDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.QuoteResponseDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.TotalOdPremiumDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.TotalPremiunAndGstDetails;
import com.vam.rsa.MiblWebService.PremiumCalculation.dto.TpPremiumDetails;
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
import com.vam.rsa.MiblWebService.entity.MIBLQuoteDetails;
import com.vam.rsa.MiblWebService.entity.MiblD2CIntegrationLogDetails;
import com.vam.rsa.MiblWebService.entity.MiblMiddlewareLogDetails;
import com.vam.rsa.MiblWebService.entity.OemMiblOvdIntegrationDtls;
import com.vam.rsa.MiblWebService.entity.QuoteReqAddons;
import com.vam.rsa.MiblWebService.entity.QuoteReqIdvDetails;
import com.vam.rsa.MiblWebService.entity.QuoteResAddonPremiumDtls;
import com.vam.rsa.MiblWebService.entity.QuoteResOdPremTenureWiseDtls;
import com.vam.rsa.MiblWebService.props.WebServiceDataMiblProps;
import com.vam.rsa.MiblWebService.service.IMiblWebService;
import com.vam.rsa.MiblWebService.util.CommonUtil;
import com.xerago.rsa.dto.request.AuthenticationDetails;
import com.xerago.rsa.dto.request.FourWheelerCalculatePremiumRequest;
import com.xerago.rsa.dto.request.ProposerDetails4W;
import com.xerago.rsa.dto.request.VehicleDetails4W;
import com.xerago.rsa.dto.response.PremiumDetails;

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
	private static final SimpleDateFormat destFormat_1 = new SimpleDateFormat("hh:mm:ss.sss");

	@Autowired
	private IMiblWebServiceDao miblWebServiceDao;

	@Autowired
	private WebServiceDataMiblProps miblProps;

	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private Environment environment;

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

			// if (authenticated) {
			if(AuthorizeUser(proposalInforReq.getHeaderDto().getUserName(), proposalInforReq.getHeaderDto().getPassword())) {
				if((delimitedString.length > 35) && ((delimitedString[34].equals("GCV")) || (delimitedString[34].equals("PCV")) || (delimitedString[34].equals("MIS")) || (delimitedString[34].equals("PCP")))) {
					//ResourceBundle rs = ResourceBundle.getBundle("app_properties");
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

							//KYC Integration
							boolean kycStatus = true;
							boolean kycUniqueIdentifierValidation = false;
							boolean additionalKycValFlag = false;
							boolean nameValidation = false;

							OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls = new OemMiblOvdIntegrationDtls();
							oemMiblOvdIntegrationDtls.setTransactionId(delimitedString[5]);

							if((pLenNew != 0) && (V_len != 0) && (pLenNew == V_len)) {
								List<Tuple> tupleList = miblWebServiceDao.fetchKycValidationFlags();
								if(tupleList != null && !tupleList.isEmpty()) {
									for(Tuple tuple : tupleList) {
										String kycUniqueIdentifier = tuple.get(0) != null ? tuple.get(0).toString() : "";
										String additionalKycFlag = tuple.get(1) != null ? tuple.get(1).toString() : "";
										String nameVal = tuple.get(2) != null ? tuple.get(2).toString() : "";
										if("Y".equalsIgnoreCase(kycUniqueIdentifier)) {
											kycUniqueIdentifierValidation = true;
										}
										if("Y".equalsIgnoreCase(additionalKycFlag)) {
											additionalKycValFlag = true;
										}
										if("Y".equalsIgnoreCase(nameVal)) {
											nameValidation = true;
										}
									}
								}
							}

							if(((pLenNew != 0) && (V_len != 0) && (pLenNew == V_len)) && kycUniqueIdentifierValidation && additionalKycValFlag) {
								GetKycStatusDetailsResponse getKycStatusDetailsResponse = getKycStatus(delimitedString[13], delimitedString[375]);
								if(org.apache.commons.lang3.StringUtils.isNotBlank(getKycStatusDetailsResponse.getErrMsg())) {
									oemMiblOvdIntegrationDtls = getKycStatusDtls(delimitedString[375], oemMiblOvdIntegrationDtls);
									if(StringUtils.isNotBlank(oemMiblOvdIntegrationDtls.getRemarks()) && "Success".equalsIgnoreCase(oemMiblOvdIntegrationDtls.getRemarks())) {
										if(nameValidation) {
											if(org.apache.commons.lang3.StringUtils.isNotBlank(oemMiblOvdIntegrationDtls.getFirstName())) {
												if(!((oemMiblOvdIntegrationDtls.getFirstName()).equals(delimitedString[13]))) {
													kycStatus = false;
												}
											} else {
												kycStatus = false;
											}
										}
									} else {
										kycStatus = false;
									}
								} else {
									if(nameValidation) {
										if(org.apache.commons.lang3.StringUtils.isNotBlank(getKycStatusDetailsResponse.getFirstName())) {
											if(!((getKycStatusDetailsResponse.getFirstName()).equals(delimitedString[13]))) {
												kycStatus = false;
											}
										} else {
											kycStatus = false;
										}
									}
								}
							}

							if(!kycStatus) {
								returnValue = "KYC is not verified - ID : " + delimitedString[375];
								log.info("The Return is ---->\t\t\t " + returnValue + "\n");
								query = "INSERT INTO " + miblProps.getStatusTable()
								+ "(REQUEST_TYPE,TRANSACTION_ID,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Proposal Info','"
								+ delimitedString[5] + "','" + delimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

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

								//KYC Integration
								if(StringUtils.isNotBlank(policyNo)) {
									oemMiblOvdIntegrationDtls.setPolicyNo(policyNo);
									if(((pLenNew != 0) && (V_len != 0) && (pLenNew == V_len)) && kycUniqueIdentifierValidation && !additionalKycValFlag) {
										GetKycStatusDetailsResponse getKycStatusDetailsResponse = getKycStatus("Dummy", delimitedString[375]);
										if(org.apache.commons.lang3.StringUtils.isNotBlank(getKycStatusDetailsResponse.getErrMsg())) {
											oemMiblOvdIntegrationDtls = getKycStatusDtls(delimitedString[375], oemMiblOvdIntegrationDtls);
										}
									}
								}
							}

							if((pLenNew != 0) && (V_len != 0) && (pLenNew == V_len)) {
								miblWebServiceDao.saveMiblOvdIntegrationLogDetails(oemMiblOvdIntegrationDtls);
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

		} catch (Exception ex) {
			log.error(ex.getMessage(), ex);
			returnValue = "Fail to Insert";
			ex.printStackTrace();
		}
		try {
			if (!delimiterInput.toString().contains("MAAN")) {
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

				/*Thread xmlThread = new Thread();*/
				/*xmlThread.setDaemon(true);
				xmlThread.setName("MiblXMLinsert");
				xmlThread.start();*/
			}
		} catch (Exception e) {
			log.error(e.getMessage());
			e.printStackTrace();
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
			if(AuthorizeUser(cpaInfoReq.getHeaderDto().getUserName(), cpaInfoReq.getHeaderDto().getPassword())){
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
			ex.printStackTrace();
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
			e.printStackTrace();
		}

		log.info("Return Result ==>" + returnValue);

		return new MIBLCPAInfoResponse(returnValue);
	}
	
	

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
		try {
			Date date = new Date();
			ReqDate = this.sfD.format(date);
			ReqTime = this.sfT.format(date);
			requestTime = this.sf.format(date);
			List webserviceF = null;

			DelimiterInput = paymentInfoReq.getMiblPaymentData();
			splitter = miblProps.getSplitter();

			/*
			 * boolean authenticated = auth.getAuthenticateLogin(soapHd.getUserName(),
			 * soapHd.getPassword());
			 */
			if (miblProps.getStatus() == null) {
				log.info("mapAllDatas called in proposalInfo");

			}
			String[] s = DelimiterInput.split(splitter);

			/* if (authenticated) { */
			if(AuthorizeUser(paymentInfoReq.getHeaderDto().getUserName(), paymentInfoReq.getHeaderDto().getPassword())){
			if ((s.length == 12) || (s.length == 13)) {
				/* ResourceBundle rs = ResourceBundle.getBundle("app_properties") */;

				date = new Date();
				ReqTime = this.sf.format(date);
				if (s.length == 12)
					Default_Param = miblProps.getPayment();
				else if (s.length == 13) {
					Default_Param = miblProps.getPaymentnew();
				}
				if ((Default_Param != null) && (Default_Param.length() > 0)) {
					String[] def_par = Default_Param.split(splitter);

					int P_len = def_par.length;
					int V_len = s.length;

					if ((P_len != 0) && (V_len != 0) && (P_len == V_len)) {
						Map<String,String> hmap = new HashMap<String,String>();
						for (int i = 0; i < def_par.length; i++) {
							hmap.put(def_par[i], s[i]);
						}

						policyNo = s[0];

						Map Hmap = new HashMap();

						Hmap.put("POLICY_NO", (String) hmap.get("InsPolicyNo"));
						Hmap.put("STATUS", "PaymentSave");

						webserviceF = miblWebServiceDao.webServiceHit(Hmap);

						if ((webserviceF != null) && (webserviceF.size() > 0)) {
							date = new Date();

							Hmap.put("RESPONSE_TIME", this.sf.format(date));
							Hmap.put("PROCESS_TYPE", "Resent-PaymentSave");

							boolean result = miblWebServiceDao.updateWebServiceHit(Hmap);
							if (result) {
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

							if ((lst != null) && (lst.size() > 0)) {
								for (int i = 0; i < lst.size(); i++) {
									Map map = (Map) lst.get(i);

									Key = map.get("EXCEL_HEADER_NAME") == null ? ""
											: map.get("EXCEL_HEADER_NAME").toString();

									if ((Key == null) || (Key.length() <= 0))
										continue;
									if ((hmap.get(Key) != null) && (((String) hmap.get(Key)).length() != 0))
										continue;
									saveFlage = Boolean.valueOf(false);
									returnValue = returnValue + "'" + Key + "', ";
								}

							} else {
								saveFlage = Boolean.valueOf(true);
							}
							if (saveFlage.booleanValue()) {
								Map<String, String> cancellationHMap = new HashMap<>();
								cancellationHMap.put("POLICY_NO",hmap.get("InsPolicyNo"));
								cancellationHMap.put("STATUS", "ProposalCancel");
								cancellationServiceList = miblWebServiceDao.webServiceHit(cancellationHMap);
								if (cancellationServiceList != null && !cancellationServiceList.isEmpty() ) {
									returnValue = "Cancellation was done, Unable to do payment!";
									query = "INSERT INTO " + miblProps.getStatusTable()
									+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
									+ s[0] + "','" + DelimiterInput + "','Cancellation was done!',SYSDATE,SYSDATE)";
									miblWebServiceDao.isSavedObject(query);
								}else {
									hmap.put("REQUEST_DATE", ReqDate);
									hmap.put("REQUEST_TIME", requestTime);

									int save = miblWebServiceDao.savePaymetDetail(hmap);
	
									if (save > 0) {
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
					returnValue = "Invalide Parameter For Vehicle Type";

					query = "INSERT INTO " + miblProps.getStatusTable()
							+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
							+ s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

					miblWebServiceDao.isSavedObject(query);
				}

			} else {
				returnValue = "Invalide Parameter Length";
				query = "INSERT INTO " + miblProps.getStatusTable()
						+ "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
						+ s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";

				miblWebServiceDao.isSavedObject(query);
			}
			}else {
				returnValue = "Invalid Login";
			}

		}
		/*
		 * else { returnValue = "Invalide Login"; query = "INSERT INTO "
		 * +miblProps.getStatusTable() +
		 * "(REQUEST_TYPE,POLICY_NO,REQUEST_RECORD,EXCEPTION,REQUEST_TIME,RES_TIME) VALUES('Payment Info','"
		 * + s[0] + "','" + DelimiterInput + "','" + returnValue + "',SYSDATE,SYSDATE)";
		 * 
		 * this.mytemplate.update(query); }
		 */

		catch (Exception ex) {
			log.error(ex.getMessage(), ex);
			ex.printStackTrace();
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
			/*Thread xmlThread = new Thread();
			xmlThread.setDaemon(true);
			xmlThread.setName("MiblXMLinsert");
			xmlThread.start();*/
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			e.printStackTrace();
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
		if(AuthorizeUser(miblCancellationInfoReq.getHeaderDto().getUserName(), miblCancellationInfoReq.getHeaderDto().getPassword())){			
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
				e.printStackTrace();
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

	private GetKycStatusDetailsResponse getKycStatus(String firstName, String visOfKycReqNo) {
		GetKycStatusDetailsResponse response = new GetKycStatusDetailsResponse();
		try {
			if(org.apache.commons.lang3.StringUtils.isNotBlank(firstName) && org.apache.commons.lang3.StringUtils.isNotBlank(visOfKycReqNo)) {
				ObjectMapper mapper = new ObjectMapper();
				RestTemplate restTemplate = new RestTemplate();
				String kycStatusUrl = miblProps.getKycStatusUrl();

				GetKycStatusDetailsRequest getKycStatusDetailsRequest = new GetKycStatusDetailsRequest();
				getKycStatusDetailsRequest.setUniqueId(visOfKycReqNo);

				String jsonString = mapper.writeValueAsString(getKycStatusDetailsRequest);

				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_JSON);
				HttpEntity<String> entity = new HttpEntity<String>(jsonString, headers);
				ResponseEntity<GetKycStatusDetailsResponse> kycStatusDtlsResponse = restTemplate.exchange(kycStatusUrl, HttpMethod.POST, entity, GetKycStatusDetailsResponse.class);
				if(kycStatusDtlsResponse != null && kycStatusDtlsResponse.getStatusCode().value() == 200 && kycStatusDtlsResponse.getBody() != null) {
					if(org.apache.commons.lang3.StringUtils.isNotBlank(kycStatusDtlsResponse.getBody().getApplicationStatus()) && "Success".equalsIgnoreCase(kycStatusDtlsResponse.getBody().getApplicationStatus()) && org.apache.commons.lang3.StringUtils.isBlank(kycStatusDtlsResponse.getBody().getErrMessage())) {
						return kycStatusDtlsResponse.getBody();
					} else {
						response.setErrMsg("KYC Validation - Error");
						return response;
					}
				} else {
					response.setErrMsg("KYC Validation - Error");
					return response;
				}
			} else {
				response.setErrMsg("KYC Validation - Error");
				return response;
			}
		} catch(Exception e) {
			log.error("Exception occurred while fetching the KYC Status ==> " + e.getMessage(), e);
			response.setErrMsg("KYC Validation - Exception");
			return response;
		}
	}

	private OemMiblOvdIntegrationDtls getKycStatusDtls(String visOfKycReqNo, OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls) {
		String jsonRequest = "";
		LocalDateTime integrationRequestTime = null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			RestTemplate restTemplate = new RestTemplate();
			String kycStatusUrl = miblProps.getKycStatusDtlsUrl();

			GetKycStatusDetailsRequest getKycStatusDetailsRequest = new GetKycStatusDetailsRequest();
			getKycStatusDetailsRequest.setMibl_unique_id(visOfKycReqNo);

			jsonRequest = mapper.writeValueAsString(getKycStatusDetailsRequest);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(jsonRequest, headers);

			integrationRequestTime = LocalDateTime.now();

			ResponseEntity<Object> kycStatusDtlsResponse = restTemplate.exchange(kycStatusUrl, HttpMethod.POST, entity, Object.class);

			LocalDateTime integrationResponseTime = LocalDateTime.now();

			oemMiblOvdIntegrationDtls.setRequestJson(jsonRequest.getBytes());
			oemMiblOvdIntegrationDtls.setRequestTime(integrationRequestTime);
			oemMiblOvdIntegrationDtls.setResponseTime(integrationResponseTime);
			oemMiblOvdIntegrationDtls.setVisofKycReqNo(visOfKycReqNo);

			if(kycStatusDtlsResponse != null && kycStatusDtlsResponse.getStatusCode().value() == 200 && kycStatusDtlsResponse.getBody() != null) {
				oemMiblOvdIntegrationDtls.setResponseJson((mapper.writeValueAsString(kycStatusDtlsResponse.getBody())).getBytes());
				JSONObject json = new JSONObject((mapper.writeValueAsString(kycStatusDtlsResponse.getBody())).toString());
				boolean success = json.getBoolean("success");
				if(success) {
					oemMiblOvdIntegrationDtls.setRemarks("Success");

					JSONObject kycData = json.getJSONObject("kyc_data");
					JSONObject ckyc = kycData.getJSONObject("CKYC");
					JSONObject resultObject = ckyc.getJSONObject("result");
					oemMiblOvdIntegrationDtls.setFirstName(resultObject.getString("first_name"));
				} else {
					oemMiblOvdIntegrationDtls.setRemarks("Error");
				}
			} else {
				oemMiblOvdIntegrationDtls.setRemarks("Error");
			}
		} catch(Exception e) {
			log.error("Exception occurred while fetching the KYC Status Dtls ==> " + e.getMessage(), e);

			LocalDateTime integrationResponseTime = LocalDateTime.now();
			oemMiblOvdIntegrationDtls.setRequestJson(jsonRequest.getBytes());
			oemMiblOvdIntegrationDtls.setRequestTime(integrationRequestTime);
			oemMiblOvdIntegrationDtls.setResponseTime(integrationResponseTime);
			oemMiblOvdIntegrationDtls.setVisofKycReqNo(visOfKycReqNo);
			oemMiblOvdIntegrationDtls.setRemarks("Exception");
		}
		return oemMiblOvdIntegrationDtls;
	}

	@Override
	public MIBLQuoteResponseDto generateQuote(MIBLQuoteRequestDto quoteRequest) {
		MIBLQuoteResponseDto quoteResponse = null;
		MIBLQuoteDto miblQuoteDto = new MIBLQuoteDto();
		try {
			log.info("----- START Process of Quote Generation -----");

			miblQuoteDto.setMiblMiddlewareRequestTime(LocalDateTime.now());
			miblQuoteDto.setMiblQuoteRequest(quoteRequest);

			//Mandatory Fields Validation
			String mandatoryFieldsValErr = mandatoryFieldsValidation(quoteRequest);
			if(StringUtils.isNotBlank(mandatoryFieldsValErr)) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus("0");
				quoteResponseDetails.setRemarks(mandatoryFieldsValErr);
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			//Prepare the Entities to save the Quote Request and Response Details in the tables namely, "OEM_MIBL_QUOTE_DTLS", "OEM_MIBL_QUOTE_REQ_ADDONS_DTL", "OEM_MIBL_QUOTE_REQ_IDV_DTLS", "OEM_MIBL_QUOTE_RES_ODPREM_DTLS", and, "OEM_MIBL_QUOTE_RES_ADDONPREM"
			miblQuoteDto = prepareMiblQuoteDetails(miblQuoteDto, "Request");

			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus("0");
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			/*Transformation Layer (MIBL to D2C and from D2C to MIBL)*/

			//D2C Request Model for Calculate Premium
			FourWheelerCalculatePremiumRequest calculatePremiumRequest = new FourWheelerCalculatePremiumRequest();
			VehicleDetails4W vehicleDetails4W = new VehicleDetails4W();
			calculatePremiumRequest.setVehicleDetails1(vehicleDetails4W);
			ProposerDetails4W proposerDetails4W = new ProposerDetails4W();
			calculatePremiumRequest.setProposerDetails1(proposerDetails4W);

			//D2C Response Model for Premium Details
			PremiumDetails premiumDetails = new PremiumDetails();

			miblQuoteDto.setCalculatePremiumRequest(calculatePremiumRequest);
			miblQuoteDto.setPremiumDetails(premiumDetails);

			MIBLQuoteResponseDto miblQuoteResponseDto = new MIBLQuoteResponseDto();
			QuoteResponseDetails quoteResponseDtls = new QuoteResponseDetails();
			TotalOdPremiumDetails totalOdPremiumDetails = new TotalOdPremiumDetails();
			TpPremiumDetails tpPremiumDetails = new TpPremiumDetails();
			TotalPremiunAndGstDetails totalPremiunAndGstDetails = new TotalPremiunAndGstDetails();
			miblQuoteResponseDto.setQuoteResponseDetails(quoteResponseDtls);
			miblQuoteResponseDto.setTotalOdPremiumDetails(totalOdPremiumDetails);
			miblQuoteResponseDto.setTpPremiumDetails(tpPremiumDetails);
			miblQuoteResponseDto.setTotalPremiunAndGST(totalPremiunAndGstDetails);
			miblQuoteDto.setMiblQuoteResponse(miblQuoteResponseDto);

			miblQuoteDto = mapMiblRequestToD2CRequest(miblQuoteDto);
			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus("0");
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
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
				quoteResponseDetails.setQuoteStatus("0");
				quoteResponseDetails.setRemarks(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getRemarks());
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

			miblQuoteDto = mapD2CResponseToMiblResponse(miblQuoteDto);
			if(StringUtils.isNotBlank(miblQuoteDto.getExceptionMsg())) {
				quoteResponse = new MIBLQuoteResponseDto();
				QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
				quoteResponseDetails.setQuoteStatus("0");
				quoteResponseDetails.setRemarks(miblQuoteDto.getExceptionMsg());
				quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
				miblQuoteDto.setMiblQuoteResponse(quoteResponse);

				return quoteResponse;
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			quoteResponse = new MIBLQuoteResponseDto();
			QuoteResponseDetails quoteResponseDetails = new QuoteResponseDetails();
			quoteResponseDetails.setQuoteStatus("0");
			quoteResponseDetails.setRemarks("Exception occurred while generating the Quote ");
			quoteResponse.setQuoteResponseDetails(quoteResponseDetails);
			miblQuoteDto.setMiblQuoteResponse(quoteResponse);
		} finally {

			miblQuoteDto = prepareMiblQuoteDetails(miblQuoteDto, "Response");

			//Persist Mibl Quote Details
			boolean isPersisted = saveMiblQuoteDetails(miblQuoteDto);
			if(!isPersisted) {
				log.error("Failed to save the Mibl Quote Details in the MIBL Middleware Layer");
			}

			//Persist Mibl D2C Integration Log Details
			saveMiblD2CIntegrationLogDetails(miblQuoteDto);

			//Save Mibl Middleware Log Details
			saveMiblMiddlewareLogDetails(miblQuoteDto);

			log.info("----- END Process of Quote Generation -----");
		}
		return miblQuoteDto.getMiblQuoteResponse();
	}

	private String mandatoryFieldsValidation(MIBLQuoteRequestDto quoteRequest) {
		try {
			if((quoteRequest.getVehicleDetails() != null) && ("P".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(quoteRequest.getVehicleDetails().getVehicleType()))) {
				//proceed
			} else {
				return "Please try for Private Car Policy - PCP.";
			}
		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			return "Exception occurred while generating the Quote";
		}
		return "";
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

				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
						for(HashMap<String, String> addonCode : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
							QuoteReqAddons quoteReqAddons = new QuoteReqAddons();
							quoteReqAddons.setAddonCode(addonCode.get("AddonCode"));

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
								quoteReqAddons.setIsPrevPolicyVisOf(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getIsPrevPolicyVISoF());

								quoteReqAddonsList.add(quoteReqAddons);
							}
							miblQuoteDto.setQuoteRequestAddons(quoteReqAddonsList);
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails()) != null) {
							miblQuoteDetails.setEmiCoverMonth(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverMonth());
							miblQuoteDetails.setEmiCoverInstlmntAmt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverInstlmntAmt());
							miblQuoteDetails.setEmiCoverLoanAmt(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getEMIcoverdetails().getEMICoverLoanAmt());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getRTIdetails()) != null) {
							miblQuoteDetails.setRtiCoverAmount(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getRTIdetails().getRTIcoverAmount());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getDailyCashdetails()) != null) {
							miblQuoteDetails.setDailyCashNoOfDays(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getDailyCashdetails().getDailyCashNoOfDays());
						}
						if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails()) != null) {
							miblQuoteDetails.setHelmetCoverSi(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails().getHelmetcoverSI());
							miblQuoteDetails.setHelmetCoverInvoiceDate(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getAddonDetails().getHelmetcoverdetails().getHelmetcoverinvoicedate());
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

				if((miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setCreatedTime(LocalDateTime.now());
					miblQuoteDto.getMiblQuoteDetails().setModifiedTime(LocalDateTime.now());
					miblQuoteDto.getMiblQuoteDetails().setInsQuoteNo(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo());
					miblQuoteDto.getMiblQuoteDetails().setQuoteStatus(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getQuoteStatus());
					miblQuoteDto.getMiblQuoteDetails().setProcessedDate(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate());
					miblQuoteDto.getMiblQuoteDetails().setProcessedTime(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedTime());
					miblQuoteDto.getMiblQuoteDetails().setQuoteValidUpto(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getQuoteValidUpto());
					miblQuoteDto.getMiblQuoteDetails().setRemarks(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getRemarks());
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setResponseRtoZoneCode(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getRtoZoneCode());
					miblQuoteDto.getMiblQuoteDetails().setTotalVehiclePremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalVehiclePremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalTrailerPremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalTrailerPremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalOverturnCover(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalOverturnCover());
					miblQuoteDto.getMiblQuoteDetails().setTotalElectricAccPremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalElectricAccPremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalNonElectricAccPremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNonElectricAccPremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalBiFuelKitPremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalBifuelKitPremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalNetODpremium(miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getTotalNetODpremium());
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setExtTppd(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getExtTPPD());
					miblQuoteDto.getMiblQuoteDetails().setBasicTpl(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBasicTPL());
					miblQuoteDto.getMiblQuoteDetails().setBiFuelTpPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getBifuelTPpremium());
					miblQuoteDto.getMiblQuoteDetails().setGeographicExtnTpPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getGeographicExtnTPPremium());
					miblQuoteDto.getMiblQuoteDetails().setImt34Tp(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt34TP());
					miblQuoteDto.getMiblQuoteDetails().setImt45Tp(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt45TP());
					miblQuoteDto.getMiblQuoteDetails().setImt46Tp(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getImt46TP());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremPaidDriver(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremPaidDriver());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremOwnerDriver(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremOwnerDriver());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremUnnamedPerson(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremUnnamedPerson());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremConductor(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremConductor());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremCleaner(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremCleaner());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPremHelper(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPremHelper());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverPillionRider(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverPillionRider());
					miblQuoteDto.getMiblQuoteDetails().setPaCoverUnnamedDriver(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaCoverUnnamedDriver());
					miblQuoteDto.getMiblQuoteDetails().setPaTotalPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getPaTotalPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlPaidDrivPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlPaidDrivPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlCleanerPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlCleanerPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlConductorPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlConductorPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlHelperPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlHelperPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlNfppPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlNFPPPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlOtherEmpPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlOtherEmpPremium());
					miblQuoteDto.getMiblQuoteDetails().setLlUnnamedPassPremium(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getLlUnnamedPassPremium());
					miblQuoteDto.getMiblQuoteDetails().setTotalLegalLiability(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getTotalLegalLiability());
					miblQuoteDto.getMiblQuoteDetails().setNetLiabilityPremiumB(miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().getNetLiabilityPremiumB());
				}
				if((miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST()) != null) {
					miblQuoteDto.getMiblQuoteDetails().setTotalPremium(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTotalPremium());
					miblQuoteDto.getMiblQuoteDetails().setGrossPremium(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getGrossPremium());
					miblQuoteDto.getMiblQuoteDetails().setSgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getSgstPer());
					miblQuoteDto.getMiblQuoteDetails().setSgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getSgstAmount());
					miblQuoteDto.getMiblQuoteDetails().setCgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getCgstPer());
					miblQuoteDto.getMiblQuoteDetails().setCgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getCgstAmount());
					miblQuoteDto.getMiblQuoteDetails().setIgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getIgstPer());
					miblQuoteDto.getMiblQuoteDetails().setIgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getIgstAmount());
					miblQuoteDto.getMiblQuoteDetails().setGstCessPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getGstCessPer());
					miblQuoteDto.getMiblQuoteDetails().setGstCessAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getGstCessAmount());
					miblQuoteDto.getMiblQuoteDetails().setTpSgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpSGSTPer());
					miblQuoteDto.getMiblQuoteDetails().setTpSgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpSGSTAmount());
					miblQuoteDto.getMiblQuoteDetails().setTpCgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpCGSTPer());
					miblQuoteDto.getMiblQuoteDetails().setTpCgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpCGSTAmount());
					miblQuoteDto.getMiblQuoteDetails().setTpIgstPer(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpIGSTPer());
					miblQuoteDto.getMiblQuoteDetails().setTpIgstAmount(miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().getTpIGSTAmount());
				}

				if((miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails() != null) && (miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise() != null && !miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().isEmpty())) {
					for(OdPremTenureWiseDetails dtl : (miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise())) {
						QuoteResOdPremTenureWiseDtls quoteResOdPremTenureWiseDtls = new QuoteResOdPremTenureWiseDtls();
						quoteResOdPremTenureWiseDtls.setTenure(dtl.getTenure());
						quoteResOdPremTenureWiseDtls.setTariffRate(dtl.getTariffRate());
						quoteResOdPremTenureWiseDtls.setOdDiscPer(dtl.getOdDiscPer());
						quoteResOdPremTenureWiseDtls.setVehiclePremium(dtl.getVehiclePremium());
						quoteResOdPremTenureWiseDtls.setTrailerPremium(dtl.getTrailerPremium());
						quoteResOdPremTenureWiseDtls.setOverturnCover(dtl.getOverturnCover());
						quoteResOdPremTenureWiseDtls.setElectricAccPremium(dtl.getElectricAccPremium());
						quoteResOdPremTenureWiseDtls.setNonElectricAccPremium(dtl.getNonElectricAccPremium());
						quoteResOdPremTenureWiseDtls.setBiFuelKitPremium(dtl.getBifuelKitPremium());
						quoteResOdPremTenureWiseDtls.setNetOdPremium(dtl.getNetODpremium());
						quoteResOdPremTenureWiseDtls.setGeogaphicExtnPremium(dtl.getGeogaphicExtnPremium());
						quoteResOdPremTenureWiseDtls.setHandicapDisPremium(dtl.getHandicapDisPremium());
						quoteResOdPremTenureWiseDtls.setImt23Premium(dtl.getImt23Premium());
						quoteResOdPremTenureWiseDtls.setImt33Premium(dtl.getImt33Premium());
						quoteResOdPremTenureWiseDtls.setImt34Premium(dtl.getImt34Premium());
						quoteResOdPremTenureWiseDtls.setImt35Premium(dtl.getImt35Premium());
						quoteResOdPremTenureWiseDtls.setImt43Premium(dtl.getImt43Premium());
						quoteResOdPremTenureWiseDtls.setImt44Premium(dtl.getImt44Premium());
						quoteResOdPremTenureWiseDtls.setVoluntaryDisc(dtl.getVoluntaryDisc());
						quoteResOdPremTenureWiseDtls.setAaDiscAmount(dtl.getAaDiscAmount());
						quoteResOdPremTenureWiseDtls.setAntiTheftDiscAmount(dtl.getAntiTheftDiscAmount());
						quoteResOdPremTenureWiseDtls.setNcbPer(dtl.getNcbPer());
						quoteResOdPremTenureWiseDtls.setNcbAmount(dtl.getNcbAmount());
						quoteResOdPremTenureWiseDtls.setAddonDiscountPer(dtl.getAddonDiscountPer());
						quoteResOdPremTenureWiseDtls.setBreakinLoadingPer(dtl.getBreakinLoadingPer());
						quoteResOdPremTenureWiseDtls.setLtDiscountPercentage(dtl.getLtDiscountPercentage());
						quoteResOdPremTenureWiseDtls.setCompDeductibles(dtl.getCompDeductibles());
						if(dtl.getAddonsPremium() != null && !dtl.getAddonsPremium().isEmpty()) {
							for(AddonsPremiumDetails addonPremium : dtl.getAddonsPremium()) {
								QuoteResAddonPremiumDtls quoteResAddonPremiumDtls = new QuoteResAddonPremiumDtls();
								quoteResAddonPremiumDtls.setAddonCode(addonPremium.getAddonCode());
								quoteResAddonPremiumDtls.setIsPackage(addonPremium.getIsPackage());
								quoteResAddonPremiumDtls.setPackageName(addonPremium.getPackageName());
								quoteResAddonPremiumDtls.setAddonName(addonPremium.getAddonName());
								quoteResAddonPremiumDtls.setAddonPremAmt(addonPremium.getAddonPremAmt());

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

	private MIBLQuoteDto mapMiblRequestToD2CRequest(MIBLQuoteDto miblQuoteDto) {
		try {

			HashMap<String, String> hashMap = new HashMap<String, String>();
			hashMap.put("vehicleModelCode", ""); //Based on ModelCode
			hashMap.put("rtoName", ""); //Based on RTOCode
			hashMap.put("carRegisteredCity", ""); //Based on RTOCode
			hashMap.put("previousInsurerName", ""); //Based on Previous Insurer Company Code

			HashMap<String, String> latestHashMap = miblWebServiceDao.fetchMasterData(hashMap, miblQuoteDto);

			//Authentication Details
			AuthenticationDetails authenticationDetails = new AuthenticationDetails();
			authenticationDetails.setApiKey(miblProps.getApiKey());
			authenticationDetails.setAgentId(miblProps.getAgentId());

			miblQuoteDto.getCalculatePremiumRequest().setAuthenticationDetails(authenticationDetails);

			miblQuoteDto.getCalculatePremiumRequest().setOemPartner("MAHINDRA");
			miblQuoteDto.getCalculatePremiumRequest().setProcess("CalucalutePremium");

			//Map Mibl Request To D2C Request for Private Car Policy - PCP.
			if((miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null) && ("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {

				if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null) && ("N".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleSubLine("privatePassengerCar");
					if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("Bundled");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("BrandNewCar");
					} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("LiabilityOnly");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("RollOverCar");
					} else if("O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("standalone");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("RollOverCar");
					}
				} else if((miblQuoteDto.getMiblQuoteRequest().getPolicyDetails() != null) && ("R".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsPolicyType()))) {
					if("P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("Comprehensive");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("RollOverCar");
					} else if("L".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("LiabilityOnly");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("RollOverCar");
					} else if("O".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getPolicyDetails().getInsCoverType())) {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTypeOfCover("standalone");
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setProductName("RollOverCar");
					}
				}

				if((miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails()) != null) {
					if("1".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getIsCPACover())){
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setCpaCoverisRequired("Yes");
					} else {
						miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setCpaCoverisRequired("No");
					}
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setCpaPolicyTerm(Integer.parseInt(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getCPATenure()));
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setCpaSumInsured(Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getLiabilityDetails().getPASumInsuredPerUnnamedperson()));
				}

				if((miblQuoteDto.getMiblQuoteRequest().getDiscountDetails()) != null) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTechnicalDiscount(Double.parseDouble(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getReqODDiscPer()));
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVoluntarydeductible(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getVoluntaryDeductible());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setAutomobileAssociationMembership(miblQuoteDto.getMiblQuoteRequest().getDiscountDetails().getIsAAMembership());
				}

				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setPreviousInsurerName(latestHashMap.get("previousInsurerName"));
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setPreviuosPolicyNumber(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyNo());

					if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate())) {
						try {
							Date prevPolicyExpiryDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevPolicyExpiryDate());
							miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setPreviousPolicyExpiryDate(destFormat.format(prevPolicyExpiryDate));
						} catch (ParseException e) {
							log.error(e.getMessage(), e);
						}
					}

					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setNcbprevious(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevNCBPer());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setClaimsReported(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getODClaims());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setClaimAmountReceived(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getTotalClaimAmount());
				}

				miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleManufacturerName("MAHINDRA");

				if((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails()) != null) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleModelCode(latestHashMap.get("vehicleModelCode"));
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setChassisNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getChassisNo());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setYearOfManufacture(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getYearOfManufacture());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setRtoName(latestHashMap.get("rtoName"));
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setCarRegisteredCity(latestHashMap.get("carRegisteredCity"));

					if(StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationDate())) {
						try {
							Date regDate = srcFormat.parse(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationDate());
							miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleregDate(destFormat.format(regDate));
						} catch (ParseException e) {
							log.error(e.getMessage(), e);
						}
					}

					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setRegistrationNumber(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRegistrationNo());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setIsBiFuelKit(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getIsBiFuelCompFitted());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setValueofelectricalaccessories(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getElectricAccInvoiceAmount());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setValueofnonelectricalaccessories(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getNonElectricAccInvoiceAmount());
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setAddonValue(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getBiFuelKitValue());
				}

				if((miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0)) != null) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setOriginal_idv(miblQuoteDto.getMiblQuoteRequest().getIdvDetails().get(0).getVehicleIDV());
				}

				if((miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null) && (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType() != null) && ("I".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getProposerType()))) {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleRegisteredInTheNameOf("Individual");
				} else {
					miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleRegisteredInTheNameOf("Company");
				}

				//ADDONS
				if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails() != null) {
					if(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList() != null && !miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList().isEmpty()) {
						for(HashMap<String, String> addon : (miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getAddonsList())) {
							if("NIL".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnDepreciation(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setDepreciationWaiver("on");
							} else if("RTI".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setFullInvoicePrice(miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getRTIdetails() != null ? miblQuoteDto.getMiblQuoteRequest().getAddonDetails().getRTIdetails().getRTIcoverAmount() : "");
							} else if("NCB".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnNCBProtector(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setNcbprotector("on");
							} else if("ENG".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnProtector(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setEngineprotector("on");
							} else if("TYC".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnTyreCover("true");
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setTyreCover("on");
							} else if("KEY".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnKeyReplacement(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setKeyreplacement("on");
							} else if("PBG".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnLossOfBaggage(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setLossOfBaggage("on");
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setValueOfLossOfBaggage("1000");
							} else if("RSA".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnRoadSideAssistanceCover(true);
							} else if("NVR".equalsIgnoreCase(addon.get("AddonCode"))) {
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setHdnVehicleReplacementCover(true);
								miblQuoteDto.getCalculatePremiumRequest().getVehicleDetails1().setVehicleReplacementCover("on");
							}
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
			ObjectMapper mapper = new ObjectMapper();
			RestTemplate restTemplate = new RestTemplate();

			String jsonString = mapper.writeValueAsString(miblQuoteDto.getCalculatePremiumRequest());

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> entity = new HttpEntity<String>(jsonString, headers);

			ResponseEntity<PremiumDetails> premiumDetailsResponse = restTemplate.exchange(miblProps.getD2cIntegrationPrivateCarQuoteUrl(), HttpMethod.POST, entity, PremiumDetails.class);
			if(premiumDetailsResponse != null) {
				if(!"S-0002".equalsIgnoreCase(premiumDetailsResponse.getBody().getStatus().getStatusCode())) {
					miblQuoteDto.setPremiumDetails(premiumDetailsResponse.getBody());
					miblQuoteDto.setD2cErrMsg(premiumDetailsResponse.getBody().getStatus().getMessage());
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus("0");
					miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks(premiumDetailsResponse.getBody().getStatus().getMessage());
				} else {
					miblQuoteDto.setPremiumDetails(premiumDetailsResponse.getBody());
				}
			} else {
				miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request.");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus("0");
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request.");
			}

		} catch(Exception e) {
			log.error("Exception occurred while D2C Integration == > " + e.getMessage(), e);
			miblQuoteDto.setD2cErrMsg("Failed to process the Quote Request at D2C");
			miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus("0");
			miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed to process the Quote Request.");
		}

		return miblQuoteDto;
	}

	private MIBLQuoteDto mapD2CResponseToMiblResponse(MIBLQuoteDto miblQuoteDto) {
		try {
			//Map D2C Response To Mibl Response
			if(miblQuoteDto.getPremiumDetails().getData() == null) {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus("0");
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
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("Failed");
			} else {
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setInsQuoteNo(miblQuoteDto.getPremiumDetails().getData().getQuoteId());
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteStatus("1");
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
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setQuoteValidUpto(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getProcessedDate());
				miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().setRemarks("");

				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setRtoZoneCode(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOZoneCode());
				
				OdPremTenureWiseDetails odPremTenureWiseDetails = new OdPremTenureWiseDetails();
				List<OdPremTenureWiseDetails> odPremTenureWiseDetailsList = new ArrayList<OdPremTenureWiseDetails>();
				odPremTenureWiseDetailsList.add(odPremTenureWiseDetails);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().setOdPremTenureWise(odPremTenureWiseDetailsList);
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setOdDiscPer(miblQuoteDto.getPremiumDetails().getData().getTechnicalDiscount());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVehiclePremium(miblQuoteDto.getPremiumDetails().getData().getPremium());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setElectricAccPremium(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getElectricalAccessories());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNonElectricAccPremium(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getBasicPremiumAndNonElectricalAccessories());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setBifuelKitPremium(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getBiFuelKit());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNetODpremium(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getTotalOdPremium());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setVoluntaryDisc(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getVoluntaryDeductable());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setAaDiscAmount(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getAutomobileAssociationDiscount());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbPer(miblQuoteDto.getPremiumDetails().getData().getSysNcb());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNcbAmount(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getNoClaimBonus());
				miblQuoteDto.getMiblQuoteResponse().getTotalOdPremiumDetails().getOdPremTenureWise().get(0).setNetODpremium(miblQuoteDto.getPremiumDetails().getData().getOdPremium().getTotalOdPremium());

				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBasicTPL(miblQuoteDto.getPremiumDetails().getData().getLiability().getBasicPremiumIncludingPremiumForTppd());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setBifuelTPpremium(miblQuoteDto.getPremiumDetails().getData().getLiability().getBiFuelKitCng());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremPaidDriver(miblQuoteDto.getPremiumDetails().getData().getLiability().getPaCoverToPaidDriver());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremOwnerDriver(miblQuoteDto.getPremiumDetails().getData().getLiability().getUnderSectionIIIOwnerDriver());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setPaCoverPremUnnamedPerson(miblQuoteDto.getPremiumDetails().getData().getLiability().getUnnamedPassengrs());
				miblQuoteDto.getMiblQuoteResponse().getTpPremiumDetails().setTotalLegalLiability(miblQuoteDto.getPremiumDetails().getData().getLiability().getTotalLiabilityPremium());

				miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().setTotalPremium(miblQuoteDto.getPremiumDetails().getData().getPackagePremium());
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().setGrossPremium(miblQuoteDto.getPremiumDetails().getData().getPremium());
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().setSgstAmount(miblQuoteDto.getPremiumDetails().getData().getSgst());
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().setCgstAmount(miblQuoteDto.getPremiumDetails().getData().getCgst());
				miblQuoteDto.getMiblQuoteResponse().getTotalPremiunAndGST().setIgstAmount(miblQuoteDto.getPremiumDetails().getData().getIgst());
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
		return miblQuoteDto;
	}

	private boolean saveMiblQuoteDetails(MIBLQuoteDto miblQuoteDto) {
		try {

			MIBLQuoteDetails miblQuoteDetails = miblWebServiceDao.saveMiblQuoteDetails(miblQuoteDto.getMiblQuoteDetails());

			if(miblQuoteDto.getQuoteRequestAddons() != null && !miblQuoteDto.getQuoteRequestAddons().isEmpty()) {
				for(QuoteReqAddons quoteReqAddons: (miblQuoteDto.getQuoteRequestAddons())) {
					quoteReqAddons.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					quoteReqAddons.setCreatedTime(LocalDateTime.now());
					quoteReqAddons.setModifiedTime(LocalDateTime.now());
					quoteReqAddons.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					quoteReqAddons.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());
				}

				miblWebServiceDao.saveQuoteRequestAddons(miblQuoteDto.getQuoteRequestAddons());
			}

			if(miblQuoteDto.getQuoteRequestIdvDetails() != null && !miblQuoteDto.getQuoteRequestIdvDetails().isEmpty()) {
				for(QuoteReqIdvDetails quoteReqIdvDetails: (miblQuoteDto.getQuoteRequestIdvDetails())) {
					quoteReqIdvDetails.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					quoteReqIdvDetails.setCreatedTime(LocalDateTime.now());
					quoteReqIdvDetails.setModifiedTime(LocalDateTime.now());
					quoteReqIdvDetails.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					quoteReqIdvDetails.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());
				}

				miblWebServiceDao.saveQuoteReqIdvDetails(miblQuoteDto.getQuoteRequestIdvDetails());
			}

			if(miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls() != null && !miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls().isEmpty()) {
				for(QuoteResOdPremTenureWiseDtls dtl: (miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls())) {
					dtl.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					dtl.setCreatedTime(LocalDateTime.now());
					dtl.setModifiedTime(LocalDateTime.now());
					dtl.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					dtl.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());

					QuoteResOdPremTenureWiseDtls quoteResOdPremTenureWiseDtls = miblWebServiceDao.saveQuoteResOdPremTenureWiseDtls(dtl);

					if(quoteResOdPremTenureWiseDtls != null) {
						if(dtl.getQuoteResponseAddonPremiumDtls() != null && !dtl.getQuoteResponseAddonPremiumDtls().isEmpty()) {
							for(QuoteResAddonPremiumDtls addonPremium : dtl.getQuoteResponseAddonPremiumDtls()) {
								addonPremium.setOdPremId(quoteResOdPremTenureWiseDtls.getOdPremId());
								addonPremium.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
								addonPremium.setCreatedTime(LocalDateTime.now());
								addonPremium.setModifiedTime(LocalDateTime.now());
								addonPremium.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
								addonPremium.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());
							}
							miblWebServiceDao.saveQuoteResponseAddonPremiumDtls(dtl.getQuoteResponseAddonPremiumDtls());
						}
					}
				}
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
			return false;
		}
		return true;
	}

	private void saveMiblD2CIntegrationLogDetails(MIBLQuoteDto miblQuoteDto) {
		try {
			ObjectMapper mapper = new ObjectMapper();

			MiblD2CIntegrationLogDetails miblD2CIntegrationLogDetails = new MiblD2CIntegrationLogDetails();

			String jsonRequest = mapper.writeValueAsString(miblQuoteDto.getCalculatePremiumRequest());
			String jsonResponse = mapper.writeValueAsString(miblQuoteDto.getPremiumDetails());

			miblD2CIntegrationLogDetails.setRequestJson(jsonRequest.getBytes());
			miblD2CIntegrationLogDetails.setResponseJson(jsonResponse.getBytes());
			miblD2CIntegrationLogDetails.setRequestType("Quote");
			miblD2CIntegrationLogDetails.setD2cRequestType("CalculatePremium");
			miblD2CIntegrationLogDetails.setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
			miblD2CIntegrationLogDetails.setInsQuoteNo(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo());
			miblD2CIntegrationLogDetails.setRequestTime(miblQuoteDto.getD2cIntegrationRequestTime());
			miblD2CIntegrationLogDetails.setResponseTime(miblQuoteDto.getD2cIntegrationResponseTime());

			miblWebServiceDao.saveMiblD2CIntegrationLogDetails(miblD2CIntegrationLogDetails);
		} catch(Exception e) {
			log.error("Exception occurred while saving the MIBL D2C Integration Log Details ==> " + e.getMessage(), e);
		}
	}

	private void saveMiblMiddlewareLogDetails(MIBLQuoteDto miblQuoteDto) {
		try {
			MiblMiddlewareLogDetails miblMiddlewareLogDetails = new MiblMiddlewareLogDetails();

			ObjectMapper mapper = new ObjectMapper();
			String jsonRequest = mapper.writeValueAsString(miblQuoteDto.getMiblQuoteRequest());
			String jsonResponse = mapper.writeValueAsString(miblQuoteDto.getMiblQuoteResponse());

			miblMiddlewareLogDetails.setRequestJson(jsonRequest.getBytes());
			miblMiddlewareLogDetails.setResponseJson(jsonResponse.getBytes());
			miblMiddlewareLogDetails.setRequestType("Quote");
			miblMiddlewareLogDetails.setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
			miblMiddlewareLogDetails.setInsQuoteNo(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo());
			miblMiddlewareLogDetails.setRequestTime(miblQuoteDto.getMiblMiddlewareRequestTime());

			miblWebServiceDao.saveMiblMiddlewareLogDetails(miblMiddlewareLogDetails);
		} catch(Exception e) {
			log.error("Exception occurred while saving the TVS Middleware Log Details ==> " + e.getMessage(), e);
		}
	}

}
