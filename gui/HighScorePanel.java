package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import files.ScoreEntry;

public class HighScorePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {"Rank", "Name", "Score", "Level", "Map", "Date"};

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == 0 || col == 2 || col == 3 ? Integer.class : String.class;   // számként rendez
        }
    };

    public HighScorePanel(Runnable onBack) {
        super(new BorderLayout());
        JTable table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.addActionListener(e -> onBack.run());
        add(back, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(520, 300));
    }

    public void update(List<ScoreEntry> entries) {
        tableModel.setRowCount(0);
        int rank = 1;
        for (ScoreEntry e : entries) {
            tableModel.addRow(new Object[] {
                rank++, e.getName(), e.getScore(), e.getLevel(), e.getMapName(), e.getDate().toString()
            });
        }
    }
}
