package com.amineomrani.playlist.adapter.out.persistence.catalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;

import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class SongSpecifications {
	
	private static final char ESCAPE = '\\';
	
	public static Specification<SongJpaEntity> matching(SongSearchCriteria criteria) {
		return(root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();			
			
			criteria.textFilter().ifPresent(text -> {
				String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, ESCAPE),
                        cb.like(cb.lower(root.get("artist")), pattern, ESCAPE),
                        cb.like(cb.lower(root.get("album")), pattern, ESCAPE)));
			});

            criteria.genreFilter().ifPresent(genre ->
                    predicates.add(cb.equal(root.get("genre"), genre)));

            return cb.and(predicates.toArray(Predicate[]::new));
		};
	}
	
    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

}
