package com.bedmaster.module.module_2.exception;


    public class FacilityNotFoundException extends RuntimeException {
        public FacilityNotFoundException(Integer id) {
            super("Facility not found with id: " + id);
        }
    }
