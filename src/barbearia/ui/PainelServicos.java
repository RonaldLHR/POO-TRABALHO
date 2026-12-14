package barbearia.ui;

import barbearia.modelo.Servico;
import barbearia.servico.BarbeariaService;

import javax.swing.JComponent;
import javax.swing.JTextField;
import java.util.List;

public class PainelServicos extends PainelCadastro<Servico> {

    private static final long serialVersionUID = 1L;

    private final BarbeariaService servico;

    public PainelServicos(BarbeariaService servico) {
        super("Tabela de Preços", "serviços da casa",
                new String[]{"Cód.", "Serviço", "Preço", "Duração"},
                s -> new Object[]{
                        String.format("%03d", s.getId()), s.getNome(),
                        Tema.moeda(s.getPreco()), s.getDuracaoMinutos() + " min"});
        this.servico = servico;
    }

    @Override
    protected List<Servico> itens() {
        return servico.listarServicos();
    }

    @Override
    protected boolean corresponde(Servico s, String busca) {
        return s.getNome().toLowerCase(Tema.BRASIL).contains(busca);
    }

    @Override
    protected void novo() {
        final JTextField nome = new JTextField();
        final JTextField preco = new JTextField();
        final JTextField dur = new JTextField("30");
        Componentes.formulario(this, "Novo serviço",
                new String[]{"Serviço", "Preço (R$)", "Duração (min)"},
                new JComponent[]{nome, preco, dur},
                () -> servico.cadastrarServico(nome.getText(), Componentes.numero(preco.getText()),
                        Integer.parseInt(dur.getText().trim())));
    }

    @Override
    protected void editar(final Servico s) {
        final JTextField nome = new JTextField(s.getNome());
        final JTextField preco = new JTextField(String.format(Tema.BRASIL, "%.2f", s.getPreco()));
        final JTextField dur = new JTextField(String.valueOf(s.getDuracaoMinutos()));
        Componentes.formulario(this, "Editar serviço",
                new String[]{"Serviço", "Preço (R$)", "Duração (min)"},
                new JComponent[]{nome, preco, dur},
                () -> servico.editarServico(s, nome.getText(), Componentes.numero(preco.getText()),
                        Integer.parseInt(dur.getText().trim())));
    }

    @Override
    protected void excluir(Servico s) {
        servico.excluirServico(s);
    }

    @Override
    protected String descrever(Servico s) {
        return "o serviço " + s.getNome();
    }
}
