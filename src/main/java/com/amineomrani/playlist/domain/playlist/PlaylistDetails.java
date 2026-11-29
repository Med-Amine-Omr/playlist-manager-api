package com.amineomrani.playlist.domain.playlist;

import com.amineomrani.playlist.domain.shared.DomainValidationException;
import com.amineomrani.playlist.domain.shared.Guard;

public record PlaylistDetails(String name, String description, Visibility visibility) {

	public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    public PlaylistDetails {
        name = Guard.notBlank(name, "name", MAX_NAME_LENGTH);
        description = normalizeDescription(description);
        visibility = Guard.notNull(visibility, "visibility");
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        
        String stripped = description.strip();
        if (stripped.length() > MAX_DESCRIPTION_LENGTH) {
            throw new DomainValidationException(
                    "description must not exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        
        return stripped;
    }
	
}
