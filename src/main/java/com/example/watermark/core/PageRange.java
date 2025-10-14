package com.example.watermark.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class PageRange {
    private final List<Integer> pages; // 1-based page numbers

    private PageRange(List<Integer> pages) {
        this.pages = pages;
    }

    public List<Integer> getPages() { return Collections.unmodifiableList(pages); }

    public static PageRange all() { return new PageRange(Collections.emptyList()); }

    public static PageRange of(List<Integer> pages) {
        Objects.requireNonNull(pages, "pages");
        List<Integer> cleaned = new ArrayList<>();
        for (Integer p : pages) {
            if (p != null && p > 0) cleaned.add(p);
        }
        return new PageRange(cleaned);
    }

    public boolean isAll() { return pages.isEmpty(); }
}
