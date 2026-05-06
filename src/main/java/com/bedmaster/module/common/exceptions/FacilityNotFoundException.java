package com.bedmaster.module.common.exceptions;


    public class FacilityNotFoundException extends RuntimeException {
        public FacilityNotFoundException(Integer id) {
            super("Facility not found with id: " + id);
        }
    }
