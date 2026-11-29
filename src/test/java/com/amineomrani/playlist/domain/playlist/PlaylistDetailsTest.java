package com.amineomrani.playlist.domain.playlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.amineomrani.playlist.domain.shared.DomainValidationException;

public class PlaylistDetailsTest {
	
	@ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_blank_name(String name) {
        assertThatThrownBy(() -> new PlaylistDetails(name, null, Visibility.PUBLIC))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("name");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void normalizes_blank_description_to_null(String description) {
        assertThat(new PlaylistDetails("Name", description, Visibility.PUBLIC).description()).isNull();
    }

    @Test
    void rejects_too_long_description() {
        String tooLong = "x".repeat(PlaylistDetails.MAX_DESCRIPTION_LENGTH + 1);

        assertThatThrownBy(() -> new PlaylistDetails("Name", tooLong, Visibility.PUBLIC))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    void requires_a_visibility() {
        assertThatThrownBy(() -> new PlaylistDetails("Name", null, null))
                .isInstanceOf(DomainValidationException.class);
    }

}
