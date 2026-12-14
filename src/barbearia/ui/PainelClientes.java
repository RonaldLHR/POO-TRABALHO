package barbearia.ui;

import barbearia.modelo.Cliente;
import barbearia.servico.BarbeariaService;

import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class PainelClientes extends PainelCadastro<Cliente> {

    private static final long serialVersionUID = 1L;

    private final BarbeariaService servico;

    public PainelClientes(final BarbeariaService servico) {
        super("Clientes", "a freguesia da casa",
                new String[]{"Cód.", "Nome", "Telefone", "Visitas", "Observações"},
                c -> new Object[]{
                        String.format("%03d", c.getId()), c.getNome(), c.getTelefone(),
                        servico.atendimentosConcluidos(c), c.getObservacoes()});
        this.servico = servico;
    }

    @Override
    protected List<Cliente> itens() {
        return servico.listarClientes();
    }

    @Override
    protected boolean corresponde(Cliente c, String b) {
        return c.getNome().toLowerCase(Tema.BRASIL).contains(b) || c.getTelefone().contains(b);
    }

    @Override
    protected void novo() {
        final JTextField nome = new JTextField();
        final JTextField tel = new JTextField();
        final JTextField obs = new JTextField();
        Componentes.formulario(this, "Novo cliente",
                new String[]{"Nome", "Telefone", "Observações"},
                new JComponent[]{nome, tel, obs},
                () -> servico.cadastrarCliente(nome.getText(), tel.getText(), obs.getText()));
    }

    @Override
    protected void editar(final Cliente c) {
        final JTextField nome = new JTextField(c.getNome());
        final JTextField tel = new JTextField(c.getTelefone());
        final JTextField obs = new JTextField(c.getObservacoes());
        Componentes.formulario(this, "Editar cliente",
                new String[]{"Nome", "Telefone", "Observações"},
                new JComponent[]{nome, tel, obs},
                () -> servico.editarCliente(c, nome.getText(), tel.getText(), obs.getText()));
    }

    @Override
    protected void excluir(Cliente c) {
        servico.excluirCliente(c);
    }

    @Override
    protected String descrever(Cliente c) {
        return "o cliente " + c.getNome();
    }
}
