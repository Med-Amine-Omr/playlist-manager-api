package com.amineomrani.playlist.domain.playlist;

import java.util.regex.Pattern;

import com.amineomrani.playlist.domain.shared.DomainValidationException;
import com.amineomrani.playlist.domain.shared.Guard;

public record Owner(String username) {

	public static final int MAX_LENGTH = 50;
	public static final String ALLOWED_PATTERN = "^[A-Za-z0-9._-]+$";
	private static final Pattern PATTERN = Pattern.compile(ALLOWED_PATTERN);

	public Owner {
		username = Guard.notBlank(username, "owner", MAX_LENGTH);
		
		if (!PATTERN.matcher(username).matches()) {
			throw new DomainValidationException("owner may only contain letters, digits, '.', '_' and '-'");
		}
	}

}
