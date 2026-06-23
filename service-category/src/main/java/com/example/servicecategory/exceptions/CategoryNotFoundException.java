package com.example.servicecategory.exceptions;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(String message) {
        super(message);
    }

    public CategoryNotFoundException(Long id) {
        super("Danh mục với ID " + id + " không tồn tại");
    }
}
