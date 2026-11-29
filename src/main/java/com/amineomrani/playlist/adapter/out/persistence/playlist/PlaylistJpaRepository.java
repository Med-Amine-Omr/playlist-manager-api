package com.amineomrani.playlist.adapter.out.persistence.playlist;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PlaylistJpaRepository
		extends JpaRepository<PlaylistJpaEntity, UUID>, JpaSpecificationExecutor<PlaylistJpaEntity> {

}
