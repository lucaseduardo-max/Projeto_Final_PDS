package model;

public class Hospede {

    private String nome;
    private String cpf;
    private String telefone;
    private String email;
    private String nacionalidade;
    private boolean viajaComPet;

    public Hospede(String nome, String cpf, String telefone, String email,
                   String nacionalidade, boolean viajaComPet) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
        this.nacionalidade = nacionalidade;
        this.viajaComPet = viajaComPet;
    }

    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getTelefone() { return telefone; }
    public String getEmail() { return email; }
    public String getNacionalidade() { return nacionalidade; }
    public boolean isViajaComPet() { return viajaComPet; }

    public void setNome(String nome) { this.nome = nome; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public void setEmail(String email) { this.email = email; }
    public void setNacionalidade(String nacionalidade) { this.nacionalidade = nacionalidade; }
    public void setViajaComPet(boolean viajaComPet) { this.viajaComPet = viajaComPet; }

    /** Programa de fidelidade: quanto mais estadias, maior o nível. */
    public static String nivel(int estadias) {
        if (estadias >= 4) return "Ouro";
        if (estadias >= 2) return "Prata";
        return "Bronze";
    }

    @Override
    public String toString() {
        return nome + " (" + cpf + ")";
    }
}
