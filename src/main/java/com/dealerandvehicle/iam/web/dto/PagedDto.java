package com.dealerandvehicle.iam.web.dto;

import java.util.List;

/**
 * Compact pagination JSON (avoids Spring {@link org.springframework.data.domain.Page}
 * default serialization of nested metadata).
 */
public record PagedDto<T>(
		List<T> data,
		long totalElements,
		int totalPages) {

	public static <T> PagedDto<T> from(org.springframework.data.domain.Page<T> springPage) {
		return new PagedDto<>(
				springPage.getContent(),
				springPage.getTotalElements(),
				springPage.getTotalPages());
	}
}
