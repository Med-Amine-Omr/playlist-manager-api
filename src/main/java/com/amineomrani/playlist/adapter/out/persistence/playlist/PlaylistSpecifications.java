package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.amineomrani.playlist.domain.playlist.PlaylistSearchCriteria;

import jakarta.persistence.criteria.Predicate;

public class PlaylistSpecifications {

	public static Specification<PlaylistJpaEntity> matching(PlaylistSearchCriteria criteria) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			criteria.ownerFilter().ifPresent(owner -> predicates.add(cb.equal(root.get("owner"), owner.username())));

			criteria.visibilityFilter()
					.ifPresent(visibility -> predicates.add(cb.equal(root.get("visibility"), visibility)));

			return cb.and(predicates.toArray(Predicate[]::new));
		};
	}

}
