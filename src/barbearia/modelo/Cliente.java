package barbearia.modelo;

public class Cliente extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String observacoes;

    public Cliente(int id, String nome, String telefone, String observacoes) {
        super(id, nome, telefone);
        setObservacoes(observacoes);
    }

    @Override
    public String getTipo() {
        return "Cliente";
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes == null ? "" : observacoes.trim();
    }
}
