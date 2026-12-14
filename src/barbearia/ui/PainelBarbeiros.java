package barbearia.ui;

import barbearia.modelo.Barbeiro;
import barbearia.servico.BarbeariaService;

import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class PainelBarbeiros extends PainelCadastro<Barbeiro> {

    private static final long serialVersionUID = 1L;

    private final BarbeariaService servico;

    public PainelBarbeiros(final BarbeariaService servico) {
        super("Barbeiros", "os mestres da navalha",
                new String[]{"Cód.", "Nome", "Telefone", "Especialidade", "Comissão", "Atendimentos"},
                b -> new Object[]{
                        String.format("%03d", b.getId()), b.getNome(), b.getTelefone(),
                        b.getEspecialidade(), String.format(Tema.BRASIL, "%.0f%%", b.getComissao()),
                        servico.atendimentosConcluidos(b)});
        this.servico = servico;
    }

    @Override
    protected List<Barbeiro> itens() {
        return servico.listarBarbeiros();
    }

    @Override
    protected boolean corresponde(Barbeiro b, String busca) {
        return b.getNome().toLowerCase(Tema.BRASIL).contains(busca)
                || b.getEspecialidade().toLowerCase(Tema.BRASIL).contains(busca);
    }

    @Override
    protected void novo() {
        final JTextField nome = new JTextField();
        final JTextField tel = new JTextField();
        final JTextField esp = new JTextField();
        final JTextField com = new JTextField("40");
        Componentes.formulario(this, "Novo barbeiro",
                new String[]{"Nome", "Telefone", "Especialidade", "Comissão (%)"},
                new JComponent[]{nome, tel, esp, com},
                () -> servico.cadastrarBarbeiro(nome.getText(), tel.getText(), esp.getText(),
                        Componentes.numero(com.getText())));
    }

    @Override
    protected void editar(final Barbeiro b) {
        final JTextField nome = new JTextField(b.getNome());
        final JTextField tel = new JTextField(b.getTelefone());
        final JTextField esp = new JTextField(b.getEspecialidade());
        final JTextField com = new JTextField(String.format(Tema.BRASIL, "%.0f", b.getComissao()));
        Componentes.formulario(this, "Editar barbeiro",
                new String[]{"Nome", "Telefone", "Especialidade", "Comissão (%)"},
                new JComponent[]{nome, tel, esp, com},
                () -> servico.editarBarbeiro(b, nome.getText(), tel.getText(), esp.getText(),
                        Componentes.numero(com.getText())));
    }

    @Override
    protected void excluir(Barbeiro b) {
        servico.excluirBarbeiro(b);
    }

    @Override
    protected String descrever(Barbeiro b) {
        return "o barbeiro " + b.getNome();
    }
}
