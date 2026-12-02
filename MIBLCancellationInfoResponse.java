package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@XmlRootElement(name = "MIBLCancellationInfoResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class MIBLCancellationInfoResponse {
	
	@XmlElement(name = "MIBLCancellationInfoReturn")
	private String miblCancellationInfoReturn;

}
