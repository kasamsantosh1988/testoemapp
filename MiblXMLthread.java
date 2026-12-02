/**
 * 
 */
package com.vam.rsa.MiblWebService.dto;

import org.springframework.beans.factory.annotation.Autowired;

import com.vam.rsa.MiblWebService.controller.MiblWebServiceController;
import com.vam.rsa.MiblWebService.dao.IMiblWebServiceDao;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

/**
 * @author plakshmi01
 *
 */
@Getter
@Setter
@ToString

public class MiblXMLthread{
	@Autowired
	private IMiblWebServiceDao miblWebServiceDao;
	
	private String requestXML;
	private String responseXML;
	private String requestTime;
	private String requestDate;
	private String insDetail;
	private String policyNo;
	private String requestType;
	private String responseTime;
	private String policyCommPref;
	
	


}


