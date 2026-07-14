package com.tunalime.todo.entity;

/**
 * Görev önceliği. Sıralamada kullanılabilmesi için önem derecesi de tutulur.
 */
public enum Priority {

    DUSUK("Düşük", 1),
    ORTA("Orta", 2),
    YUKSEK("Yüksek", 3);

    private final String label;
    private final int weight;

    Priority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }
}
