package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@XmlRootElement(name = "MIBLPaymentInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString
public class MIBLPaymentInfoReq {
	
	@XmlElement(name = "miblPaymentData")
	private String miblPaymentData;
	
	@XmlElement(name = "soapHeader")
	private SoapHeaderDto headerDto;  

}
