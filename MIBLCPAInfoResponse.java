package com.vam.rsa.MiblWebService.dto;
import java.io.Serializable;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@XmlRootElement(name="MIBLCPAInfoResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MIBLCPAInfoResponse implements Serializable {
	 
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@XmlElement(name="return")
	
	private String miblRes; 

	
	    
}
  