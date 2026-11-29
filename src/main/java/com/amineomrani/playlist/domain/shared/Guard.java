package com.amineomrani.playlist.domain.shared;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class Guard {
	
	public static <T> T notNull(T value, String field) {
		if(value == null) {
			throw new DomainValidationException(field + " must not be null !");
		}
		
		return value;
	}
	
	public static String notBlank(String value, String field, int maxLangth) {
		if(value == null || value.isBlank()) {
			throw new DomainValidationException(field + " must not be blank !");
		}
		
		String stripped = value.strip();
		if(stripped.length() > maxLangth) {
			throw new DomainValidationException(field + " must not exceed " + maxLangth + " characters !");
		}
		
		return stripped;
	}

}
