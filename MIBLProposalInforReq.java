/**
 * 
 */
package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author plakshmi01
 *
 */
@XmlRootElement(name = "MIBLProposalInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString
public class MIBLProposalInforReq {
	
	@XmlElement(name = "miblProposalData")
	private String miblProposalData;
	
	@XmlElement(name = "soapHeader")
	private SoapHeaderDto headerDto;

}
