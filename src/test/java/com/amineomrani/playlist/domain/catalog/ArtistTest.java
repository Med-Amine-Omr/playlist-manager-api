package com.amineomrani.playlist.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class ArtistTest {
	
	@Test
    void strips_name_so_that_equal_artists_compare_equal() {
        assertThat(new Artist("  Daft Punk ")).isEqualTo(new Artist("Daft Punk"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void rejects_blank_name(String name) {
        assertThatThrownBy(() -> new Artist(name))
                .isInstanceOf(DomainValidationException.class);
    }

}
