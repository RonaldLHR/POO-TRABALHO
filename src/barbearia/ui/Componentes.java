package barbearia.ui;

import barbearia.modelo.StatusAgendamento;
import barbearia.modelo.ValidacaoException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Fábrica de componentes já estilizados, para as telas ficarem curtas e consistentes. */
public final class Componentes {

    private Componentes() {
    }

    // ------------------------------------------------------------ tabelas

    /** Modelo de tabela genérico: recebe as colunas e uma função que transforma o objeto em linha. */
    public static class ModeloTabela<T> extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private final String[] colunas;
        private final Function<T, Object[]> extrator;
        private List<T> linhas = new ArrayList<T>();

        public ModeloTabela(String[] colunas, Function<T, Object[]> extrator) {
            this.colunas = colunas;
            this.extrator = extrator;
        }

        public void setLinhas(List<T> novas) {
            linhas = new ArrayList<T>(novas);
            fireTableDataChanged();
        }

        public T get(int linha) {
            return linha < 0 || linha >= linhas.size() ? null : linhas.get(linha);
        }

        @Override public int getRowCount() { return linhas.size(); }
        @Override public int getColumnCount() { return colunas.length; }
        @Override public String getColumnName(int c) { return colunas[c]; }
        @Override public Object getValueAt(int l, int c) { return extrator.apply(linhas.get(l))[c]; }
    }

    public static JTable tabela(ModeloTabela<?> modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(false);
        t.setDefaultRenderer(Object.class, new RenderizadorRetro());
        t.getTableHeader().setReorderingAllowed(false);
        JTableHeader cab = t.getTableHeader();
        cab.setPreferredSize(new Dimension(10, 34));
        cab.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                           boolean foco, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, sel, foco, row, col);
                l.setText(String.valueOf(value).toUpperCase(Tema.BRASIL));
                l.setBackground(Tema.MARROM);
                l.setForeground(Tema.DOURADO);
                l.setFont(Tema.titulo(14));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, Tema.DOURADO),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                return l;
            }
        });
        return t;
    }

    /** Linhas zebradas cor de papel, status coloridos. */
    private static class RenderizadorRetro extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean foco, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, foco, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(Tema.texto(14));
            if (sel) {
                setBackground(Tema.DOURADO);
                setForeground(Tema.TINTA);
            } else {
                setBackground(row % 2 == 0 ? Tema.CREME : Tema.PAPEL);
                setForeground(Tema.TINTA);
            }
            if (value instanceof StatusAgendamento) {
                setFont(Tema.textoNegrito(14));
                StatusAgendamento s = (StatusAgendamento) value;
                if (!sel) {
                    setForeground(s == StatusAgendamento.CONCLUIDO ? Tema.VERDE
                            : s == StatusAgendamento.CANCELADO ? Tema.VERMELHO : Tema.AZUL);
                }
                setText("● " + s.getDescricao());
            }
            return this;
        }
    }

    public static JScrollPane rolagem(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(Tema.MARROM, 2));
        sp.getViewport().setBackground(Tema.CREME);
        return sp;
    }

    // ------------------------------------------------------------ layout

    public static JPanel barraBotoes(JComponent... botoes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(false);
        for (JComponent b : botoes) {
            p.add(b);
        }
        return p;
    }

    /** Borda de "cartão" com moldura dupla. */
    public static Border bordaCartao() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.MARROM, 2),
                        BorderFactory.createLineBorder(Tema.PAPEL, 3)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.MARROM_CLARO, 1),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
    }

    public static JLabel rotulo(String texto, float tamanho, Color cor) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.titulo(tamanho));
        l.setForeground(cor);
        return l;
    }

    // ------------------------------------------------------------ diálogos

    /** Ação de salvar que pode lançar erro de validação. */
    public interface AcaoFormulario {
        void executar() throws ValidacaoException;
    }

    /**
     * Mostra um formulário. Se o usuário confirmar e a ação lançar erro de validação,
     * mostra o erro e reabre o formulário com o que já foi digitado.
     */
    public static boolean formulario(Component pai, String titulo, String[] rotulos,
                                     JComponent[] campos, AcaoFormulario acao) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            gc.gridx = 0;
            gc.gridy = i;
            gc.fill = GridBagConstraints.NONE;
            gc.weightx = 0;
            JLabel l = new JLabel(rotulos[i]);
            l.setFont(Tema.titulo(15));
            l.setForeground(Tema.MARROM);
            p.add(l, gc);
            gc.gridx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.weightx = 1;
            campos[i].setPreferredSize(new Dimension(320, 30));
            p.add(campos[i], gc);
        }
        while (true) {
            int r = JOptionPane.showConfirmDialog(pai, p, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                acao.executar();
                return true;
            } catch (ValidacaoException e) {
                erro(pai, e.getMessage());
            } catch (NumberFormatException e) {
                erro(pai, "Confira os números digitados (use vírgula ou ponto para centavos).");
            }
        }
    }

    public static void erro(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Opa, algo não confere", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Barbearia Retrô", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String msg) {
        return JOptionPane.showConfirmDialog(pai, msg, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Converte "45,50" ou "45.50" em número. */
    public static double numero(String texto) {
        String t = texto.trim().replace("R$", "").trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        return Double.parseDouble(t);
    }
}
