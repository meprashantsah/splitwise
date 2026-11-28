package com.prashant.splitwise.common.pagination;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * Stable JSON shape for every paginated endpoint.
 *
 * <p><b>Page numbers are 1-based</b> in the API: the first page is {@code page=1}
 * in both the request and this response. Spring Data counts from 0 internally;
 * the request side is converted by
 * {@code spring.data.web.pageable.one-indexed-parameters: true} in application.yml,
 * and the response side is converted here ({@code getNumber() + 1}).
 * Both must stay in sync.
 *
 * <p>Never return Spring's {@link Page} directly from a controller: its JSON
 * shape is an internal detail that can change between Spring Data versions.
 *
 * <pre>
 * GET /api/groups/{id}/expenses?page=1&amp;size=20
 * {
 *   "content": [ ... ],
 *   "page": 1,
 *   "size": 20,
 *   "totalElements": 57,
 *   "totalPages": 3,
 *   "first": true,
 *   "last": false
 * }
 * </pre>
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    /** Wraps a page whose content is already in its final (DTO) form. */
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber() + 1, // It converts Spring's internal page 0 back into "page": 1 in the JSON.
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    /**
     * Maps each entity to a DTO while wrapping, e.g.
     * {@code PageResponse.from(expensePage, ExpenseDto::from)}.
     */
    public static <E, T> PageResponse<T> from(Page<E> page, Function<? super E, ? extends T> mapper) {
        return from(page.map(mapper));
    }
}