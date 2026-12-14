package barbearia.ui;

import barbearia.modelo.ValidacaoException;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Tela genérica de cadastro (lista + busca + Novo/Editar/Excluir).
 * Usa GENERICS e o padrão TEMPLATE METHOD: cada subclasse só diz
 * de onde vêm os itens e como criar/editar/excluir.
 */
public abstract class PainelCadastro<T> extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final Componentes.ModeloTabela<T> modelo;
    private final JTable tabela;
    private final JTextField busca = new JTextField(22);
    private final JLabel contador = new JLabel();

    protected PainelCadastro(String titulo, String subtitulo, String[] colunas,
                             Function<T, Object[]> extrator) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        modelo = new Componentes.ModeloTabela<T>(colunas, extrator);
        tabela = Componentes.tabela(modelo);
        tabela.getColumnModel().getColumn(0).setMaxWidth(70); // coluna "Cód."
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    acaoEditar();
                }
            }
        });

        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(new Letreiro(titulo, subtitulo), BorderLayout.NORTH);

        JPanel linhaBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linhaBusca.setOpaque(false);
        JLabel lb = Componentes.rotulo("Procurar:", 16, Tema.MARROM);
        linhaBusca.add(lb);
        linhaBusca.add(busca);
        contador.setFont(Tema.texto(13));
        contador.setForeground(Tema.MARROM_CLARO);
        linhaBusca.add(contador);
        topo.add(linhaBusca, BorderLayout.SOUTH);
        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { atualizar(); }
            @Override public void removeUpdate(DocumentEvent e) { atualizar(); }
            @Override public void changedUpdate(DocumentEvent e) { atualizar(); }
        });

        BotaoRetro novo = new BotaoRetro("+ Novo", Tema.VERDE);
        BotaoRetro editar = new BotaoRetro("Editar");
        BotaoRetro excluir = new BotaoRetro("Excluir", Tema.VERMELHO);
        novo.addActionListener(e -> {
            novo();
            atualizar();
        });
        editar.addActionListener(e -> acaoEditar());
        excluir.addActionListener(e -> acaoExcluir());

        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(Componentes.barraBotoes(novo, editar, excluir), BorderLayout.SOUTH);
    }

    // ---- o que cada subclasse precisa implementar
    protected abstract List<T> itens();
    protected abstract boolean corresponde(T item, String buscaMinuscula);
    protected abstract void novo();
    protected abstract void editar(T item);
    protected abstract void excluir(T item);
    protected abstract String descrever(T item);

    @Override
    public void atualizar() {
        String b = busca.getText().trim().toLowerCase(Tema.BRASIL);
        List<T> filtrados = new ArrayList<T>();
        for (T item : itens()) {
            if (b.isEmpty() || corresponde(item, b)) {
                filtrados.add(item);
            }
        }
        modelo.setLinhas(filtrados);
        contador.setText(filtrados.size() + " registro(s)  -  dê dois cliques para editar");
    }

    private T selecionado() {
        T item = modelo.get(tabela.getSelectedRow());
        if (item == null) {
            Componentes.erro(this, "Selecione uma linha da tabela primeiro.");
        }
        return item;
    }

    private void acaoEditar() {
        T item = selecionado();
        if (item != null) {
            editar(item);
            atualizar();
        }
    }

    private void acaoExcluir() {
        T item = selecionado();
        if (item != null && Componentes.confirmar(this, "Excluir " + descrever(item) + "?")) {
            try {
                excluir(item);
                atualizar();
            } catch (ValidacaoException e) {
                Componentes.erro(this, e.getMessage());
            }
        }
    }
}
