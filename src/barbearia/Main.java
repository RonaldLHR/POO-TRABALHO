package barbearia;

import barbearia.ui.JanelaPrincipal;
import barbearia.ui.TelaAbertura;
import barbearia.ui.Tema;

import javax.swing.SwingUtilities;

/**
 * BARBEARIA RETRÔ - sistema de gestão para barbearia.
 *
 * Camadas:
 *   modelo  -> classes de domínio (Pessoa, Cliente, Barbeiro, Servico, Agendamento)
 *   dados   -> Repositorio (salva tudo em dados/barbearia.dat)
 *   servico -> BarbeariaService (regras de negócio)
 *   ui      -> telas Swing com visual retrô
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new TelaAbertura(() -> new JanelaPrincipal().setVisible(true)).setVisible(true);
        });
    }
}
