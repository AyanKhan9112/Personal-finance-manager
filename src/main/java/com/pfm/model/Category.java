package com.pfm.model;

public enum Category {
    FOOD("Food & Dining"), TRANSPORT("Transportation"), SHOPPING("Shopping"), EDUCATION("Education"),
    RENT("Rent & Housing"), BILLS("Bills & Utilities"), HEALTH("Healthcare"),
    ENTERTAINMENT("Entertainment"), TRAVEL("Travel"), OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
