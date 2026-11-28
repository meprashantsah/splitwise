package com.prashant.splitwise.common.pagination;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Makes client-supplied {@link Pageable}s safe to pass to repositories.
 *
 * <p>Page size limits are enforced globally by
 * {@code spring.data.web.pageable.max-page-size} in application.yml, so this
 * class only deals with sorting.
 */
public final class PageableUtils {

    /** Every entity extending our base entity has a unique "id" column. */
    private static final String TIE_BREAKER = "id";

    private PageableUtils() {
    }

    /**
     * Returns a pageable that is safe to run:
     * <ul>
     *   <li>If the client sent no sort, {@code defaultSort} is used.</li>
     *   <li>If the client sorted by a property not in {@code allowedProperties},
     *       an {@link InvalidSortFieldException} is thrown (mapped to 400).</li>
     *   <li>{@code id} is appended as a tie-breaker so rows with equal sort
     *       values (e.g. same createdAt) never repeat or vanish across pages.</li>
     * </ul>
     *
     * <p>Usage in a service:
     * <pre>
     * private static final Set&lt;String&gt; SORTABLE = Set.of("createdAt", "amount", "expenseDate");
     * private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");
     *
     * Pageable safe = PageableUtils.sanitize(pageable, SORTABLE, DEFAULT_SORT);
     * </pre>
     */
    public static Pageable sanitize(Pageable pageable, Set<String> allowedProperties, Sort defaultSort) {
        if (pageable == null || pageable.isUnpaged()) {
            throw new IllegalArgumentException("Unpaged queries are not allowed; always request a page");
        }

        Sort requested = pageable.getSort();
        Sort sort;

        if (requested.isUnsorted()) {
            sort = defaultSort;
        } else {
            for (Sort.Order order : requested) {
                if (!allowedProperties.contains(order.getProperty())) {
                    throw new InvalidSortFieldException(order.getProperty(), allowedProperties);
                }
            }
            sort = requested;
        }

        if (sort.getOrderFor(TIE_BREAKER) == null) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, TIE_BREAKER));
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}