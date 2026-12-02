package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@XmlRootElement(name = "MIBLCancellationInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@Setter
@Getter
@ToString
public class MIBLCancellationInfoReq {
	
	@XmlElement(name = "miblCancellationData")
	private String miblCancellationData;
	
	@XmlElement(name = "soapHeader")
	private SoapHeaderDto headerDto;

}
