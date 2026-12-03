package gui;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class MenuPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String DEFAULT_NAME = "Player";

    private final JTextField nameField = new JTextField(12);
    private final JComboBox<String> mapBox;

    public MenuPanel(List<String> mapNames, GameFrame frame) {
        setLayout(new GridLayout(0, 1, 0, 8));
        setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JLabel title = new JLabel("PAC-MAN", SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
        add(title);

        mapBox = new JComboBox<>(mapNames.toArray(new String[0]));
        add(row(new JLabel("Name:"), nameField));
        add(row(new JLabel("Map:"), mapBox));

        JButton start = new JButton("Start");
        start.addActionListener(e -> frame.startNewGame(getPlayerName(), (String) mapBox.getSelectedItem()));
        JButton load = new JButton("Load");
        load.addActionListener(e -> frame.loadGame());
        JButton scores = new JButton("High scores");
        scores.addActionListener(e -> frame.showHighScores());
        add(start);
        add(load);
        add(scores);
    }

    private String getPlayerName() {
        String name = nameField.getText().trim();
        return name.isEmpty() ? DEFAULT_NAME : name;
    }

    private JPanel row(JLabel label, JComponent field) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER));
        row.add(label);
        row.add(field);
        return row;
    }
}
