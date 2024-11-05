package com.label.model;

import java.util.List;

public class PackagingPrinterDTO {
    private List<Integer> packagingTypes;
    private List<Integer> printers;

    // Getters and Setters
    public List<Integer> getPackagingTypes() {
        return packagingTypes;
    }

    public void setPackagingTypes(List<Integer> packagingTypes) {
        this.packagingTypes = packagingTypes;
    }

    public List<Integer> getPrinters() {
        return printers;
    }

    public void setPrinters(List<Integer> printers) {
        this.printers = printers;
    }
}