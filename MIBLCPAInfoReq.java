package com.vam.rsa.MiblWebService.dto;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@XmlRootElement(name="MIBLCPAInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString

public class MIBLCPAInfoReq {
	
	@XmlElement(name="miblCPAData")
	private String miblCPAData;
	
	@XmlElement(name = "soapHeader")
	private SoapHeaderDto headerDto;
	
	
	

	
	
}
 