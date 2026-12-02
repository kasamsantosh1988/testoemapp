/**
 * 
 */
package com.vam.rsa.MiblWebService.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Tuple;

import org.springframework.stereotype.Component;

import com.vam.rsa.MiblWebService.dto.MiblXMLthread;
import com.vam.rsa.MiblWebService.dto.premiumcalculation.MIBLQuoteDto;
import com.vam.rsa.MiblWebService.entity.MiblKycMiddlewareLogDetails;

/**
 * @author plakshmi01
 *
 */
@Component
public interface IMiblWebServiceDao {

	public String generateMIBLNextSeq();

	public List<String> webServiceHit(Map<String, String> hMap);

	public boolean updateWebService(Map<String, String> hmap, Map<String, String> Hmap);

	public int isSavedObject(String query);

	public List<String> fetchBasicListQry(String query , String columnName);

	public List<Object> sequenceGeneratorNextVal(String query);

	public List<String> saveProposal(Map<String , String> hmap, String maanSeq);

	public int persistQryInfo(String query, Object[] paramObj);

	public boolean updateWebServiceHit(Map<String , String> Hmap);

	public List SaveCPAProposal(Map<String, String> hmap, String maanSeq);

	public int savePaymetDetail(Map<String, String> hmap);

	public String fetchSeqGeneratorValue(String query , String columnDef);

	public void xmlThread(MiblXMLthread miblXMLthread);

	public List CancelPolicy(Map<String, String> hmap);

	public List queryForList(String query);

	public String getKycUniqueIdentifier();

	public void saveMiblKycMiddlewareLogDetails(MiblKycMiddlewareLogDetails miblKycMiddlewareLogDetails);

	/*public void saveMiblOvdIntegrationLogDetails(OemMiblOvdIntegrationDtls oemMiblOvdIntegrationDtls);*/

	public List<Tuple> getQuoteApiDtls();

	public HashMap<String, String> fetchMasterData(HashMap<String, String> hashMap, MIBLQuoteDto miblQuoteDto, String vehicleType, String make);

	public void saveMiblQuoteDetails(MIBLQuoteDto miblQuoteDto);

	public void saveMiblD2CIntegrationLogDetails(MIBLQuoteDto miblQuoteDto);

	public void saveMiblMiddlewareLogDetails(MIBLQuoteDto miblQuoteDto);

	public int isQuoteIdAvailable(String quoteId);

	public String auditObservationsValidation(String uniqueIdentifier, String requestType);

	public int deleteTransactionIdFromTempTable(String transactionId, String errMsg);

	public List<Object[]> fetchTwoDimensionalData(String query);

	public int deleteInsPolicyNoFromTempTable(String insPolicyNo, String errMsg);
	
	public List<Tuple> getKycValDtls(String mfrId);
}
