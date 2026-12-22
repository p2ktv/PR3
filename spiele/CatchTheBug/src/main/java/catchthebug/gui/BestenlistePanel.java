package catchthebug.gui;

import catchthebug.logik.BestenlistenEintrag;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class BestenlistePanel extends JPanel {
    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final DefaultTableModel modell;
    private final JTable tabelle;
    private final JButton btnZurueck;

    public BestenlistePanel(CatchTheBugPanel haupt) {
        setLayout(new BorderLayout(0, 15));
        setBackground(Design.HELLGRAU);
        setBorder(BorderFactory.createEmptyBorder(25, 80, 25, 80));

        JLabel titel = Design.text("Bestenliste", Design.TITEL, Design.TEXT);
        add(titel, BorderLayout.NORTH);

        modell = new DefaultTableModel(new String[] {"Platz", "Name", "Punkte", "Datum"}, 0) {
            @Override
            public boolean isCellEditable(int zeile, int spalte) {
                return false;
            }
        };
        tabelle = new JTable(modell);
        tabelle.setFont(Design.NORMAL);
        tabelle.setRowHeight(32);
        tabelle.getTableHeader().setFont(Design.KNOPF);
        tabelle.getTableHeader().setReorderingAllowed(false);
        tabelle.setFocusable(false);
        tabelle.setRowSelectionAllowed(false);

        DefaultTableCellRenderer mittig = new DefaultTableCellRenderer();
        mittig.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < modell.getColumnCount(); i++) {
            tabelle.getColumnModel().getColumn(i).setCellRenderer(mittig);
        }
        tabelle.getColumnModel().getColumn(0).setMaxWidth(80);

        JScrollPane scroll = new JScrollPane(tabelle);
        scroll.setPreferredSize(new Dimension(500, 360));
        add(scroll, BorderLayout.CENTER);

        btnZurueck = Design.knopf("Zurück", Design.DUNKELGRAU);
        btnZurueck.addActionListener(e -> haupt.zeigeHauptmenue());
        JPanel unten = new JPanel(new FlowLayout());
        unten.setOpaque(false);
        unten.add(btnZurueck);
        add(unten, BorderLayout.SOUTH);
    }

    public void zeige(List<BestenlistenEintrag> eintraege) {
        modell.setRowCount(0);
        int platz = 1;
        for (BestenlistenEintrag eintrag : eintraege) {
            modell.addRow(new Object[] {platz + ".", eintrag.getName(), eintrag.getPunkte(), eintrag.getDatum().format(DATUM)});
            platz++;
        }
    }
}
