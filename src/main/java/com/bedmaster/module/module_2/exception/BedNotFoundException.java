package com.bedmaster.module.module_2.exception;

public class BedNotFoundException extends RuntimeException {
    public BedNotFoundException(Integer id) {
        super("Bed not found with id: " + id);
    }
}
