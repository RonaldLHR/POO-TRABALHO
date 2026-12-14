package barbearia.ui;

import barbearia.modelo.Agendamento;
import barbearia.modelo.Barbeiro;
import barbearia.modelo.Cliente;
import barbearia.modelo.Servico;
import barbearia.modelo.ValidacaoException;
import barbearia.servico.BarbeariaService;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PainelAgenda extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private final BarbeariaService servico;
    private final Componentes.ModeloTabela<Agendamento> modelo;
    private final JTable tabela;
    private final JLabel rotuloData = new JLabel();
    private final JLabel resumo = new JLabel();
    private final JCheckBox todos = new JCheckBox("Ver todos os dias");
    private LocalDate dia = LocalDate.now();

    public PainelAgenda(BarbeariaService servico) {
        super(new BorderLayout(0, 12));
        this.servico = servico;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        modelo = new Componentes.ModeloTabela<Agendamento>(
                new String[]{"Data", "Horário", "Cliente", "Barbeiro", "Serviço", "Valor", "Situação"},
                a -> new Object[]{
                        a.getData().format(Tema.DATA),
                        a.getHora().format(Tema.HORA) + " - " + a.getHoraFim().format(Tema.HORA),
                        a.getCliente().getNome(), a.getBarbeiro().getNome(), a.getServico().getNome(),
                        Tema.moeda(a.getValor()), a.getStatus()});
        tabela = Componentes.tabela(modelo);
        int[] larguras = {100, 120, 190, 150, 190, 90, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        // navegação de datas
        BotaoRetro anterior = new BotaoRetro("<");
        BotaoRetro proximo = new BotaoRetro(">");
        BotaoRetro hoje = new BotaoRetro("Hoje", Tema.AZUL);
        anterior.addActionListener(e -> mudarDia(dia.minusDays(1)));
        proximo.addActionListener(e -> mudarDia(dia.plusDays(1)));
        hoje.addActionListener(e -> mudarDia(LocalDate.now()));
        rotuloData.setFont(Tema.titulo(20));
        rotuloData.setForeground(Tema.MARROM);
        rotuloData.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        todos.setOpaque(false);
        todos.setFont(Tema.textoNegrito(13));
        todos.addActionListener(e -> atualizar());

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nav.setOpaque(false);
        nav.add(anterior);
        nav.add(rotuloData);
        nav.add(proximo);
        nav.add(hoje);
        nav.add(todos);

        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(new Letreiro("Livro de Agendamentos", "quem senta na cadeira hoje?"), BorderLayout.NORTH);
        topo.add(nav, BorderLayout.SOUTH);

        BotaoRetro novo = new BotaoRetro("+ Agendar", Tema.VERDE);
        BotaoRetro concluir = new BotaoRetro("Concluir e emitir cupom", Tema.AZUL);
        BotaoRetro cancelar = new BotaoRetro("Cancelar", Tema.VERMELHO);
        BotaoRetro excluir = new BotaoRetro("Excluir");
        novo.addActionListener(e -> novoAgendamento());
        concluir.addActionListener(e -> concluirSelecionado());
        cancelar.addActionListener(e -> cancelarSelecionado());
        excluir.addActionListener(e -> excluirSelecionado());

        resumo.setFont(Tema.texto(13));
        resumo.setForeground(Tema.MARROM_CLARO);
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(Componentes.barraBotoes(novo, concluir, cancelar, excluir), BorderLayout.WEST);
        rodape.add(resumo, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(Componentes.rolagem(tabela), BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    private void mudarDia(LocalDate novo) {
        dia = novo;
        todos.setSelected(false);
        atualizar();
    }

    @Override
    public void atualizar() {
        boolean verTodos = todos.isSelected();
        rotuloData.setText(verTodos ? "Todos os dias" : capitalizar(dia.format(Tema.DATA_EXTENSO)));
        List<Agendamento> lista = servico.agendaDoDia(verTodos ? null : dia);
        modelo.setLinhas(lista);
        resumo.setText(lista.size() + " horário(s)");
    }

    private static String capitalizar(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private Agendamento selecionado() {
        Agendamento a = modelo.get(tabela.getSelectedRow());
        if (a == null) {
            Componentes.erro(this, "Selecione um agendamento na tabela.");
        }
        return a;
    }

    public void novoAgendamento() {
        if (servico.listarClientes().isEmpty() || servico.listarBarbeiros().isEmpty()
                || servico.listarServicos().isEmpty()) {
            Componentes.erro(this, "Cadastre pelo menos um cliente, um barbeiro e um serviço antes.");
            return;
        }
        final JComboBox<Cliente> cliente = new JComboBox<Cliente>(
                servico.listarClientes().toArray(new Cliente[0]));
        final JComboBox<Barbeiro> barbeiro = new JComboBox<Barbeiro>(
                servico.listarBarbeiros().toArray(new Barbeiro[0]));
        final JComboBox<Servico> serv = new JComboBox<Servico>(
                servico.listarServicos().toArray(new Servico[0]));
        LocalDate sugestao = dia.isBefore(LocalDate.now()) ? LocalDate.now() : dia;
        final JTextField data = new JTextField(sugestao.format(Tema.DATA));
        final JComboBox<String> hora = new JComboBox<String>(horarios());
        hora.setSelectedItem(sugerirHorario());

        final Agendamento[] criado = new Agendamento[1];
        boolean ok = Componentes.formulario(this, "Novo agendamento",
                new String[]{"Cliente", "Barbeiro", "Serviço", "Data (dd/mm/aaaa)", "Horário"},
                new JComponent[]{cliente, barbeiro, serv, data, hora},
                () -> {
                    LocalDate d;
                    try {
                        d = LocalDate.parse(data.getText().trim(), Tema.DATA);
                    } catch (DateTimeParseException ex) {
                        throw new ValidacaoException("Data inválida. Use o formato dd/mm/aaaa.");
                    }
                    criado[0] = servico.agendar((Cliente) cliente.getSelectedItem(),
                            (Barbeiro) barbeiro.getSelectedItem(), (Servico) serv.getSelectedItem(),
                            d, LocalTime.parse((String) hora.getSelectedItem(), Tema.HORA));
                });
        if (ok) {
            dia = criado[0].getData();
            todos.setSelected(false);
            atualizar();
            Componentes.info(this, "Horário marcado para " + criado[0].getCliente().getNome()
                    + " com " + criado[0].getBarbeiro().getNome() + " às " + criado[0].getHora() + ".");
        }
    }

    private static String[] horarios() {
        String[] h = new String[48];
        int i = 0;
        for (LocalTime t = BarbeariaService.ABERTURA; t.isBefore(BarbeariaService.FECHAMENTO); t = t.plusMinutes(15)) {
            h[i++] = t.format(Tema.HORA);
        }
        String[] r = new String[i];
        System.arraycopy(h, 0, r, 0, i);
        return r;
    }

    /** Próximo quarto de hora a partir de agora (se for hoje), senão 09:00. */
    private String sugerirHorario() {
        if (!dia.equals(LocalDate.now())) {
            return "09:00";
        }
        LocalTime agora = LocalTime.now().withSecond(0).withNano(0);
        int resto = agora.getMinute() % 15;
        LocalTime t = resto == 0 ? agora : agora.plusMinutes(15 - resto);
        return t.format(Tema.HORA);
    }

    private void concluirSelecionado() {
        Agendamento a = selecionado();
        if (a == null) return;
        try {
            servico.concluir(a);
            atualizar();
            Recibo.mostrar(this, a);
        } catch (ValidacaoException e) {
            Componentes.erro(this, e.getMessage());
        }
    }

    private void cancelarSelecionado() {
        Agendamento a = selecionado();
        if (a == null) return;
        if (Componentes.confirmar(this, "Cancelar o horário de " + a.getCliente().getNome() + "?")) {
            try {
                servico.cancelar(a);
                atualizar();
            } catch (ValidacaoException e) {
                Componentes.erro(this, e.getMessage());
            }
        }
    }

    private void excluirSelecionado() {
        Agendamento a = selecionado();
        if (a == null) return;
        if (Componentes.confirmar(this, "Apagar este agendamento do livro? (não entra mais no caixa)")) {
            servico.excluir(a);
            atualizar();
        }
    }
}
