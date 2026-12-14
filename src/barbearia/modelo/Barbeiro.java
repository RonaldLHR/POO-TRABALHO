package barbearia.modelo;

public class Barbeiro extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String especialidade;
    /** Percentual de comissão sobre cada serviço (0 a 100). */
    private double comissao;

    public Barbeiro(int id, String nome, String telefone, String especialidade, double comissao) {
        super(id, nome, telefone);
        setEspecialidade(especialidade);
        setComissao(comissao);
    }

    @Override
    public String getTipo() {
        return "Barbeiro";
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade == null ? "" : especialidade.trim();
    }

    public double getComissao() {
        return comissao;
    }

    public void setComissao(double comissao) {
        if (comissao < 0 || comissao > 100) {
            throw new ValidacaoException("A comissão deve ficar entre 0% e 100%.");
        }
        this.comissao = comissao;
    }

    /** Quanto o barbeiro recebe sobre um valor cobrado. */
    public double calcularComissao(double valor) {
        return valor * comissao / 100.0;
    }
}
