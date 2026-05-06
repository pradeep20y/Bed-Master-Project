package com.bedmaster.module.common.exceptions;


public class UnitNotFoundException extends RuntimeException {
    public UnitNotFoundException(Integer id) {
        super("Unit not found with id: " + id);
    }
}

