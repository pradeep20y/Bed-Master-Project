package com.bedmaster.module.module_2.inventory.exception;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(Integer id) {
        super("Unit not found with id: " + id);
    }
}
