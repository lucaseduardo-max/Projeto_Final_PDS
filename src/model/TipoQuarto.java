package model;

public enum TipoQuarto {
    STANDARD("Standard"),
    LUXO("Luxo"),
    SUITE("Suíte"),
    CHALE("Chalé"),
    APARTAMENTO("Apartamento");

    private final String rotulo;

    TipoQuarto(String rotulo) {
        this.rotulo = rotulo;
    }

    /** O que aparece nos combos e nas listas. */
    @Override
    public String toString() {
        return rotulo;
    }
}
