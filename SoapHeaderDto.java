/**
 * 
 */
package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author plakshmi01
 *
 */
@XmlRootElement(name = "soapHeader")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString

public class SoapHeaderDto {
	
	@XmlElement(name = "password")
	private String password;
	
	@XmlElement(name = "userName")
	private String userName;

}
