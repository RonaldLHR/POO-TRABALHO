package barbearia.ui;

import barbearia.servico.BarbeariaService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Janela principal: menu lateral de madeira + área de telas trocadas por CardLayout. */
public class JanelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final Map<String, Atualizavel> telas = new LinkedHashMap<String, Atualizavel>();
    private final Map<String, BotaoRetro> botoesMenu = new LinkedHashMap<String, BotaoRetro>();

    public JanelaPrincipal() {
        super("Barbearia Retrô - Sistema de Gestão");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        BarbeariaService servico = new BarbeariaService();
        final PainelAgenda agenda = new PainelAgenda(servico);
        PainelInicio inicio = new PainelInicio(servico,
                () -> {
                    irPara("Agenda");
                    agenda.novoAgendamento();
                },
                () -> {
                    servico.restaurarExemplo();
                    irPara("Início");
                    Componentes.info(this, "Dados de exemplo restaurados.");
                });

        adicionarTela("Início", inicio);
        adicionarTela("Agenda", agenda);
        adicionarTela("Clientes", new PainelClientes(servico));
        adicionarTela("Barbeiros", new PainelBarbeiros(servico));
        adicionarTela("Serviços", new PainelServicos(servico));
        adicionarTela("Caixa", new PainelCaixa(servico));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(criarMenu(), BorderLayout.WEST);
        getContentPane().add(conteudo, BorderLayout.CENTER);

        irPara("Início");
    }

    private void adicionarTela(String nome, JComponent tela) {
        conteudo.add(tela, nome);
        telas.put(nome, (Atualizavel) tela);
    }

    public void irPara(String nome) {
        telas.get(nome).atualizar();
        cartas.show(conteudo, nome);
        for (Map.Entry<String, BotaoRetro> e : botoesMenu.entrySet()) {
            e.getValue().setMarcado(e.getKey().equals(nome));
        }
    }

    private JComponent criarMenu() {
        JPanel menu = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0;
                g.setPaint(new GradientPaint(0, 0, Tema.MARROM, getWidth(), 0, Tema.TINTA));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new java.awt.Color(0, 0, 0, 30));
                for (int y = 0; y < getHeight(); y += 9) {
                    g.drawLine(0, y, getWidth(), y + 2);
                }
                g.setColor(Tema.DOURADO);
                g.fillRect(getWidth() - 4, 0, 4, getHeight());
            }
        };
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(230, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 22));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logo.setOpaque(false);
        logo.add(new PosteBarbeiro(30, 96));
        JPanel nomes = new JPanel();
        nomes.setOpaque(false);
        nomes.setLayout(new BoxLayout(nomes, BoxLayout.Y_AXIS));
        nomes.add(Componentes.rotulo("BARBEARIA", 20, Tema.CREME));
        nomes.add(Componentes.rotulo("RETRÔ", 30, Tema.VERMELHO.brighter()));
        JLabel desde = new JLabel("desde 1958");
        desde.setFont(Tema.texto(12));
        desde.setForeground(Tema.DOURADO);
        nomes.add(desde);
        logo.add(nomes);
        alinhar(logo);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        menu.add(logo);
        menu.add(Box.createVerticalStrut(24));

        for (final String nome : telas.keySet()) {
            BotaoRetro b = new BotaoRetro(nome);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.addActionListener(e -> irPara(nome));
            alinhar(b);
            botoesMenu.put(nome, b);
            menu.add(b);
            menu.add(Box.createVerticalStrut(10));
        }

        menu.add(Box.createVerticalGlue());

        // relógio de parede
        final JLabel relogio = new JLabel("", SwingConstants.CENTER);
        relogio.setFont(Tema.textoNegrito(28));
        relogio.setForeground(Tema.DOURADO);
        relogio.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.DOURADO, 2),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        relogio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        alinhar(relogio);
        final DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss");
        relogio.setText(LocalTime.now().format(f));
        new Timer(1000, e -> relogio.setText(LocalTime.now().format(f))).start();
        menu.add(relogio);
        menu.add(Box.createVerticalStrut(8));
        JLabel horario = new JLabel("<html><center>Seg a Sáb<br>08h às 20h</center></html>", SwingConstants.CENTER);
        horario.setFont(Tema.texto(13));
        horario.setForeground(Tema.PAPEL);
        horario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        alinhar(horario);
        menu.add(horario);
        return menu;
    }

    private static void alinhar(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
}
