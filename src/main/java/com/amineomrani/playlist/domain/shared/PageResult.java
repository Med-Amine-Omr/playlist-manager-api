package com.amineomrani.playlist.domain.shared;

import java.util.List;
import java.util.function.Function;

public record PageResult<T>(List<T> content, int page, int size, long totalElements) {
	
	public int totalPages() {
		return Math.toIntExact(Math.ceilDiv(totalElements, (long) size));
	}

    public <R> PageResult<R> map(Function<? super T, ? extends R> mapper) {
        List<R> mapped = content.stream().<R>map(mapper).toList();
        return new PageResult<>(mapped, page, size, totalElements);
    }

}
