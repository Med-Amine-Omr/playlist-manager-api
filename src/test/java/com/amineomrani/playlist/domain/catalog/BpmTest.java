package com.amineomrani.playlist.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class BpmTest {
	
	@ParameterizedTest
	@ValueSource(ints = {Bpm.MIN, 130, Bpm.MAX})
	void accepts_values_within_bounds(int value) {
        assertThat(new Bpm(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(ints = {Bpm.MIN - 1, 0, -10, Bpm.MAX + 1})
    void rejects_values_out_of_bounds(int value) {
        assertThatThrownBy(() -> new Bpm(value))
                .isInstanceOf(DomainValidationException.class);
    }

}
