import javax.swing.*;
import javax.swing.border.TitledBorder;

public class outputpanel extends JPanel {
    public JTextArea txtOutput;

    public outputpanel() {

        setLayout(null);
        setBorder(new TitledBorder("Output"));
        txtOutput = new JTextArea();
        txtOutput.setEditable(false);

        JScrollPane scroll = new JScrollPane(txtOutput);
        scroll.setBounds(20, 30, 800, 360);
        add(scroll);
    }
}