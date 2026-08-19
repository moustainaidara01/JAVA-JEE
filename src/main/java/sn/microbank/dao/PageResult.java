package sn.microbank.dao;

import java.util.List;

/**
 * Resultat paginee : le contenu de la page courante + le nombre total d'elements
 * (necessaire pour calculer le nombre total de pages cote JSP).
 */
public class PageResult<T> {

    private final List<T> content;
    private final long totalElements;
    private final int page;
    private final int size;

    public PageResult(List<T> content, long totalElements, int page, int size) {
        this.content = content;
        this.totalElements = totalElements;
        this.page = page;
        this.size = size;
    }

    public List<T> getContent() {
        return content;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        if (size <= 0) {
            return 1;
        }
        return (int) Math.max(1, Math.ceil((double) totalElements / size));
    }

    public boolean hasPrevious() {
        return page > 0;
    }

    public boolean hasNext() {
        return page < getTotalPages() - 1;
    }
}
