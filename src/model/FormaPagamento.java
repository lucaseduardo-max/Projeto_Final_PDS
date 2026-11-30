package model;

public enum FormaPagamento {
    PIX("Pix", 0.05),
    CARTAO("Cartão", 0.0),
    DINHEIRO("Dinheiro", 0.03);

    private final String rotulo;
    private final double desconto;

    FormaPagamento(String rotulo, double desconto) {
        this.rotulo = rotulo;
        this.desconto = desconto;
    }

    /** Percentual de desconto (0.05 = 5%). */
    public double getDesconto() {
        return desconto;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
