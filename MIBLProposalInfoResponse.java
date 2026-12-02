/**
 * 
 */
package com.vam.rsa.MiblWebService.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author plakshmi01
 *
 */
@XmlRootElement(name = "MIBLProposalInfoResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MIBLProposalInfoResponse {
	
	

	@XmlElement(name = "return")
	private String miblRes;

}
