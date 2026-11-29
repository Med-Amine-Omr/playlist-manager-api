package com.amineomrani.playlist.adapter.in.rest.catalog;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.amineomrani.playlist.adapter.in.rest.common.PageResponse;
import com.amineomrani.playlist.application.port.in.catalog.GetSongUseCase;
import com.amineomrani.playlist.application.port.in.catalog.SearchSongsUseCase;
import com.amineomrani.playlist.domain.catalog.Genre;
import com.amineomrani.playlist.domain.catalog.SongId;
import com.amineomrani.playlist.domain.catalog.SongSearchCriteria;
import com.amineomrani.playlist.domain.shared.PageQuery;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/songs")
@Tag(name = "Songs", description = "Song catalog")
@RequiredArgsConstructor
public class SongController {
	
	private final SearchSongsUseCase searchSongsUseCase;
	private final GetSongUseCase getSongUseCase;
	
	@GetMapping
    @Operation(summary = "Search the catalog",
            description = "Text matches title, artist or album (case-insensitive). Results sorted by artist, then title.")
    PageResponse<SongResponse> search(
            @Parameter(description = "Free text") @RequestParam(required = false) String q,
            @RequestParam(required = false) Genre genre,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(PageQuery.MAX_SIZE) int size) {

        var result = searchSongsUseCase.search(
                new SongSearchCriteria(q, genre),
                new PageQuery(page, size));

        return PageResponse.from(result.map(SongResponse::from));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a song by id")
    SongResponse getById(@PathVariable UUID id) {
        return SongResponse.from(getSongUseCase.getById(new SongId(id)));
    }

}
