package com.vam.rsa.MiblWebService.dto.premiumcalculation;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class VehicleDetails implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@JsonProperty("VehicleClass")
	private String VehicleClass;

	@JsonProperty("VehicleType")
	private String VehicleType;

	@JsonProperty("VehicleSubClass")
	private String VehicleSubClass;

	@JsonProperty("CVMiscType")
	private String CVMiscType;

	@JsonProperty("CarrierType")
	private String CarrierType;

	@JsonProperty("GVW")
	private String GVW;

	@JsonProperty("SeatingCapacity")
	private String SeatingCapacity;

	@JsonProperty("VehicleInvoiceDate")
	private String VehicleInvoiceDate;

	@JsonProperty("Make")
	private String Make;

	@JsonProperty("ModelCode")
	private String ModelCode;

	@JsonProperty("VariantCode")
	private String VariantCode;

	@JsonProperty("FuelType")
	private String FuelType;

	@JsonProperty("IsHazardousUse")
	private String IsHazardousUse;

	@JsonProperty("ChassisNo")
	private String ChassisNo;

	@JsonProperty("CC")
	private String CC;

	@JsonProperty("KW")
	private String KW;

	@JsonProperty("NoOfWheels")
	private String NoOfWheels;

	@JsonProperty("NoOfTrailers")
	private String NoOfTrailers;

	@JsonProperty("IsNonAgricultureTrailer")
	private String IsNonAgricultureTrailer;

	@JsonProperty("YearOfManufacture")
	private String YearOfManufacture;

	@JsonProperty("RTOZoneCode")
	private String RTOZoneCode;

	@JsonProperty("RTOCode")
	private String RTOCode;

	@JsonProperty("RegistrationDate")
	private String RegistrationDate;

	@JsonProperty("RegistrationNo")
	private String RegistrationNo;

	@JsonProperty("IsBiFuelCompFitted")
	private String IsBiFuelCompFitted;

	@JsonProperty("IsTestDriveVehicle")
	private String IsTestDriveVehicle;

	@JsonProperty("IsFreeInsurance")
	private String IsFreeInsurance;

	@JsonProperty("ISCSD")
	private String ISCSD;

	@JsonProperty("ExShowRoomPrice")
	private String ExShowRoomPrice;

	@JsonProperty("NonElectricAccInvoiceAmount")
	private String NonElectricAccInvoiceAmount;

	@JsonProperty("ElectricAccInvoiceAmount")
	private String ElectricAccInvoiceAmount;

	@JsonProperty("BiFuelKitValue")
	private String BiFuelKitValue;

}
