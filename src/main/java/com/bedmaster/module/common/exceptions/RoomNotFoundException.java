package com.bedmaster.module.common.exceptions;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(Integer id) {
        super("Room not found with id: " + id);
    }
}
