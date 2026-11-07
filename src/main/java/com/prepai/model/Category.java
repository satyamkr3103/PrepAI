package com.prepai.model;

import java.util.Objects;

public class Category {

    private final int id;
    private final String name;
    private final int sortOrder;

    public Category(int id, String name, int sortOrder) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Category name cannot be null").trim();
        this.sortOrder = sortOrder;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    @Override
    public String toString() {
        return name;
    }
}

