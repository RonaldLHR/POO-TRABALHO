package barbearia.ui;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Paleta de cores, fontes e formatos usados em toda a interface. */
public final class Tema {

    private Tema() {
    }

    // Paleta "barbearia anos 50"
    public static final Color CREME = new Color(0xF3E9D2);
    public static final Color PAPEL = new Color(0xE6D5AF);
    public static final Color MARROM = new Color(0x3B2A20);
    public static final Color MARROM_MEDIO = new Color(0x5C4030);
    public static final Color MARROM_CLARO = new Color(0x8A6A4F);
    public static final Color TINTA = new Color(0x2A1E17);
    public static final Color VERMELHO = new Color(0xA8322D);
    public static final Color AZUL = new Color(0x1F3A5F);
    public static final Color DOURADO = new Color(0xC9A227);
    public static final Color VERDE = new Color(0x3E6B48);

    public static final Locale BRASIL = new Locale("pt", "BR");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATA_EXTENSO =
            DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", BRASIL);
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(BRASIL);

    public static String moeda(double valor) {
        return MOEDA.format(valor);
    }

    /** Fonte de letreiro (serifada, como as placas antigas). */
    public static Font titulo(float tamanho) {
        return new Font(Font.SERIF, Font.BOLD, Math.round(tamanho));
    }

    /** Fonte de máquina de escrever. */
    public static Font texto(float tamanho) {
        return new Font(Font.MONOSPACED, Font.PLAIN, Math.round(tamanho));
    }

    public static Font textoNegrito(float tamanho) {
        return new Font(Font.MONOSPACED, Font.BOLD, Math.round(tamanho));
    }

    /** Configura o Swing inteiro com as cores do tema. */
    public static void aplicar() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignorado) {
            // se falhar, segue com o visual padrão
        }
        ColorUIResource creme = new ColorUIResource(CREME);
        ColorUIResource papel = new ColorUIResource(PAPEL);
        ColorUIResource tinta = new ColorUIResource(TINTA);
        ColorUIResource marrom = new ColorUIResource(MARROM);
        ColorUIResource dourado = new ColorUIResource(DOURADO);
        FontUIResource fonte = new FontUIResource(texto(14));
        FontUIResource fonteNegrito = new FontUIResource(textoNegrito(14));

        String[] fundos = {"Panel.background", "OptionPane.background", "Viewport.background",
                "ScrollPane.background", "CheckBox.background", "RadioButton.background",
                "TabbedPane.background", "SplitPane.background"};
        for (String k : fundos) {
            UIManager.put(k, creme);
        }
        String[] fontes = {"Label.font", "TextField.font", "TextArea.font", "ComboBox.font",
                "Table.font", "List.font", "CheckBox.font", "OptionPane.messageFont",
                "FormattedTextField.font", "Spinner.font", "ToolTip.font"};
        for (String k : fontes) {
            UIManager.put(k, fonte);
        }
        UIManager.put("OptionPane.buttonFont", fonteNegrito);
        UIManager.put("Button.font", fonteNegrito);
        UIManager.put("TableHeader.font", fonteNegrito);

        UIManager.put("Label.foreground", tinta);
        UIManager.put("OptionPane.messageForeground", tinta);
        UIManager.put("CheckBox.foreground", tinta);

        String[] campos = {"TextField", "TextArea", "FormattedTextField", "ComboBox", "List", "Spinner"};
        for (String c : campos) {
            UIManager.put(c + ".background", new ColorUIResource(0xFFFBF0));
            UIManager.put(c + ".foreground", tinta);
            UIManager.put(c + ".selectionBackground", dourado);
            UIManager.put(c + ".selectionForeground", tinta);
        }
        UIManager.put("TextField.caretForeground", tinta);
        UIManager.put("ComboBox.buttonBackground", papel);

        UIManager.put("Button.background", papel);
        UIManager.put("Button.foreground", tinta);
        UIManager.put("Button.select", dourado);
        UIManager.put("Button.focus", new ColorUIResource(MARROM_CLARO));

        UIManager.put("Table.background", creme);
        UIManager.put("Table.foreground", tinta);
        UIManager.put("Table.gridColor", new ColorUIResource(PAPEL.darker()));
        UIManager.put("Table.selectionBackground", dourado);
        UIManager.put("Table.selectionForeground", tinta);
        UIManager.put("TableHeader.background", marrom);
        UIManager.put("TableHeader.foreground", creme);

        UIManager.put("ToolTip.background", papel);
        UIManager.put("ToolTip.foreground", tinta);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(MARROM));

        UIManager.put("ScrollBar.thumb", new ColorUIResource(MARROM_CLARO));
        UIManager.put("ScrollBar.track", papel);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(MARROM, 2));
    }
}
