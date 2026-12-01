package com.sit.user.auth;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;

//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.factory.PasswordEncoderFactories;
//import org.springframework.security.crypto.password.PasswordEncoder;

public class TempTesting {

//	public static void main(String[] args) {
//
//		PasswordEncoder pe = PasswordEncoderFactories.createDelegatingPasswordEncoder();
//		System.out.println(pe.encode("abcd1234"));
		
//		System.out.println(generateBase64Key());
//
//	}
	
	private static String generateBase64Key() {
		
		// 1. Generate a secure random HS256 (or HS512) key
        SecretKey key = Jwts.SIG.HS256.key().build();

        // 2. Encode the raw bytes to a Base64 string using Encoders
        String base64Key = Encoders.BASE64.encode(key.getEncoded());
        
        return base64Key;
	}

}
