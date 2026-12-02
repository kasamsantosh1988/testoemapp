package com.vam.rsa.MiblWebService.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class GetKycStatusDetailsResponse implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String applicationStatus;
	private String kycRefNo;
	private String uniqueId;
	private String dob;
	private String errMessage;
	private String returnURL;
	private String firstName;
	private String middleName;
	private String lastName;
	private String address1;
	private String address2;
	private String address3;
	private String city;
	private String district;
	private String state;
	private String country;
	private String pinCode;
	private String gender;
	private String ckycNo;

	@JsonIgnore
	private String errMsg;

}
