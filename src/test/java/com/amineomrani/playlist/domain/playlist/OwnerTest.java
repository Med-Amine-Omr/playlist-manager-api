package com.amineomrani.playlist.domain.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class OwnerTest {

	@ParameterizedTest
	@ValueSource(strings = { "amine", "amine.omrani", "user_42", "jean-paul" })
	void accepts_valid_usernames(String username) {
		assertThat(new Owner(username).username()).isEqualTo(username);
	}

	@ParameterizedTest
	@ValueSource(strings = { "amine omrani", "amine@mail", "<script>", "é" })
	void rejects_usernames_with_forbidden_characters(String username) {
		assertThatThrownBy(() -> new Owner(username)).isInstanceOf(DomainValidationException.class);
	}

}
