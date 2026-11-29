package com.amineomrani.playlist.adapter.out.persistence.catalog;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SongJpaRepository extends JpaRepository<SongJpaEntity, UUID>, JpaSpecificationExecutor<SongJpaEntity> {

}
