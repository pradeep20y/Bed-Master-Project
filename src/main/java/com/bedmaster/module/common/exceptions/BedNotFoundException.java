package com.bedmaster.module.common.exceptions;

public class BedNotFoundException extends RuntimeException {
    public BedNotFoundException(Long id) {
        super("Bed not found with id: " + id);
    }
}
