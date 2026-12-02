/**
 * 
 */
package com.vam.rsa.MiblWebService.dao.impl;

import static com.vam.rsa.MiblWebService.queries.MIBLQueries.TTRN_MIBL_CPA_SRVC_TRANID;
import static com.vam.rsa.MiblWebService.queries.MIBLQueries.TTRN_MIBL_NEWRNE_CNCL_PLCY_NO;
import static com.vam.rsa.MiblWebService.queries.MIBLQueries.TTRN_MIBL_NEWRNE_PMNT_PLCYNO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Tuple;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vam.rsa.MiblWebService.dao.IMiblWebServiceDao;
import com.vam.rsa.MiblWebService.dto.MiblXMLthread;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteDto;
import com.vam.rsa.MiblWebService.entity.MIBLQuoteDetails;
import com.vam.rsa.MiblWebService.entity.MiblD2CIntegrationLogDetails;
import com.vam.rsa.MiblWebService.entity.MiblKycMiddlewareLogDetails;
import com.vam.rsa.MiblWebService.entity.MiblMiddlewareLogDetails;
import com.vam.rsa.MiblWebService.entity.QuoteReqAddons;
import com.vam.rsa.MiblWebService.entity.QuoteReqIdvDetails;
import com.vam.rsa.MiblWebService.entity.QuoteResAddonPremiumDtls;
import com.vam.rsa.MiblWebService.entity.QuoteResOdPremTenureWiseDtls;
import com.vam.rsa.MiblWebService.entity.TTRNMiblCPAService;
import com.vam.rsa.MiblWebService.props.WebServiceDataMiblProps;
import com.vam.rsa.MiblWebService.queries.MIBLQueries;
import com.vam.rsa.MiblWebService.repository.MIBLQuoteDetailsRepository;
import com.vam.rsa.MiblWebService.repository.MiblD2CIntegrationLogDetailsRepo;
import com.vam.rsa.MiblWebService.repository.MiblKycMiddlewareLogDetailsRepo;
import com.vam.rsa.MiblWebService.repository.MiblMiddlewareLogDetailsRepo;
import com.vam.rsa.MiblWebService.repository.QuoteReqAddonsRepository;
import com.vam.rsa.MiblWebService.repository.QuoteReqIdvDetailsRepository;
import com.vam.rsa.MiblWebService.repository.QuoteResAddonPremiumDtlsRepo;
import com.vam.rsa.MiblWebService.repository.QuoteResOdPremTenureWiseDtlsRepo;
import com.vam.rsa.MiblWebService.util.CommonUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * @author plakshmi01
 *
 */

@Repository
@Slf4j
public class MiblWebServiceDaoImpl implements IMiblWebServiceDao {

	public static final String CPA_SAVE = "CPASave";

	public static final String PROPOSAL_CANCEL = "ProposalCancel";

	public static final String PAYMENT_SAVE = "PaymentSave";

	public static final String STATUS = "STATUS";

	public static final String TRANSACTIONID = "TRANSACTIONID";

	public static final String POLICY_NO = "POLICY_NO";

	@Autowired
	private SessionFactory sessionFactory;

	@Autowired
	private WebServiceDataMiblProps miblProps;

	@Autowired
	private CommonUtil commonUtil;

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private MiblKycMiddlewareLogDetailsRepo miblKycMiddlewareLogDetailsRepo;

	@Autowired
	private MIBLQuoteDetailsRepository miblQuoteDetailsRepository;

	@Autowired
	private QuoteReqAddonsRepository quoteReqAddonsRepository;

	@Autowired
	private QuoteReqIdvDetailsRepository quoteReqIdvDetailsRepository;

	@Autowired
	private QuoteResOdPremTenureWiseDtlsRepo quoteResOdPremTenureWiseDtlsRepo;

	@Autowired
	private QuoteResAddonPremiumDtlsRepo quoteResAddonPremiumDtlsRepo;

	@Autowired
	private MiblD2CIntegrationLogDetailsRepo miblD2CIntegrationLogDetailsRepo;

	@Autowired
	private MiblMiddlewareLogDetailsRepo miblMiddlewareLogDetailsRepo;

	@SuppressWarnings("deprecation")
	@Override
	public String generateMIBLNextSeq() {

		SQLQuery sqlQuery = null;
		String generatedNumbers = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(MIBLQueries.MIBL_WEB_SEQ_GENERATOR);
			sqlQuery.addScalar("PolicyNO", StandardBasicTypes.STRING);
			generatedNumbers = (String) sqlQuery.uniqueResult();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return generatedNumbers;
	}

	@Override
	public List<String> webServiceHit(Map<String, String> hMap) {

		List<String> webServiceList = new ArrayList<>();
		String srvcTblSqlQry = null;
		Map<String, String> qryMappedData = null;
		try (Session session = sessionFactory.openSession()) {

			if (!commonUtil.isEmptyString(hMap.get(STATUS)) && hMap.get(STATUS).equals("ProposalSave")) {
				srvcTblSqlQry = "select * from " + miblProps.getServiceTable() + " where TRANSACTIONID=?";
				qryMappedData = fetchServiceListData(hMap.get(TRANSACTIONID), srvcTblSqlQry, 1);
			} else if (hMap.get(STATUS) != null && hMap.get(STATUS).equals(PAYMENT_SAVE)) {
				qryMappedData = fetchServiceListData(hMap.get(POLICY_NO), TTRN_MIBL_NEWRNE_PMNT_PLCYNO, 2);
			} else if (hMap.get(STATUS) != null && hMap.get(STATUS).equals(PROPOSAL_CANCEL))
				qryMappedData = fetchServiceListData(hMap.get(POLICY_NO), TTRN_MIBL_NEWRNE_CNCL_PLCY_NO, 3);
			else if (hMap.get(STATUS) != null && hMap.get(STATUS).equals(CPA_SAVE)) {
				qryMappedData = fetchServiceListData(hMap.get(TRANSACTIONID), TTRN_MIBL_CPA_SRVC_TRANID, 4);
			}

			if (qryMappedData == null || qryMappedData.isEmpty())
				return webServiceList;

			SimpleDateFormat resDateF;
			SimpleDateFormat resTimeF;
			Date date1;
			String resDate;
			String resTime;

			if ("ProposalSave".equals(hMap.get("STATUS"))) {

				resDateF = new SimpleDateFormat("dd/MM/yyyy");
				resTimeF = new SimpleDateFormat("hh:mm:ss a");

				date1 = new Date();
				resDate = resDateF.format(date1);
				resTime = resTimeF.format(date1);

				webServiceList
						.add(qryMappedData.get("POLICYNO") == null ? "" : qryMappedData.get("POLICYNO").toString());
				webServiceList.add(
						qryMappedData.get("PROPOSAL_NO") == null ? "" : qryMappedData.get("PROPOSAL_NO").toString());
				webServiceList.add(resDate);
				webServiceList.add(resTime);
				webServiceList.add(qryMappedData.get("STATUS") == null ? "" : qryMappedData.get("STATUS").toString());
				webServiceList.add("");
				webServiceList
						.add(qryMappedData.get("POLICYNO") == null ? "" : qryMappedData.get("POLICYNO").toString());

			} else if ("PaymentSave".equals(hMap.get("STATUS"))) {
				webServiceList.add("1");
			} else if ("ProposalCancel".equals(hMap.get("STATUS"))) {
				webServiceList.add("1");
				webServiceList.add("" + qryMappedData.get("CANCEL_NO"));
			} else if ("CPASave".equals(hMap.get("STATUS"))) {

				resDateF = new SimpleDateFormat("dd/MM/yyyy");
				resTimeF = new SimpleDateFormat("hh:mm:ss a");
				date1 = new Date();
				resDate = resDateF.format(date1);
				resTime = resTimeF.format(date1);
				webServiceList
						.add(qryMappedData.get("POLICYNO") == null ? "" : qryMappedData.get("POLICYNO").toString());
				webServiceList
						.add(qryMappedData.get("PROPOSALNO") == null ? "" : qryMappedData.get("PROPOSALNO").toString());
				webServiceList.add(resDate);
				webServiceList.add(resTime);
				webServiceList.add(qryMappedData.get("PROPOSALSTATUS") == null ? ""
						: qryMappedData.get("PROPOSALSTATUS").toString());
				webServiceList.add("");
				webServiceList
						.add(qryMappedData.get("POLICYNO") == null ? "" : qryMappedData.get("POLICYNO").toString());

			}

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return webServiceList;
	}

	public Map<String, String> fetchServiceListData(String inputValue, String query, int qryType) {

		Map<String, String> fetchServiceDataMap = new HashMap<>();
		ResultSet rs = null;
		try (Connection connection = getConnection(); PreparedStatement ps = connection.prepareStatement(query);) {

			ps.setString(1, inputValue);
			rs = ps.executeQuery();

			if (rs.next()) {

				if (qryType == 1) {
					fetchServiceDataMap.put("POLICYNO", rs.getString("POLICYNO"));
					fetchServiceDataMap.put("STATUS", rs.getString("STATUS"));
					fetchServiceDataMap.put("PROPOSAL_NO", rs.getString("PROPOSAL_NO"));
				} else if (qryType == 2)
					fetchServiceDataMap.put("STATUS", rs.getString("STATUS"));
				else if (qryType == 3) {
					fetchServiceDataMap.put("CANCEL_NO", rs.getString("CANCEL_NO"));
					fetchServiceDataMap.put("STATUS", rs.getString("STATUS"));
				}
				else if (qryType == 4) {
					fetchServiceDataMap.put("POLICYNO", rs.getString("POLICYNO"));
					fetchServiceDataMap.put("PROPOSALSTATUS", rs.getString("PROPOSALSTATUS"));
					fetchServiceDataMap.put("PROPOSALNO", rs.getString("PROPOSALNO"));
				}

			}

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		} finally {
			JdbcUtils.closeResultSet(rs);
		}

		return fetchServiceDataMap;
	}

	public Connection getConnection() throws SQLException {
		return sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class)
				.getConnection();
	}

	@Override
	public boolean updateWebService(Map<String, String> hmap, Map<String, String> Hmap) {

		boolean returnF = false;
		List<String> webServiceList = null;
		Object[] obj = null;
		String query = null;

		try {

			if ("ProposalSave".equals(Hmap.get("STATUS"))) {

				query = MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_1;
				webServiceList = fetchBasicListQry(query, "DB_COLUMN_NAME");

				if (webServiceList != null && !webServiceList.isEmpty()) {
					int size = webServiceList.size();
					obj = new Object[size + 2];
					String Key = "";

					query = "UPDATE " + miblProps.getServiceTable() + " set ";

					for (int i = 0; i < size; ++i) {
						Key = webServiceList.get(i);
						obj[i] = hmap.get(Key);
						query = query + Key + "=";
						query = query + "?,";
					}

					obj[size] = Hmap.get("RESPONSE_TIME");
					obj[size + 1] = Hmap.get("TRANSACTIONID");

				}
				query = query + " RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1) where TRANSACTIONID=? ";

			} else if ("CPASave".equals(Hmap.get("STATUS"))) {

				query = MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_4;
				webServiceList = fetchBasicListQry(query, "DB_COLUMN_NAME");

				if (webServiceList != null && !webServiceList.isEmpty()) {
					int size = webServiceList.size();
					obj = new Object[size + 2];
					String Key = "";
					query = "UPDATE OEM_MIBL_CPA_INS set ";

					for (int i = 0; i < size; ++i) {
						Key = webServiceList.get(i);
						obj[i] = hmap.get(Key);
						query = query + Key + "=";
						query = query + "?,";
					}

					obj[size] = Hmap.get("RESPONSE_TIME");
					obj[size + 1] = Hmap.get("TRANSACTIONID");
				}

				query = query + " RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1) where TRANSACTIONID=? ";

			} else if ("ProposalCancel".equals(Hmap.get("STATUS"))) {

				query = MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_3;
				webServiceList = fetchBasicListQry(query, "DB_COLUMN_NAME");

				if (webServiceList != null && !webServiceList.isEmpty()) {

					int size = webServiceList.size();

					obj = new Object[size + 2];
					String Key = "";
					query = "UPDATE OEM_MIBL_INS_CANCEL set ";

					for (int i = 0; i < size; ++i) {
						Key = webServiceList.get(i);
						obj[i] = hmap.get(Key);
						query = query + Key + "=";
						query = query + "?,";
					}

					obj[size] = Hmap.get("RESPONSE_TIME");
					obj[size + 1] = Hmap.get("POLICY_NO");
				}

				query = query + " RES_TIME=?, REQ_COUNT=(NVL(REQ_COUNT,0)+1) where INSPOLICYNO=? ";

			} else if ("PaymentSave".equals(Hmap.get("STATUS"))) {

				query = MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_2;
				List<Object[]> webServiceObjList = fetchTwoDimensionalData(query);

				if (webServiceObjList != null && !webServiceObjList.isEmpty()) {
					int size = webServiceObjList.size();
					obj = new Object[size + 2];
					String Key = "";
					String mapField = "";
					query = "UPDATE OEM_MIBL_PAYMENT set ";

					for (int i = 0; i < size; ++i) {
						Object[] objectsArr = webServiceObjList.get(i);
						Key = objectsArr[0] != null ? String.valueOf(objectsArr[0]) : null;
						mapField = objectsArr[1] != null ? String.valueOf(objectsArr[1]) : null;
						obj[i] = hmap.get(mapField);
						query = query + Key + "=";
						query = query + "?,";
					}

					obj[size] = Hmap.get("RESPONSE_TIME");
					obj[size + 1] = Hmap.get("POLICY_NO");
				}

				query = query + " RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1) where INSPOLICYNO=? ";
			}

			for(int j = 0; j < obj.length; j++) {
				if(obj[j] == null) {
					obj[j] = "";
				}
			}

			int isPersisted = persistQryInfo(query, obj);

			if (isPersisted > 0) {
				log.info("The Hit Table is Updated");
				returnF = true;
			} else {
				log.info("The Hit Table Not Updated");
				returnF = true;
			}

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return returnF;
	}

	@SuppressWarnings({ "deprecation", "unchecked" })
	public List<String> fetchBasicListQry(String query, String columnName) {

		SQLQuery sqlQuery = null;
		List<String> fetchList = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(query);
			sqlQuery.addScalar(columnName, StandardBasicTypes.STRING);
			fetchList = sqlQuery.list();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return fetchList;
	}

	@SuppressWarnings({ "rawtypes", "deprecation", "unchecked" })
	@Override
	public List<Object[]> fetchTwoDimensionalData(String query) {

		SQLQuery sqlQuery = null;
		List<Object[]> twoDimList = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(query);
			twoDimList = sqlQuery.list();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return twoDimList;
	}

	@SuppressWarnings({ "deprecation", "unchecked" })
	public int isSavedObject(String query) {

		log.info("--- Enter into isSavedObject ------");

		SQLQuery sqlQuery = null;
		org.hibernate.Transaction transaction = null;
		int isPersisted = 0;
		try(Session session = sessionFactory.openSession()) {
			
			transaction = session.beginTransaction();
			sqlQuery = session.createSQLQuery(query);
			sqlQuery.executeUpdate();
			transaction.commit();
			isPersisted = 1;
		} catch (Exception e) {
			log.error(e.getMessage(),e);
			if(transaction != null)
				transaction.rollback();
		}
		
		log.info("--- Exit from isSavedObject ------");
		
		return isPersisted;
	}

	@SuppressWarnings({ "deprecation", "unchecked" })
	public int isSavedObject(String query, String params) {

		SQLQuery sqlQuery = null;
		int isPersisted = 0;
		org.hibernate.Transaction tx = null;
		try (Session session = sessionFactory.openSession()) {

			for (int i = 0; i < params.length(); i++) {

			}

			tx = session.beginTransaction();
			sqlQuery = session.createSQLQuery(query);

			if (tx != null)
				tx.commit();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
			if (tx != null)
				tx.rollback();
		}

		return isPersisted;
	}

	@SuppressWarnings({ "deprecation", "unchecked", "unused" })
	public List<String> saveProposal(Map<String, String> hmap, String maanSeq) {

		SQLQuery sqlQuery = null;
		String query = null;
		List<String> SaveF = new ArrayList();
		SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
		String PropVal = "";
		String polyVal = "";
		maanSeq = generateMIBLNextSeq();
		new Date();
		org.hibernate.Transaction tx = null;
		String ERR_MSG = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_1);
			sqlQuery.addScalar("DB_COLUMN_NAME", StandardBasicTypes.STRING);
			List<String> list = sqlQuery.list();

			tx = session.beginTransaction();
			if (list != null && list.size() > 0) {
				Object[] obj = new Object[list.size() + 4];
				String Key = "";
				String Querey = " values(";
				query = "INSERT into " + miblProps.getServiceTable() + " (";

				int j;
				for (j = 0; j < list.size(); ++j) {
					Key = list.get(j);
					obj[j] = hmap.get(Key);
					query = query + Key + ",";
					Querey = Querey + "?,";
				}

				log.info("VehicleType= " + hmap.get("VehicleType"));
				log.info("InsCoverType= " + hmap.get("InsCoverType"));
				log.info("LeadBy= " + hmap.get("LeadBy"));

				if ((hmap.get("TransactionID")).toString().contains("MAAN")) {
					polyVal = "DUM" + maanSeq;
					PropVal = maanSeq;
				} else {
					Map map;
					String polyquery;
					List polylist;
					if (hmap.get("LeadBy") != null && !((String) hmap.get("LeadBy")).equals("")
							&& ((String) hmap.get("LeadBy")).equalsIgnoreCase("D")) {
						if (hmap.get("InsCoverType") != null && !((String) hmap.get("InsCoverType")).equals("")
								&& ((String) hmap.get("InsCoverType")).equalsIgnoreCase("P")) {
							if (hmap.get("VehicleType") != null && !((String) hmap.get("VehicleType")).equals("")
									&& (hmap.get("VehicleType")).equalsIgnoreCase(miblProps.getProductCode())) {
								polyquery = "";
								if (hmap.get("Current_policy_Tenure") != null
										&& !"".equals(hmap.get("Current_policy_Tenure"))
										&& hmap.get("TPCURRENT_POLICY_TENURE") != null
										&& !"".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& "1".equals(hmap.get("Current_policy_Tenure"))
										&& "3".equals(hmap.get("TPCURRENT_POLICY_TENURE"))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue9();
									}

									polyquery = "Select MIBL_LTBUNDPOLICY_SEQ.Nextval PolicyNO From dual";
								} else if(hmap.get("Current_policy_Tenure") != null
										&& !"".equals(hmap.get("Current_policy_Tenure"))
										&& hmap.get("TPCURRENT_POLICY_TENURE") != null
										&& !"".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& "3".equals(hmap.get("Current_policy_Tenure"))
										&& "3".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& hmap.get("InsPolicyType") != null
										&& !"".equals(hmap.get("InsPolicyType"))
										&& "N".equals(hmap.get("InsPolicyType"))
										&& hmap.get("VehicleClass") != null
										&& !"".equals(hmap.get("VehicleClass"))
										&& "P".equals(hmap.get("VehicleClass"))
										&& hmap.get("VehicleIDV") != null
										&& !"".equals(hmap.get("VehicleIDV"))
										&& hmap.get("IDV_Tenure2") != null
										&& !"".equals(hmap.get("IDV_Tenure2"))
										&& hmap.get("IDV_Tenure3") != null
										&& !"".equals(hmap.get("IDV_Tenure3"))) {
									polyVal = miblProps.getXmlValue14();
									polyquery = "Select MIBL_LTBUNDPOLICY_SEQ.Nextval PolicyNO From dual";
								}else {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue1();
									}

									polyquery = "Select MIBL_PVT_SEQ.Nextval PolicyNO From dual";
								}

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {
									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							} else {
								polyquery = "";
								if (hmap.get("VehicleType") != null && !"".equals(hmap.get("VehicleType"))
										&& ("MIS".equalsIgnoreCase((String) hmap.get("VehicleType"))
												|| "GCV".equalsIgnoreCase((String) hmap.get("VehicleType")))
										&& hmap.get("Make") != null && !"".equals(hmap.get("Make"))
										&& ("MT".equalsIgnoreCase((String) hmap.get("Make"))
												|| "ST".equalsIgnoreCase((String) hmap.get("Make")))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue12();
									}

									polyquery = "select MIBL_NEWCOMM_SEQ.nextval PolicyNO from dual";
								} else if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue2();
									polyquery = "select MIBL_COMM_SEQ.nextval PolicyNO from dual";
								}

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {

									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0));
								}
							}
						} else if (hmap.get("InsCoverType") != null && !((String) hmap.get("InsCoverType")).equals("")
								&& ((String) hmap.get("InsCoverType")).equalsIgnoreCase("L")) {
							if (hmap.get("VehicleType") != null && !((String) hmap.get("VehicleType")).equals("")
									&& ((String) hmap.get("VehicleType"))
											.equalsIgnoreCase(miblProps.getProductCode())) {
								if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue13();
								}

								polyquery = "Select MIBL_PVT_SEQ.Nextval PolicyNO From dual";

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {
									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							} else {
								polyquery = "";
								if (hmap.get("VehicleType") != null && !"".equals(hmap.get("VehicleType"))
										&& ("MIS".equalsIgnoreCase((String) hmap.get("VehicleType"))
												|| "GCV".equalsIgnoreCase((String) hmap.get("VehicleType")))
										&& hmap.get("Make") != null && !"".equals(hmap.get("Make"))
										&& ("MT".equalsIgnoreCase((String) hmap.get("Make"))
												|| "ST".equalsIgnoreCase((String) hmap.get("Make")))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue12();
									}

									polyquery = "select MIBL_NEWCOMM_SEQ.nextval PolicyNO from dual";
								} else if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue4();
									polyquery = "select MIBL_COMM_SEQ.nextval PolicyNO from dual";
								}

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {
									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							}
						} else if(StringUtils.isNotBlank(hmap.get("InsPolicyType")) 
								&& StringUtils.isNotBlank(hmap.get("VehicleType")) && (hmap.get("VehicleType")).equalsIgnoreCase(miblProps.getProductCode()) 
								&& StringUtils.isNotBlank(hmap.get("InsCoverType")) 
								&& ((hmap.get("InsCoverType")).equalsIgnoreCase("O") || (hmap.get("InsCoverType")).equalsIgnoreCase("S"))) {

							polyVal = miblProps.getXmlValue10();
							polyquery = "SELECT LPAD(MIBL_ODONLY_POLICY.NEXTVAL,6,0) PolicyNO FROM DUAL";
							polylist = sequenceGeneratorNextVal(polyquery);
							if(polylist != null && !polylist.isEmpty() && polylist.size() > 0) {
								polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
							}
						}
					} else if (hmap.get("LeadBy") != null && !((String) hmap.get("LeadBy")).equals("")) {
						if (hmap.get("InsCoverType") != null && !((String) hmap.get("InsCoverType")).equals("")
								&& ((String) hmap.get("InsCoverType")).equalsIgnoreCase("P")) {
							if (hmap.get("VehicleType") != null && !((String) hmap.get("VehicleType")).equals("")
									&& ((String) hmap.get("VehicleType")).equalsIgnoreCase("PCP")) {
								if(hmap.get("Current_policy_Tenure") != null
										&& !"".equals(hmap.get("Current_policy_Tenure"))
										&& hmap.get("TPCURRENT_POLICY_TENURE") != null
										&& !"".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& "3".equals(hmap.get("Current_policy_Tenure"))
										&& "3".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& hmap.get("InsPolicyType") != null
										&& "N".equals(hmap.get("InsPolicyType"))
										&& hmap.get("VehicleClass") != null
										&& "P".equals(hmap.get("VehicleClass"))
										&& hmap.get("VehicleIDV") != null
										&& hmap.get("IDV_Tenure2") != null
										&& hmap.get("IDV_Tenure3") != null) {
									polyVal = miblProps.getXmlValue14();
									polyquery = "Select MIBL_LTBUNDPOLICY_SEQ.Nextval PolicyNO From dual";
								}else if (hmap.get("Current_policy_Tenure") != null
										&& !"".equals(hmap.get("Current_policy_Tenure"))
										&& hmap.get("TPCURRENT_POLICY_TENURE") != null
										&& !"".equals(hmap.get("TPCURRENT_POLICY_TENURE"))
										&& "1".equals(hmap.get("Current_policy_Tenure"))
										&& "3".equals(hmap.get("TPCURRENT_POLICY_TENURE"))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue9();
									}

									polyquery = "Select MIBL_LTBUNDPOLICY_SEQ.Nextval PolicyNO From dual";
								} else {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue5();
									}
	
									polyquery = "Select MIBL_PVT_SEQ.Nextval PolicyNO From dual";
								}
								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {

									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							} else {
								polyquery = "";
								if (hmap.get("VehicleType") != null && !"".equals(hmap.get("VehicleType"))
										&& ("MIS".equalsIgnoreCase((String) hmap.get("VehicleType"))
												|| "GCV".equalsIgnoreCase((String) hmap.get("VehicleType")))
										&& hmap.get("Make") != null && !"".equals(hmap.get("Make"))
										&& ("MT".equalsIgnoreCase((String) hmap.get("Make"))
												|| "ST".equalsIgnoreCase((String) hmap.get("Make")))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue12();
									}

									polyquery = "select MIBL_NEWCOMM_SEQ.nextval PolicyNO from dual";
								} else if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue6();
									polyquery = "select MIBL_COMM_SEQ.nextval PolicyNO from dual";
								}

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {

									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							}
						} else if (hmap.get("InsCoverType") != null && !((String) hmap.get("InsCoverType")).equals("")
								&& ((String) hmap.get("InsCoverType")).equalsIgnoreCase("L")) {
							if (hmap.get("VehicleType") != null && !((String) hmap.get("VehicleType")).equals("")
									&& ((String) hmap.get("VehicleType")).equalsIgnoreCase("PCP")) {
								if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue7();
								}

								polyquery = "Select MIBL_PVT_SEQ.Nextval PolicyNO From dual";
								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {

									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							} else {
								polyquery = "";
								if (hmap.get("VehicleType") != null && !"".equals(hmap.get("VehicleType"))
										&& ("MIS".equalsIgnoreCase((String) hmap.get("VehicleType"))
												|| "GCV".equalsIgnoreCase((String) hmap.get("VehicleType")))
										&& hmap.get("Make") != null && !"".equals(hmap.get("Make"))
										&& ("MT".equalsIgnoreCase((String) hmap.get("Make"))
												|| "ST".equalsIgnoreCase((String) hmap.get("Make")))) {
									if (hmap.get("InsPolicyType") != null
											&& !((String) hmap.get("InsPolicyType")).equals("")) {
										polyVal = miblProps.getXmlValue12().toString();
									}

									polyquery = "select MIBL_NEWCOMM_SEQ.nextval PolicyNO from dual";
								} else if (hmap.get("InsPolicyType") != null
										&& !((String) hmap.get("InsPolicyType")).equals("")) {
									polyVal = miblProps.getXmlValue8();
									polyquery = "select MIBL_COMM_SEQ.nextval PolicyNO from dual";
								}

								polylist = sequenceGeneratorNextVal(polyquery);
								if (polylist != null && polylist.size() > 0) {

									polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
								}
							}
						} else if(StringUtils.isNotBlank(hmap.get("InsPolicyType")) 
								&& StringUtils.isNotBlank(hmap.get("VehicleType")) && (hmap.get("VehicleType")).equalsIgnoreCase(miblProps.getProductCode()) 
								&& StringUtils.isNotBlank(hmap.get("InsCoverType")) 
								&& ((hmap.get("InsCoverType")).equalsIgnoreCase("O") || (hmap.get("InsCoverType")).equalsIgnoreCase("S"))) {

							polyVal = miblProps.getXmlValue10();
							polyquery = "SELECT LPAD(MIBL_ODONLY_POLICY.NEXTVAL,6,0) PolicyNO FROM DUAL";
							polylist = sequenceGeneratorNextVal(polyquery);
							if(polylist != null && !polylist.isEmpty() && polylist.size() > 0) {
								polyVal = polyVal + (polylist.get(0) == null ? "" : polylist.get(0).toString());
							}
						}
					}

					polyquery = "Select MIBL_Proposal_SEQ.Nextval From Dual";
					polylist = sequenceGeneratorNextVal(polyquery);
					if (polylist != null && polylist.size() > 0) {

						PropVal = polylist.get(0) == null ? "" : polylist.get(0).toString();
					}
				}

				if(polyVal != null && !polyVal.isEmpty()) {
					polyVal += "000100";
				}

				obj[list.size()] = hmap.get("REQUEST_TIME");
				obj[list.size() + 1] = PropVal;
				obj[list.size() + 2] = polyVal;
				obj[list.size() + 3] = "1";
				log.info("PolicyNo = " + polyVal + " Proposal No:" + PropVal);

				for (j = 0; j < obj.length; ++j) {
					if (obj[j] == null) {
						obj[j] = "";
					}
				}

				query = query + " REQUEST_TIME,PROPOSAL_NO,POLICYNO,STATUS )";
				Querey = Querey + " ?,?,?,?)";
				query = query + Querey;
				log.info("INSERT QUERY FOR PROPOSAL ==> " + query);
				log.info("Args==> " + Arrays.toString(obj));
				log.info("Obj = " + obj.length);
				j = persistQryInfo(query, obj);
				if (j > 0) {
					SimpleDateFormat resDateF = new SimpleDateFormat("dd/MM/yyyy");
					SimpleDateFormat resTimeF = new SimpleDateFormat("hh:mm:ss a");
					Date date1 = new Date();
					String resDate = resDateF.format(date1);
					String resTime = resTimeF.format(date1);
					SaveF.add(polyVal);
					SaveF.add(PropVal);
					SaveF.add(resDate);
					SaveF.add(resTime);
					SaveF.add("1");
					SaveF.add("");
					SaveF.add(polyVal);
				} else {
					SaveF = null;
				}
			} else {
				SaveF = null;
			}
		} catch (Exception var24) {
			SaveF = null;
			ERR_MSG = var24.getMessage().toString();
			if (ERR_MSG != null && ERR_MSG.length() > 0 && ERR_MSG.length() > 4000) {
				ERR_MSG = ERR_MSG.substring(0, 3990);
			}

			log.error(var24.getMessage(), var24);
		} finally {
			hmap.put("POLICY_NO", (String) hmap.get("PrevPolicyNo"));
			hmap.put("PRE_POLICY_NO", (String) hmap.get("PrevPolicyNo"));
			hmap.put("PROPOSAL_NO", "");
			hmap.put("STATUS", "ProposalSave");
			hmap.put("ERR_MSG", ERR_MSG);
			Date date = new Date();
			hmap.put("RESPONSE_TIME", sf.format(date));
			hmap.put("PROCESS_TYPE", "Proposal Insert");
			Object[] obj1 = new Object[] { hmap.get("RESPONSE_TIME"), polyVal };
			query = "Update " + miblProps.getServiceTable() + "  SET RESPONSE_TIME=? where POLICYNO=? ";
			persistQryInfo(query, obj1);
			updateWebServiceHit(hmap);
		}

		return SaveF;
	}

	@SuppressWarnings({ "deprecation", "unchecked" })
	@Override
	public List<Object> sequenceGeneratorNextVal(String query) {

		SQLQuery sqlQuery = null;
		List<Object> sequenceGenList = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(query);
			sequenceGenList = sqlQuery.list();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return sequenceGenList;
	}

	public int persistQryInfo(String query, Object[] paramObj) {

		int isPersisted = 0;
		SQLQuery sqlQuery = null;
		Transaction transaction = null;
		try (Session session = sessionFactory.openSession()) {
			transaction = session.beginTransaction();
			sqlQuery = session.createSQLQuery(query);

			log.info("List of Column Values:: " + Arrays.toString(paramObj));
			for (int i = 0; i < paramObj.length; i++) {
				sqlQuery.setParameter((i + 1), paramObj[i]);
			}

			sqlQuery.executeUpdate();
			transaction.commit();
			isPersisted = 1;

		} catch (Exception e) {
			log.error(e.getMessage(), e);
			if (transaction != null)
				transaction.rollback();
		}

		return isPersisted;

	}

	public boolean updateWebServiceHit(Map<String, String> Hmap) {
		boolean ReturnF = false;
		SQLQuery sqlQuery = null;
		Transaction transaction = null;
		String query = null;

		try (Session session = sessionFactory.openSession()) {
			/*
			 * transaction = session.beginTransaction(); sqlQuery =
			 * session.createSQLQuery(query);
			 */
			Object[] obj = new Object[] { Hmap.get("RESPONSE_TIME"), Hmap.get("POLICY_NO") };
			if (Hmap.get("STATUS") != null && ((String) Hmap.get("STATUS")).equals("ProposalSave")) {
				query = "Update " + miblProps.getServiceTable()
						+ "  SET RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1) where PREVPOLICYNO=? ";
			} else if (Hmap.get("STATUS") != null && ((String) Hmap.get("STATUS")).equals("PaymentSave")) {
				query = "Update OEM_MIBL_PAYMENT  SET RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1) where INSPOLICYNO=? ";
			} else if (Hmap.get("STATUS") != null && ((String) Hmap.get("STATUS")).equals("ProposalCancel")) {
				query = "Update OEM_MIBL_INS_CANCEL  SET RES_TIME=?, req_COUNT=(NVL(req_COUNT,0)+1)  where INSPOLICYNO=? ";
			} else if (Hmap.get("STATUS") != null && ((String) Hmap.get("STATUS")).equals("CPASave")) {
				query = "Update OEM_MIBL_CPA_INS  SET RESPONSE_TIME=?, REQUEST_COUNT=(NVL(REQUEST_COUNT,0)+1)  where POLICYNO=? ";
			}

			int S = persistQryInfo(query, obj);
			if (S > 0) {
				log.info("The Hit Table is Updated");
				ReturnF = true;
			} else {
				log.info("The Hit Table Not Updated");
				ReturnF = false;
			}
		} catch (Exception var6) {
			log.error(var6.getMessage(), var6);
		}

		return ReturnF;
	}

	@SuppressWarnings({ "rawtypes", "deprecation", "unchecked" })
	public List SaveCPAProposal(Map<String, String> hmap, String maanSeq) {

		SQLQuery sqlQuery = null;

		String query = null;
		List<String> SaveF = new ArrayList();
		SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
		String PropVal = "";
		String polyVal = "";
		new Date();

		String ERR_MSG = null;
		try (Session session = sessionFactory.openSession()) {
			sqlQuery = session.createSQLQuery(MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_4);
			sqlQuery.addScalar("DB_COLUMN_NAME", StandardBasicTypes.STRING);
			List<String> listColumns = sqlQuery.list();
			if (listColumns != null && listColumns.size() > 0) {
				Object[] obj = new Object[listColumns.size() + 4];
				String Key = "";
				String Querey = " values(MIBL_Web_Service_Seq.nextval,";
				query = "INSERT into OEM_MIBL_CPA_INS (ID,";

				List<String> columnNamesList = new ArrayList<>(listColumns);
				int j;
				for (j = 0; j < listColumns.size(); ++j) {
					Key = listColumns.get(j);
					obj[j] = hmap.get(Key);
					query = query + Key + ",";
					Querey = Querey + "?,";
				}

				log.info("LeadBy= " + (String) hmap.get("LeadBy"));
				if (String.valueOf(hmap.get("TransactionID")).contains("MAAN")) {
					polyVal = "DUM" + maanSeq;
					PropVal = maanSeq;
				} else {
					if (hmap.get("InsPolicyType") != null && !((String) hmap.get("InsPolicyType")).equals("")) {
						polyVal = miblProps.getPerfix();
					}

					//String polyquery = "SELECT LPAD(MIBL_CPA_POLICY.NEXTVAL,6,0) as lpad FROM DUAL";
					String polyquery = "SELECT MIBL_CPA_POLICY.NEXTVAL as lpad FROM DUAL";
					String polyseq = fetchSeqGeneratorValue(polyquery, "lpad");
					polyVal = polyVal + polyseq;
					String porpquery = "Select MIBL_CPA_PROPOSAL.Nextval From Dual";
					List porplist = sequenceGeneratorNextVal(porpquery);
					if (porplist != null && porplist.size() > 0) {
						PropVal = porplist.get(0) != null ? porplist.get(0).toString() : "";
					}
				}

				if(polyVal != null && !polyVal.isEmpty()) {
					polyVal += "000100";
				}

				obj[listColumns.size()] = hmap.get("REQUEST_TIME");
				obj[listColumns.size() + 1] = PropVal;
				obj[listColumns.size() + 2] = polyVal;
				obj[listColumns.size() + 3] = "1";
				log.info("PolicyNo = " + polyVal + " Proposal No:" + PropVal);

				for (j = 0; j < obj.length; ++j) {
					if (obj[j] == null) {
						obj[j] = "";
					}
				}

				columnNamesList.addAll(Arrays.asList("REQUEST_TIME", "PROPOSALNO", "POLICYNO", "PROPOSALSTATUS"));
				query = query + " REQUEST_TIME,PROPOSALNO,POLICYNO,PROPOSALSTATUS )";
				Querey = Querey + " ?,?,?,?)";
				query = query + Querey;
				log.info("INSERT QUERY FOR PROPOSAL ==> " + query);
				log.info("Args==> " + Arrays.toString(obj));
				log.info("Obj = " + obj.length);
				TTRNMiblCPAService ttrnMiblCPAService = new TTRNMiblCPAService();
				for (int i = 0; i < obj.length; i++) {
					commonUtil.setTTRNServiceData(ttrnMiblCPAService, columnNamesList.get(i), obj[i]);
				}

				Transaction transaction = null;
				try {
					transaction = session.beginTransaction();
					session.save(ttrnMiblCPAService);
					transaction.commit();

				} catch (Exception e) {
					log.error(e.getMessage(), e);
					if (transaction != null)
						transaction.rollback();
				}

				// j = persistQryInfo(query, obj);
				if (j > 0) {
					SimpleDateFormat resDateF = new SimpleDateFormat("dd/MM/yyyy");
					SimpleDateFormat resTimeF = new SimpleDateFormat("hh:mm:ss a");
					Date date1 = new Date();
					String resDate = resDateF.format(date1);
					String resTime = resTimeF.format(date1);
					SaveF.add(polyVal);
					SaveF.add(PropVal);
					SaveF.add(resDate);
					SaveF.add(resTime);
					SaveF.add("1");
					SaveF.add("");
					SaveF.add(polyVal);
				} else {
					SaveF = null;
				}
			} else {
				SaveF = null;
			}
		} catch (Exception var24) {
			SaveF = null;
			ERR_MSG = var24.getMessage().toString();
			if (ERR_MSG != null && ERR_MSG.length() > 0 && ERR_MSG.length() > 4000) {
				ERR_MSG = ERR_MSG.substring(0, 3990);
			}

			log.error(var24.getMessage(), var24);
		} finally {
			hmap.put("POLICYNO", (String) hmap.get("PrevPolicyNo"));
			hmap.put("PREVPOLICYNO", (String) hmap.get("PrevPolicyNo"));
			hmap.put("PROPOSALNO", "");
			hmap.put("STATUS", "CPASave");
			hmap.put("ERR_MSG", ERR_MSG);
			Date date = new Date();
			hmap.put("RESPONSE_TIME", sf.format(date));
			hmap.put("PROCESS_TYPE", "CPA Insert");
			Object[] obj1 = new Object[] { hmap.get("RESPONSE_TIME"), polyVal };
			query = "Update OEM_MIBL_CPA_INS  SET RESPONSE_TIME=? where POLICYNO=? ";
			persistQryInfo(query, obj1);
			updateWebServiceHit(hmap);
		}

		return SaveF;
	}
  

	@Async("threadPoolTaskExecutor")
	public void xmlThread(MiblXMLthread miblXMLthread) {
		try (Session session = sessionFactory.openSession()) {

			String requestXML = miblXMLthread.getRequestXML();
			String responseXML = miblXMLthread.getResponseXML();
			String requestTime = miblXMLthread.getRequestTime();
			String requestDate = miblXMLthread.getRequestDate();
			String insDetail = miblXMLthread.getInsDetail();
			String policyNo = miblXMLthread.getPolicyNo();
			String requestType = miblXMLthread.getRequestType();
			String responseTime = miblXMLthread.getResponseTime();
			String policyCommPref = miblXMLthread.getPolicyCommPref();
			

			String query = "";
			if (insDetail.equalsIgnoreCase("inserted")) {
				if ((policyNo != null) && (!"".equals(policyNo)) && ("Policy".equals(requestType))
						&& (policyNo.contains(policyCommPref))) {
					query = "UPDATE OEM_MIBL_INS TMN SET VEHICLECLASS=(SELECT WEBSERVICE_PRODUCT_CODE FROM MASTER_PRODUCT_DTLS TP WHERE TP.MFR_ID = 109 AND POLICY_START_WORD=TMN.VEHICLETYPE AND TP.ACTIVE=1) WHERE POLICYNO=? AND VEHICLECLASS!='P'";
					Object[] args = new Object[1];
					args[0] = policyNo;
					persistQryInfo(query, args);
				}
				if("CPA".equals(requestType)) {
					query = "INSERT INTO OEM_MIBL_SERVICE_LOG(SNO,REQUEST_XML,RESPONSE_XML,REQUEST_TIME,RESPONSE_TIME,POLICYNO,Request_type,request_count) VALUES(MIBL_REQUEST_SEQ.NEXTVAL,?,?,?,(select max(RESPONSE_TIME) from OEM_MIBL_CPA_INS  where POLICYNO='"
							+ policyNo + "'),'" + policyNo
							+ "',?,(select max(tas.REQUEST_COUNT) from OEM_MIBL_CPA_INS tas where tas.POLICYNO='"
							+ policyNo + "'))";
				} else if(requestType.equalsIgnoreCase("Cancellation")) {
					query = "INSERT INTO OEM_MIBL_SERVICE_LOG(SNO,REQUEST_XML,RESPONSE_XML,REQUEST_TIME,RESPONSE_TIME,POLICYNO,Request_type,request_count) VALUES(MIBL_REQUEST_SEQ.NEXTVAL,?,?,?,(select max(RES_TIME) from OEM_MIBL_INS_CANCEL  where INSPOLICYNO='"
							+ policyNo + "'),'" + policyNo
							+ "',?,(select max(tas.REQ_COUNT) from OEM_MIBL_INS_CANCEL tas where tas.INSPOLICYNO='"
							+ policyNo + "'))";
				} else if("Payment".equalsIgnoreCase(requestType)) {
					query = "INSERT INTO OEM_MIBL_SERVICE_LOG (SNO,REQUEST_XML,RESPONSE_XML,REQUEST_TIME,RESPONSE_TIME,POLICYNO,Request_type,request_count) values ("
							+ "MIBL_REQUEST_SEQ.NEXTVAL,?,?,?,(SELECT MAX(A.RESPONSE_TIME) FROM OEM_MIBL_PAYMENT A WHERE A.INSPOLICYNO = '"+ policyNo +"'),'"+ policyNo +"',?,(SELECT MAX(B.REQUEST_COUNT) FROM OEM_MIBL_PAYMENT B WHERE B.INSPOLICYNO = '"+ policyNo +"')"
							+ ")";
				} else {
					query = "INSERT INTO OEM_MIBL_SERVICE_LOG(SNO,REQUEST_XML,RESPONSE_XML,REQUEST_TIME,RESPONSE_TIME,POLICYNO,Request_type,request_count) VALUES(MIBL_REQUEST_SEQ.NEXTVAL,?,?,?,(select max(RESPONSE_TIME) from OEM_MIBL_INS  where POLICYNO='"
							+ policyNo + "'),'" + policyNo
							+ "',?,(select max(tas.REQUEST_COUNT) from OEM_MIBL_INS tas where tas.POLICYNO='" + policyNo
							+ "'))";
				}
			} else {
				query = "INSERT INTO OEM_MIBL_SERVICE_LOG(SNO,REQUEST_XML,RESPONSE_XML,REQUEST_TIME,RESPONSE_TIME,Request_type) VALUES(MIBL_REQUEST_SEQ.NEXTVAL,?,?,?,'"
						+ responseTime + "',?)";
			}
			log.info("Inside MiblXMLthread : Query ==> " + query);
			persistQryInfo(query, new Object[] { requestXML, responseXML, requestTime, requestType });
		} catch (Exception e) {
			log.info("Inside MiblXMLthread : Insert fails");
			log.error(e.getMessage(), e);
		}
	}

	public int savePaymetDetail(Map<String, String> hmap) {
		SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
		Boolean Val = false;
		new Date();
		String query = null;
		String errMsg = null;
		try(Session session = sessionFactory.openSession()) {
			try {
				List<Object[]> list = fetchTwoDimensionalData(MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_5);
				if(list == null || list.size() <= 0) {
					return 0;
				}

				Object[] obj = new Object[list.size() + 1];
				String Key = "";
				String mapField = "";
				String Querey = " values(TTRNMIBLNEWRNECANSEQ.nextval,";
				query = "INSERT into OEM_MIBL_PAYMENT (id,";

				int b;
				for(b = 0; b < list.size(); ++b) {
					Object[] objects = list.get(b);
					Key = objects[0] != null ? String.valueOf(objects[0]) : "";
					mapField = objects[1] != null ? String.valueOf(objects[1]) : "";
					obj[b] = hmap.get(mapField);
					query = query + Key + ",";
					Querey = Querey + "trim(?),";
				}

				obj[list.size()] = hmap.get("REQUEST_TIME");

				for(b = 0; b < obj.length; ++b) {
					if(obj[b] == null) {
						obj[b] = "";
					}
				}

				query = query + " REQUEST_TIME)";
				Querey = Querey + " ?)";
				query = query + Querey;
				log.info("========= THE INSERT QUERY FOR PAYMENT =====");
				log.info("  " + query);
				b = persistQryInfo(query, obj);
				query = "update " + miblProps.getServiceTable()
				+ " TANS Set Payment_Yn='Y',Reconciledchequeno =substr(trim('"
				+ (String) hmap.get("ReconciledChequeNo") + "'),1,100), Reconciledchequedate=substr(trim('"
				+ (String) hmap.get("ReconciledChequeDate") + "'),1,50),Reconciledchequebank=substr(trim('"
				+ (String) hmap.get("ReconciledChequeBank") + "'),1,100), Reconciledchequebranch=substr(trim('"
				+ (String) hmap.get("ReconciledChequeBranch") + "'),1,100),Reconciledchequeamount=substr(trim('"
				+ (String) hmap.get("ReconciledChequeAmount")
				+ "'),1,100), Reconciledchequeissuedby=substr(trim('"
				+ (String) hmap.get("ReconciledChequeIssuedBy") + "'),1,1), "
				+ "UNIQUEREFERENCENO = trim('" + (String) hmap.get("UniqueReferenceNo") + "'), "
				+ "PAYINSLIPNO = trim('" + (String) hmap.get("PayInSlipNo") + "')"
				+ " Where POLICYNO ='"
				+ (String) hmap.get("InsPolicyNo") + "' and  Payment_Yn is null";
				isSavedObject(query);
				int var14;
				if(b <= 0) {
					log.info("The Payment Detail Not Saved....!");
					var14 = b;
					return var14;
				}

				log.info("The Payment Detail Successfully Saved....!");
				var14 = b;

				return var14;
			} catch(Exception var17) {
				errMsg = var17.getMessage().toString();
				if(errMsg != null && errMsg.length() > 0 && errMsg.length() > 4000) {
					errMsg = errMsg.substring(0, 3990);
				}
				log.error(var17.getMessage(), var17);
			}

		} finally {
			hmap.put("POLICY_NO", (String) hmap.get("InsPolicyNo"));
			hmap.put("PRE_POLICY_NO", (String) hmap.get("PrevPolicyNo"));
			hmap.put("PROPOSAL_NO", "");
			hmap.put("STATUS", "PaymentSave");
			hmap.put("ERR_MSG", errMsg);
			Date date = new Date();
			hmap.put("RESPONSE_TIME", sf.format(date));
			hmap.put("PROCESS_TYPE", "Payment Insert");
			updateWebServiceHit(hmap);
		}

		return 0;
	}

	@SuppressWarnings({ "deprecation", "rawtypes" })
	public String fetchSeqGeneratorValue(String query, String columnDef) {

		SQLQuery sqlQuery = null;
		String seqGenerator = null;
		try (Session session = sessionFactory.openSession()) {

			sqlQuery = session.createSQLQuery(query);
			sqlQuery.addScalar(columnDef, StandardBasicTypes.STRING);
			seqGenerator = (String) sqlQuery.uniqueResult();

		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}

		return seqGenerator;

	}
	
	@Override
	public List queryForList(String query) {
		SQLQuery sqlQuery = null;
		List<String> constList = null;
		try(Session session = sessionFactory.openSession()) {
			sqlQuery = session.createSQLQuery(query);
			constList = sqlQuery.list();
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return constList;
	}
	
	@Override
	public List CancelPolicy(Map<String, String> hmap) {
		
		SimpleDateFormat sf = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss a");
		int Val = 0;
		new Date();
		List<String> CancelF = new ArrayList();
		String Cancel_SeqNO = "";
		String errMsg="";
		String query = MIBLQueries.TMAS_WEB_FIELD_PARAM_DB_CLMN_3;
		List list = queryForList(query);

		try {
			if (list != null && list.size() > 0) {
				Object[] obj = new Object[list.size() + 3];
				String key = "";
				String insertQuerey = " values(";
				query = "INSERT into OEM_MIBL_INS_CANCEL (";
				System.out.println(query);
				int j=0;
				for (Object object : list) {					
					key = object.toString();
					obj[j] = hmap.get(key);
					query = query + key + ",";
					insertQuerey = insertQuerey + "?,";
					++j;
					
				}
				obj[list.size()] = hmap.get("REQUEST_DATE");
				obj[list.size() + 1] = hmap.get("REQUEST_TIME");
				String Can_SEQ = "select 'C'||cancel_no.nextval from dual";
				List<String> lst = queryForList(Can_SEQ);
				if (lst != null && !lst.isEmpty()) {
					Cancel_SeqNO = lst.get(0).toString();
					obj[list.size() + 2] = Cancel_SeqNO;
				}
				for (j = 0; j < obj.length; ++j) {
					if (obj[j] == null) {
						obj[j] = "";
					}
				}

				query = query + " REQUEST_DATE,REQUEST_TIME,CANCEL_NO )";
				insertQuerey = insertQuerey + " ?,?,?)";
				query = query + insertQuerey;
				log.info("========= THE INSERT QUERY FOR CANCEL =====");
				log.info("  " + query);
				j = persistQryInfo(query, obj);
				if (j > 0) {
					CancelF.add("1");
					CancelF.add(Cancel_SeqNO);
				} else {
					CancelF.add("0");
				}
			}
		} catch (Exception var18) {
			CancelF = null;
			errMsg = var18.getMessage().toString();
			if (errMsg != null && errMsg.length() > 0 && errMsg.length() > 4000) {
				errMsg = errMsg.substring(0, 3990);
			}

			log.error(var18.getMessage(), var18);
		} finally {
			String policyNO = (String) hmap.get("InsPolicyNo");
			hmap.put("POLICY_NO", policyNO);
			hmap.put("PRE_POLICY_NO", "");
			hmap.put("PROPOSAL_NO", Cancel_SeqNO);
			hmap.put("STATUS", "ProposalCancel");
			hmap.put("ERR_MSG", errMsg);
			Date date = new Date();
			hmap.put("RESPONSE_TIME", sf.format(date));
			hmap.put("PROCESS_TYPE", "Cancel Policy");
			updateWebServiceHit(hmap);
		}
		return CancelF;	
	}

	@Override
	public String getKycUniqueIdentifier() {
		try {
			return ((String) entityManager.createNativeQuery("SELECT KYC_UNIQUE_IDENTIFIER FROM MASTER_KYC_VAL_DETAILS WHERE MFR_ID = '109'").getSingleResult());
		} catch(Exception e) {
			log.error("Exception occurred while fetching the details to check whether KYC_UNIQUE_IDENTIFIER validation is required or not  ===> " + e.getMessage(), e);
		}
		return null;
	}

	@Override
	@Transactional
	@Modifying
	public void saveMiblKycMiddlewareLogDetails(MiblKycMiddlewareLogDetails miblKycMiddlewareLogDetails) {
		miblKycMiddlewareLogDetailsRepo.save(miblKycMiddlewareLogDetails);
	}

	/*@Override
	public void saveMiblOvdIntegrationLogDetails(OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls) {
		try {
			saveObject(oemMiblOvdIntegrationDtls);
		} catch(Exception e) {
			log.error("Exception occurred while saving the MIBL OVD Integration Log Details ==> " + e.getMessage(), e);
		}
	}*/

	public void saveObject(Object objectToPersist) {
		Transaction transaction = null;
		try(Session session = sessionFactory.openSession()) {
			transaction = session.beginTransaction();
			session.saveOrUpdate(objectToPersist);
			transaction.commit();
		} catch(Exception e) {
			log.error(e.getMessage(), e);
			if(transaction != null) {
				transaction.rollback();
			}
		}
	}

	@SuppressWarnings("unchecked")
	public List<Tuple> getQuoteApiDtls() {
		try {
			return entityManager.createNativeQuery("SELECT QUOTE_API_VAL, QUOTE_ID_VAL_AT_WS, PRODUCTS FROM MASTER_KYC_VAL_DETAILS WHERE MFR_ID = '109'", Tuple.class).getResultList();
		} catch(Exception e) {
			log.error("Exception occurred while fetching the details to check whether QUOTE API validations are required or not  ===> " + e.getMessage(), e);
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public HashMap<String, String> fetchMasterData(HashMap<String, String> hashMap, MIBLQuoteDto miblQuoteDto, String vehicleType, String make) {
		HashMap<String, String> latestHashMap = new HashMap<String, String>();
		try {
			String code = null;
			String masterTable = null;
			if("PCP".equalsIgnoreCase(vehicleType)) {
				code = "VPC_CODE";
				masterTable = "MASTER_VARIANT_DTLS";
			} else if("GCV".equalsIgnoreCase(vehicleType)) {
				code = "VGC_CODE";
				masterTable = "MASTER_VARIANT_VGC_DTLS";
			} else if("PCV".equalsIgnoreCase(vehicleType)) {
				code = "VPCV_CODE";
				masterTable = "MASTER_VARIANT_DTLS";
			} else if("MIS".equalsIgnoreCase(vehicleType)) {
				if("MT".equalsIgnoreCase(make) || "ST".equalsIgnoreCase(make)) {
					code = "VFA_CODE";
					masterTable = "MASTER_VARIANT_DTLS";
				} else {
					code = "VOC_CODE";
					masterTable = "MASTER_VARIANT_DTLS";
				}
			}

			latestHashMap = hashMap;

			String modelCode = (StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getModelCode())) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getModelCode()) : "";
			String variantCode = (StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVariantCode())) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVariantCode()) : "";
			String rtoCode = (StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOCode())) ? (miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getRTOCode()) : "";
			String previousInsuranceCompanyCode = ((miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails() != null) && (StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()))) ? (miblQuoteDto.getMiblQuoteRequest().getPreviousPolicyDetails().getPrevInsurCompanyCode()) : "";
			String dealerCode = (miblProps.getDealerCode() != null && !StringUtils.isEmpty(miblProps.getDealerCode())) ? miblProps.getDealerCode() : "";
			String insStateCode = (miblQuoteDto.getMiblQuoteRequest().getInsuranceCompanyDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getInsuranceCompanyDetails().getInsStateCode())) ? (miblQuoteDto.getMiblQuoteRequest().getInsuranceCompanyDetails().getInsStateCode()) : "";
			String buyerStateCode = (miblQuoteDto.getMiblQuoteRequest().getProposerDetails() != null && StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getBuyerStateCode())) ? (miblQuoteDto.getMiblQuoteRequest().getProposerDetails().getBuyerStateCode()) : "";
			String insPolicyIssuingDealerCode = StringUtils.isNotBlank(miblQuoteDto.getMiblQuoteRequest().getDealer().getInsPolicyIssuingDealerCode()) ? miblQuoteDto.getMiblQuoteRequest().getDealer().getInsPolicyIssuingDealerCode() : "";

			String queryToFetchMasterData = "SELECT ";
			if(code != null && masterTable != null) {
				queryToFetchMasterData += "(SELECT " + code + " FROM "+ masterTable +" WHERE MFR_ID = :mfrId AND MODELCODE = :modelCode AND VARIANTCODE = :variantCode AND ACTIVE = 1 AND ROWNUM = 1) AS vehicleModelCode,";
			} else {
				queryToFetchMasterData += "(SELECT null FROM DUAL) AS vehicleModelCode,";
			}
			queryToFetchMasterData += "(SELECT RS_RTO_NAME FROM MASTER_RTO_DTLS WHERE MFR_ID = :mfrId AND RTOCODE = :rtoCode AND ACTIVE = 1 AND ROWNUM = 1) AS rtoName," + 
					"(SELECT RS_RTO_CITY FROM MASTER_RTO_DTLS WHERE MFR_ID = :mfrId AND RTOCODE = :rtoCode AND ACTIVE = 1 AND ROWNUM = 1) AS carRegisteredCity," + 
					"(SELECT RS_PREV_INSURER_COMPANY_NAME FROM MASTER_COMPANY_OEM_DTLS WHERE MFR_ID = :mfrId AND ACTIVE = 1 AND PREVINSURCOMPANYNAME = :previousInsuranceCompanyCode AND ROWNUM = 1) AS previousInsurerName," + 
					"(SELECT AGCODE FROM MASTER_DEALER_DTLS WHERE MFR_ID = :mfrId AND ACTIVE = 1 AND DEALER_CODE = :dealerCode AND ROWNUM = 1) AS agentId," + 
					"(SELECT RS_STATE_NAME FROM MASTER_STATE_DTLS_DPF_MIBL WHERE ACTIVE = '1' AND STATE_CODE = :insStateCode AND ROWNUM = 1) AS insStateCode," + 
					"(SELECT RS_STATE_NAME FROM MASTER_STATE_DTLS_DPF_MIBL WHERE ACTIVE = '1' AND STATE_CODE = :buyerStateCode AND ROWNUM = 1) AS buyerStateCode," + 
					"(SELECT AGCODE FROM MASTER_DEALER_DTLS WHERE MFR_ID = :mfrId AND ACTIVE = 1 AND DEALER_CODE = :insPolicyIssuingDealerCode AND ROWNUM = 1) AS dealerCode ";

			if("PCP".equalsIgnoreCase(vehicleType)) {
				queryToFetchMasterData += ",(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'RSA' AND PLAN = 'RoadSideAssistancePlan1' AND ROWNUM = 1) AS roadSideAssistancePlan1," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'RSA' AND PLAN = 'RoadSideAssistancePlan2' AND ROWNUM = 1) AS roadSideAssistancePlan2," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'RSA' AND PLAN = 'RoadSideAssistancePlan3' AND ROWNUM = 1) AS roadSideAssistancePlan3," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'RSA' AND PLAN = 'RoadSideAssistancePlan4' AND ROWNUM = 1) AS roadSideAssistancePlan4," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'RSA' AND PLAN = 'RoadSideAssistancePlan5' AND ROWNUM = 1) AS roadSideAssistancePlan5," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'NVR' AND PLAN = 'FullInvoicePrice' AND ROWNUM = 1) AS fullInvoicePrice," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'NVR' AND PLAN = 'FullInvoicePriceRoadtax' AND ROWNUM = 1) AS fullInvoicePriceRoadtax," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'NVR' AND PLAN = 'FullInvoicePriceRegCharges' AND ROWNUM = 1) AS fullInvoicePriceRegCharges," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'NVR' AND PLAN = 'FullInvoicePriceInsuranceCost' AND ROWNUM = 1) AS fullInvoicePriceInsuranceCost," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'BAT' AND PLAN = 'EVProtectionPlan1' AND ROWNUM = 1) AS evProtectionPlan1," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND UPPER(ADDON_CODE) = 'BAT' AND PLAN = 'EVProtectionPlan2' AND ROWNUM = 1) AS evProtectionPlan2," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND ADDON_CODE = 'LAC' AND PLAN = 'RoadSideAssistancePlan7' AND ROWNUM = 1) AS roadSideAssistancePlan7," + 
						"(SELECT ACTIVE FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND ADDON_CODE = 'RSA_LAC' AND PLAN = 'RoadSideAssistancePlan8' AND ROWNUM = 1) AS roadSideAssistancePlan8," + 
						"(SELECT RSA_AMT FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND ADDON_CODE = 'RSA_LAC' AND PLAN = 'RoadSideAssistancePlan8' AND ACTIVE = 'Yes' AND ROWNUM = 1) AS maintainedRSAPremium," + 
						"(SELECT LAC_AMT FROM MASTER_ADDON_DTLS WHERE MFR_ID = :mfrId AND ADDON_CODE = 'RSA_LAC' AND PLAN = 'RoadSideAssistancePlan8' AND ACTIVE = 'Yes' AND ROWNUM = 1) AS maintainedLACPremium ";
			}

			queryToFetchMasterData += "FROM DUAL";

			List<Tuple> listOfTuple = null;
			if(code != null && masterTable != null) {
				listOfTuple = entityManager.createNativeQuery(queryToFetchMasterData, Tuple.class)
						.setParameter("modelCode", modelCode).setParameter("variantCode", variantCode)
						.setParameter("rtoCode", rtoCode)
						.setParameter("previousInsuranceCompanyCode", previousInsuranceCompanyCode)
						.setParameter("dealerCode", dealerCode)
						.setParameter("insStateCode", insStateCode)
						.setParameter("buyerStateCode", buyerStateCode)
						.setParameter("insPolicyIssuingDealerCode", insPolicyIssuingDealerCode)
						.setParameter("mfrId", "109")
						.getResultList();
			} else {
				listOfTuple = entityManager.createNativeQuery(queryToFetchMasterData, Tuple.class)
						.setParameter("rtoCode", rtoCode)
						.setParameter("dealerCode", dealerCode)
						.setParameter("previousInsuranceCompanyCode", previousInsuranceCompanyCode)
						.setParameter("insStateCode", insStateCode)
						.setParameter("buyerStateCode", buyerStateCode)
						.setParameter("insPolicyIssuingDealerCode", insPolicyIssuingDealerCode)
						.setParameter("mfrId", "109")
						.getResultList();
			}

			if(listOfTuple != null && !listOfTuple.isEmpty()) {
				for(Tuple tuple : listOfTuple) {
					latestHashMap.put("vehicleModelCode", tuple.get(0) != null ? tuple.get(0).toString() : "");
					latestHashMap.put("rtoName", tuple.get(1) != null ? tuple.get(1).toString() : "");
					latestHashMap.put("carRegisteredCity", tuple.get(2) != null ? tuple.get(2).toString() : "");
					latestHashMap.put("previousInsurerName", tuple.get(3) != null ? tuple.get(3).toString() : "");
					latestHashMap.put("agentId", tuple.get(4) != null ? tuple.get(4).toString() : "");
					latestHashMap.put("insurerState", tuple.get(5) != null ? tuple.get(5).toString() : "");
					latestHashMap.put("insuredState", tuple.get(6) != null ? tuple.get(6).toString() : "");
					latestHashMap.put("dealerCode", tuple.get(7) != null ? tuple.get(7).toString() : "");
					if("PCP".equalsIgnoreCase(vehicleType)) {
						latestHashMap.put("roadSideAssistancePlan1", tuple.get(8) != null ? tuple.get(8).toString() : "");
						latestHashMap.put("roadSideAssistancePlan2", tuple.get(9) != null ? tuple.get(9).toString() : "");
						latestHashMap.put("roadSideAssistancePlan3", tuple.get(10) != null ? tuple.get(10).toString() : "");
						latestHashMap.put("roadSideAssistancePlan4", tuple.get(11) != null ? tuple.get(11).toString() : "");
						latestHashMap.put("roadSideAssistancePlan5", tuple.get(12) != null ? tuple.get(12).toString() : "");
						latestHashMap.put("fullInvoicePrice", tuple.get(13) != null ? tuple.get(13).toString() : "");
						latestHashMap.put("fullInvoicePriceRoadtax", tuple.get(14) != null ? tuple.get(14).toString() : "");
						latestHashMap.put("fullInvoicePriceRegCharges", tuple.get(15) != null ? tuple.get(15).toString() : "");
						latestHashMap.put("fullInvoicePriceInsuranceCost", tuple.get(16) != null ? tuple.get(16).toString() : "");
						latestHashMap.put("evProtectionPlan1", tuple.get(17) != null ? tuple.get(17).toString() : "");
						latestHashMap.put("evProtectionPlan2", tuple.get(18) != null ? tuple.get(18).toString() : "");
						latestHashMap.put("roadSideAssistancePlan7", tuple.get(19) != null ? tuple.get(19).toString() : "");
						latestHashMap.put("roadSideAssistancePlan8", tuple.get(20) != null ? tuple.get(20).toString() : "");
						latestHashMap.put("maintainedRSAPremium", tuple.get(21) != null ? tuple.get(21).toString() : "");
						latestHashMap.put("maintainedLACPremium", tuple.get(22) != null ? tuple.get(22).toString() : "");
					}
				}
			}
		} catch(Exception e) {
			log.error("Exception occurred while fetching Master Data ==> " + e.getMessage(), e);
		}
		return latestHashMap;
	}

	@Override
	@Async("threadPoolTaskExecutor")
	@Transactional
	@Modifying
	public void saveMiblQuoteDetails(MIBLQuoteDto miblQuoteDto) {
		try {

			MIBLQuoteDetails miblQuoteDetails = miblQuoteDetailsRepository.save(miblQuoteDto.getMiblQuoteDetails());

			if(miblQuoteDto.getQuoteRequestAddons() != null && !miblQuoteDto.getQuoteRequestAddons().isEmpty()) {
				for(QuoteReqAddons quoteReqAddons: (miblQuoteDto.getQuoteRequestAddons())) {
					quoteReqAddons.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					quoteReqAddons.setCreatedTime(LocalDateTime.now());
					quoteReqAddons.setModifiedTime(LocalDateTime.now());
					quoteReqAddons.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					quoteReqAddons.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());
				}

				quoteReqAddonsRepository.saveAll(miblQuoteDto.getQuoteRequestAddons());
			}

			if(miblQuoteDto.getQuoteRequestIdvDetails() != null && !miblQuoteDto.getQuoteRequestIdvDetails().isEmpty()) {
				for(QuoteReqIdvDetails quoteReqIdvDetails: (miblQuoteDto.getQuoteRequestIdvDetails())) {
					quoteReqIdvDetails.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					quoteReqIdvDetails.setCreatedTime(LocalDateTime.now());
					quoteReqIdvDetails.setModifiedTime(LocalDateTime.now());
					quoteReqIdvDetails.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					quoteReqIdvDetails.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());
				}

				quoteReqIdvDetailsRepository.saveAll(miblQuoteDto.getQuoteRequestIdvDetails());
			}

			if(miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls() != null && !miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls().isEmpty()) {
				for(QuoteResOdPremTenureWiseDtls dtl: (miblQuoteDto.getQuoteResponseOdPremTenureWiseDtls())) {
					dtl.setQuoteReqId(miblQuoteDetails.getQuoteReqId());
					dtl.setCreatedTime(LocalDateTime.now());
					dtl.setModifiedTime(LocalDateTime.now());
					dtl.setInsQuoteNo(miblQuoteDetails.getInsQuoteNo());
					dtl.setVisOfQuoteReqNo(miblQuoteDetails.getVisOfQuoteReqNo());

					QuoteResOdPremTenureWiseDtls quoteResOdPremTenureWiseDtls = quoteResOdPremTenureWiseDtlsRepo.save(dtl);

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
							quoteResAddonPremiumDtlsRepo.saveAll(dtl.getQuoteResponseAddonPremiumDtls());
						}
					}
				}
			}

		} catch(Exception e) {
			log.error("Exception occurred while generating the Quote ==> " + e.getMessage(), e);
			miblQuoteDto.setExceptionMsg("Exception occurred while generating the Quote");
		}
	}

	@Override
	@Async("threadPoolTaskExecutor")
	@Transactional
	@Modifying
	public void saveMiblD2CIntegrationLogDetails(MIBLQuoteDto miblQuoteDto) {
		try {
			ObjectMapper mapper = new ObjectMapper();

			MiblD2CIntegrationLogDetails miblD2CIntegrationLogDetails = new MiblD2CIntegrationLogDetails();

			String jsonRequest = null;
			String jsonResponse = null;

			if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "P".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCP".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				jsonRequest = mapper.writeValueAsString(miblQuoteDto.getPrivateCarCalculatePremiumRequest());
				jsonResponse = mapper.writeValueAsString(miblQuoteDto.getPrivateCarPremiumDetails());
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && ("GCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()) || "MIS".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType()))) {
				jsonRequest = mapper.writeValueAsString(miblQuoteDto.getGoodsCarryingCalculatePremiumRequest());
				jsonResponse = mapper.writeValueAsString(miblQuoteDto.getGoodsCarryingPremiumDetails());
			} else if(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails() != null && "C".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleClass()) && "PCV".equalsIgnoreCase(miblQuoteDto.getMiblQuoteRequest().getVehicleDetails().getVehicleType())) {
				jsonRequest = mapper.writeValueAsString(miblQuoteDto.getPassengerCarryingCalculatePremiumRequest());
				jsonResponse = mapper.writeValueAsString(miblQuoteDto.getPassengerCarryingPremiumDetails());
			}

			miblD2CIntegrationLogDetails.setRequestJson(jsonRequest != null ? jsonRequest.getBytes() : null);
			miblD2CIntegrationLogDetails.setResponseJson(jsonResponse != null ? jsonResponse.getBytes() : null);
			miblD2CIntegrationLogDetails.setRequestType("Quote");
			miblD2CIntegrationLogDetails.setD2cRequestType("CalculatePremium");
			miblD2CIntegrationLogDetails.setVisOfQuoteReqNo(miblQuoteDto.getMiblQuoteRequest().getQuoteRequestDetails().getVISoFQuoteReqNo());
			miblD2CIntegrationLogDetails.setInsQuoteNo(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo());
			miblD2CIntegrationLogDetails.setRequestTime(miblQuoteDto.getD2cIntegrationRequestTime());
			miblD2CIntegrationLogDetails.setResponseTime(miblQuoteDto.getD2cIntegrationResponseTime());
			miblD2CIntegrationLogDetails.setD2CAttempts(miblQuoteDto.getD2CAttempts());
			miblD2CIntegrationLogDetails.setAgentID(miblQuoteDto.getPrivateCarCalculatePremiumRequest() != null ?  miblQuoteDto.getPrivateCarCalculatePremiumRequest().getAuthenticationDetails().getAgentId() : miblQuoteDto.getPassengerCarryingCalculatePremiumRequest() != null ? miblQuoteDto.getPassengerCarryingCalculatePremiumRequest().getAuthenticationDetails().getAgentId() : miblQuoteDto.getGoodsCarryingCalculatePremiumRequest() != null ? miblQuoteDto.getGoodsCarryingCalculatePremiumRequest().getAuthenticationDetails().getAgentId() : "");
			miblD2CIntegrationLogDetails.setStatusCode(miblQuoteDto.getPrivateCarPremiumDetails() != null ? miblQuoteDto.getPrivateCarPremiumDetails().getStatus().getStatusCode() : miblQuoteDto.getPassengerCarryingPremiumDetails() != null ? miblQuoteDto.getPassengerCarryingPremiumDetails().getStatus().getStatusCode() : miblQuoteDto.getGoodsCarryingPremiumDetails() != null ? miblQuoteDto.getGoodsCarryingPremiumDetails().getStatus().getStatusCode() : "");
			
			if(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails() == null || StringUtils.isBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo())) {
				miblD2CIntegrationLogDetails.setStatus("Error");
			} else {
				miblD2CIntegrationLogDetails.setStatus("Success");
			}

			miblD2CIntegrationLogDetailsRepo.save(miblD2CIntegrationLogDetails);
		} catch(Exception e) {
			log.error("Exception occurred while saving the MIBL D2C Integration Log Details ==> " + e.getMessage(), e);
		}
	}

	@Override
	@Async("threadPoolTaskExecutor")
	@Transactional
	@Modifying
	public void saveMiblMiddlewareLogDetails(MIBLQuoteDto miblQuoteDto) {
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
			if(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails() == null || StringUtils.isBlank(miblQuoteDto.getMiblQuoteResponse().getQuoteResponseDetails().getInsQuoteNo())) {
				miblMiddlewareLogDetails.setStatus("Error");
			} else {
				miblMiddlewareLogDetails.setStatus("Success");
			}

			miblMiddlewareLogDetailsRepo.save(miblMiddlewareLogDetails);
		} catch(Exception e) {
			log.error("Exception occurred while saving the MIBL Middleware Log Details ==> " + e.getMessage(), e);
		}
	}

	@Override
	public int isQuoteIdAvailable(String quoteId) {
		return miblMiddlewareLogDetailsRepo.isQuoteIdAvailable(quoteId);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<Tuple> getKycValDtls(String mfrId) {
		try {
			return entityManager.createNativeQuery("SELECT TRIM(KYC_UNIQUE_IDENTIFIER), TRIM(PROPOSER_TYPE_VAL) FROM MASTER_KYC_VAL_DETAILS WHERE MFR_ID = :mfrId", Tuple.class).setParameter("mfrId",mfrId).getResultList();
		} catch(Exception e) {
			log.error("Exception occurred while fetching the KYC VALIDATION DETAILS  ===> " + e.getMessage(), e);
			return null;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public String auditObservationsValidation(String uniqueIdentifier, String requestType) {
		try {
			List<Tuple> tupleList = null;
			String formulaQuery = "";
			String preDefinedGenericErrMsg = "";
			List<String> resultList = null;
			String isAllowed = "";
			
			if("Proposal".equalsIgnoreCase(requestType)) {
				tupleList = entityManager.createNativeQuery("SELECT FORMULA, PRE_DEFINED_GENERIC_ERR_MSG FROM MASTER_AUDIT_FORMULAE WHERE MFR_ID = '109' AND TYPE_ID = 111 AND UPPER(REQUEST_TYPE) = 'PROPOSAL' AND STATUS = 'Y' AND END_DATE_TIME is null", Tuple.class).getResultList();
			} else if("Payment".equalsIgnoreCase(requestType)) {
				tupleList = entityManager.createNativeQuery("SELECT FORMULA, PRE_DEFINED_GENERIC_ERR_MSG FROM MASTER_AUDIT_FORMULAE WHERE MFR_ID = '109' AND TYPE_ID = 111 AND UPPER(REQUEST_TYPE) = 'PAYMENT' AND STATUS = 'Y' AND END_DATE_TIME is null", Tuple.class).getResultList();
			}
			
			if(tupleList != null && !tupleList.isEmpty()) {
				for(Tuple tuple : tupleList) {
					formulaQuery = tuple.get(0) != null ? tuple.get(0).toString() : "";
					preDefinedGenericErrMsg = tuple.get(1) != null ? tuple.get(1).toString() : "";
				}
			} else {
				return "Error";
			}

			if(formulaQuery != null && !formulaQuery.isEmpty()) {
				log.info("===== Blocking the Policy issuance based on observations identified by Audit team === Formula Query === " + formulaQuery);
				if("Proposal".equalsIgnoreCase(requestType)) {
					resultList = queryForList("SELECT " + formulaQuery + " AS ISALLOWED FROM OEM_MIBL_INS_TEMP WHERE TRANSACTIONID = '" + uniqueIdentifier + "'");
				} else if("Payment".equalsIgnoreCase(requestType)) {
					resultList = queryForList("SELECT " + formulaQuery + " AS ISALLOWED FROM OEM_MIBL_PAYMENT_TEMP WHERE INSPOLICYNO = '" + uniqueIdentifier + "'");
				}

				if(resultList != null && !resultList.isEmpty()) {
					isAllowed = String.valueOf(resultList.get(0));
					if(StringUtils.isNotBlank(isAllowed) && "0".equalsIgnoreCase(isAllowed)) {
						return (StringUtils.isNotBlank(preDefinedGenericErrMsg) ? preDefinedGenericErrMsg: "Error");
					} else if(StringUtils.isNotBlank(isAllowed) && "1".equalsIgnoreCase(isAllowed)) {
						return "";
					} else {
						return "Error";
					}
				} else {
					return "Error";
				}
			} else {
				return "Error";
			}
		} catch(Exception e) {
			if("Proposal".equalsIgnoreCase(requestType)) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Exception occurred while validating the Transaction Id: '"+ uniqueIdentifier +"' ===> " + e.getMessage(), e);
			} else if("Payment".equalsIgnoreCase(requestType)) {
				log.error("===== Blocking the Policy issuance based on observations identified by Audit team === Exception occurred while validating the Ins Policy No: '"+ uniqueIdentifier +"' ===> " + e.getMessage(), e);
			}
			return "Error";
		}
	}

	@Override
	@Transactional
	@Modifying
	public int deleteTransactionIdFromTempTable(String transactionId, String errMsg) {
		try {
			return entityManager.createNativeQuery("DELETE FROM OEM_MIBL_INS_TEMP WHERE TRANSACTIONID = :transactionId").setParameter("transactionId", transactionId).executeUpdate();
		} catch(Exception e) {
			log.error("===== " + errMsg + " === Exception occurred while deleting the given Transaction Id: '"+ transactionId +"' from the OEM_MIBL_INS_TEMP table.");
			return -1;
		}
	}

	@Override
	@Transactional
	@Modifying
	public int deleteInsPolicyNoFromTempTable(String insPolicyNo, String errMsg) {
		try {
			return entityManager.createNativeQuery("DELETE FROM OEM_MIBL_PAYMENT_TEMP WHERE INSPOLICYNO = :insPolicyNo").setParameter("insPolicyNo", insPolicyNo).executeUpdate();
		} catch(Exception e) {
			log.error("===== " + errMsg + " === Exception occurred while deleting the given Ins Policy No: '"+ insPolicyNo +"' from the OEM_MIBL_PAYMENT_TEMP table.");
			return -1;
		}
	}

}
