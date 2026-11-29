package com.amineomrani.playlist.adapter.in.rest.catalog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.amineomrani.playlist.domain.catalog.Genre;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/genres")
@Tag(name = "Genres", description = "Reference data")
public class GenreController {
	
	@GetMapping
    @Operation(summary = "List all genres")
    List<Genre> listGenres() {
        return List.of(Genre.values());
    }

}
