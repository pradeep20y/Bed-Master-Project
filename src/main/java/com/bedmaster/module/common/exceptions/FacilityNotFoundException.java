package com.bedmaster.module.common.exceptions;


    public class FacilityNotFoundException extends RuntimeException {
        public FacilityNotFoundException(Long id) {
            super("Facility not found with id: " + id);
        }
    }
