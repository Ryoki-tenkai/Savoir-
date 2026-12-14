package cm.savoirplus.core.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Fabrique centralisée de pagination (12 éléments par défaut, maximum 50)
 * afin de maîtriser la taille des pages sur connexions lentes.
 */
public final class PageRequests {

    public static final int DEFAULT_SIZE = 12;
    public static final int MAX_SIZE = 50;

    private PageRequests() {
    }

    public static Pageable of(int page, int size) {
        return PageRequest.of(Math.max(0, page), clampSize(size));
    }

    public static Pageable of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(0, page), clampSize(size), sort);
    }

    public static Pageable defaultPage(int page) {
        return PageRequest.of(Math.max(0, page), DEFAULT_SIZE);
    }

    private static int clampSize(int size) {
        if (size <= 0) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }
}
