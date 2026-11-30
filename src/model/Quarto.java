package model;

public class Quarto {

    private int codigo;
    private String nome;
    private String cidade;
    private TipoQuarto tipo;
    private double diaria;
    private int capacidade;
    private String descricao;
    private boolean wifi;
    private boolean cafe;
    private boolean estacionamento;
    private boolean arCondicionado;
    private int somaNotas;
    private int qtdNotas;

    public Quarto(String nome, String cidade, TipoQuarto tipo, double diaria, int capacidade,
                  String descricao, boolean wifi, boolean cafe, boolean estacionamento,
                  boolean arCondicionado) {
        this.nome = nome;
        this.cidade = cidade;
        this.tipo = tipo;
        this.diaria = diaria;
        this.capacidade = capacidade;
        this.descricao = descricao;
        this.wifi = wifi;
        this.cafe = cafe;
        this.estacionamento = estacionamento;
        this.arCondicionado = arCondicionado;
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getCidade() { return cidade; }
    public TipoQuarto getTipo() { return tipo; }
    public double getDiaria() { return diaria; }
    public int getCapacidade() { return capacidade; }
    public String getDescricao() { return descricao; }
    public boolean isWifi() { return wifi; }
    public boolean isCafe() { return cafe; }
    public boolean isEstacionamento() { return estacionamento; }
    public boolean isArCondicionado() { return arCondicionado; }
    public int getSomaNotas() { return somaNotas; }
    public int getQtdNotas() { return qtdNotas; }

    /** Quem define o código é o Repositório. */
    void setCodigo(int codigo) { this.codigo = codigo; }

    public void setNome(String nome) { this.nome = nome; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public void setTipo(TipoQuarto tipo) { this.tipo = tipo; }
    public void setDiaria(double diaria) { this.diaria = diaria; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setWifi(boolean wifi) { this.wifi = wifi; }
    public void setCafe(boolean cafe) { this.cafe = cafe; }
    public void setEstacionamento(boolean estacionamento) { this.estacionamento = estacionamento; }
    public void setArCondicionado(boolean arCondicionado) { this.arCondicionado = arCondicionado; }

    /** Registra a nota (1 a 5 estrelas) dada por um hóspede. */
    public void avaliar(int nota) {
        somaNotas += nota;
        qtdNotas++;
    }

    /** Usado só ao carregar o arquivo salvo. */
    public void restaurarAvaliacoes(int soma, int quantidade) {
        this.somaNotas = soma;
        this.qtdNotas = quantidade;
    }

    public double getMedia() {
        return qtdNotas == 0 ? 0 : (double) somaNotas / qtdNotas;
    }

    @Override
    public String toString() {
        return nome + " - " + cidade;
    }
}
