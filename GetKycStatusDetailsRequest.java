package com.vam.rsa.MiblWebService.dto;

import java.io.Serializable;

import lombok.Data;

@Data
public class GetKycStatusDetailsRequest implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String uniqueId;

	private String mibl_unique_id;
	private String customerName;

}
