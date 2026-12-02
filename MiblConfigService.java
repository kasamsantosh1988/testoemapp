package com.vam.rsa.MiblWebService.service.impl;

import com.vam.rsa.MiblWebService.props.WebServiceDataMiblProps;

import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bettercloud.vault.Vault;
import com.bettercloud.vault.VaultConfig;
import com.bettercloud.vault.response.AuthResponse;
import com.bettercloud.vault.response.LogicalResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MiblConfigService {
	
	 	@Autowired
	    private WebServiceDataMiblProps props;

	    @Value("${vaultUrl}")
	    private String vaultUrl;

	    @Value("${vaultPath}")
	    private String vaultPath;

	    @Value("${vaultRoleId}")
	    private String vaultRoleId;

	    @Value("${vaultSecret}")
	    private String vaultSecret;

	    @Value("${mibl.userName}")
	    private String fallbackUserName;

	    @Value("${mibl.password}")
	    private String fallbackPassword;

	    @Value("${mibl.apiKey}")
	    private String fallbackApiKey;
	    
	    private static final String USERNAME_KEY = "mibl.userName";
	    private static final String PASSWORD_KEY = "mibl.password";
	    private static final String APIKEY_KEY = "mibl.apiKey";

	    @PostConstruct
	    public void loadSecrets() {
	    	log.info("Loading MIBL secrets from Vault");

	        try {

	            VaultConfig vaultConfig = new VaultConfig()
	                    .address(vaultUrl)
	                    .openTimeout(5)
	                    .readTimeout(30)
	                    .build();

	            Vault vault = new Vault(vaultConfig);

	            AuthResponse auth =
	                    vault.auth()
	                         .loginByAppRole(vaultRoleId, vaultSecret);

	            String token = auth.getAuthClientToken();

	            Vault authVault = new Vault(
	                    new VaultConfig()
	                            .address(vaultUrl)
	                            .token(token)
	                            .build());

	            LogicalResponse response =
	                    authVault.logical().read(vaultPath);
	            log.info("MIBL secrets loaded successfully from Vault");
	            
	            Map<String,String> vaultData = response.getData();
	            

	            if (vaultData == null || vaultData.isEmpty()) {
	                throw new RuntimeException("No data received from Vault");
	            }

	            props.setUserName(
	                    getValueOrDefault(
	                            vaultData.get(USERNAME_KEY),
	                            fallbackUserName));

	            props.setPassword(
	                    getValueOrDefault(
	                            vaultData.get(PASSWORD_KEY),
	                            fallbackPassword));

	            props.setApiKey(
	                    getValueOrDefault(
	                            vaultData.get(APIKEY_KEY),
	                            fallbackApiKey));

	        } catch (Exception e) {

	            log.error("Unable to fetch from Vault", e);
	            log.info("Vault unavailable. Using secrets from common.properties");
	            props.setUserName(fallbackUserName);
	            props.setPassword(fallbackPassword);
	            props.setApiKey(fallbackApiKey);
	        }
	    }

	    private String getValueOrDefault(String value, String defaultValue) {

	        return value != null && !value.trim().isEmpty()
	                ? value
	                : defaultValue;
	    }

}
