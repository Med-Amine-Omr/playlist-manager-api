package com.amineomrani.playlist.domain.catalog;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public record Bpm(int value) {

	public static final int MIN = 20;
	public static final int MAX = 300;

	public Bpm {
		if (value < MIN || value > MAX) {
			throw new DomainValidationException("bpm must be between " + MIN + " and " + MAX + ", got " + value + " !");
		}
	}

}
