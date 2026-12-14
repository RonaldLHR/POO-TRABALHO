package barbearia.modelo;

import java.io.Serializable;

/**
 * Classe abstrata base para todas as pessoas do sistema.
 * Demonstra HERANÇA: Cliente e Barbeiro estendem Pessoa.
 */
public abstract class Pessoa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String nome;
    private String telefone;

    protected Pessoa(int id, String nome, String telefone) {
        this.id = id;
        setNome(nome);
        setTelefone(telefone);
    }

    /** Cada subclasse informa seu tipo (POLIMORFISMO). */
    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 2) {
            throw new ValidacaoException("O nome precisa ter pelo menos 2 letras.");
        }
        this.nome = nome.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        String t = telefone == null ? "" : telefone.trim();
        String digitos = t.replaceAll("\\D", "");
        if (!t.isEmpty() && (digitos.length() < 8 || digitos.length() > 13)) {
            throw new ValidacaoException("Telefone inválido. Use algo como (11) 98765-4321.");
        }
        this.telefone = t;
    }

    @Override
    public String toString() {
        return nome;
    }
}
