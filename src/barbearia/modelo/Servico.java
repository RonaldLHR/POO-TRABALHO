package barbearia.modelo;

import java.io.Serializable;

public class Servico implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private double preco;
    private int duracaoMinutos;

    public Servico(int id, String nome, double preco, int duracaoMinutos) {
        this.id = id;
        setNome(nome);
        setPreco(preco);
        setDuracaoMinutos(duracaoMinutos);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidacaoException("Informe o nome do serviço.");
        }
        this.nome = nome.trim();
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new ValidacaoException("O preço deve ser maior que zero.");
        }
        this.preco = preco;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        if (duracaoMinutos < 5 || duracaoMinutos > 240) {
            throw new ValidacaoException("A duração deve ficar entre 5 e 240 minutos.");
        }
        this.duracaoMinutos = duracaoMinutos;
    }

    @Override
    public String toString() {
        return nome;
    }
}
