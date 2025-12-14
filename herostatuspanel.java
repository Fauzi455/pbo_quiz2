import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class herostatuspanel extends JPanel {
    public JTextField txtNama;
    public JTextField txtLevel;
    public JTextField txtHP;
    public JTextField txtAP;
    public JButton btnSave;
    
    private Hero currentHero;

    public herostatuspanel() {
        setLayout(null);
        setBorder(new TitledBorder("Hero Status"));
        String placeholderNama = "Masukkan nama hero";
        String placeholderLevel = "Masukkan level hero";
        String placeholderHP = "Masukkan HP hero";
        String placeholderAP = "Masukkan AP hero";

        JLabel lblNama = new JLabel("Nama Hero");
        lblNama.setBounds(20, 30, 120, 25);

        txtNama = new JTextField(placeholderNama);
        txtNama.setForeground(Color.GRAY);
        txtNama.setBounds(150, 30, 150, 25);

        JLabel lblLevel = new JLabel("Level");
        lblLevel.setBounds(20, 70, 120, 25);

        txtLevel = new JTextField(placeholderLevel);
        txtLevel.setForeground(Color.GRAY);
        txtLevel.setBounds(150, 70, 150, 25);

        JLabel lblHP = new JLabel("HP");
        lblHP.setBounds(20, 110, 120, 25);

        txtHP = new JTextField(placeholderHP);
        txtHP.setForeground(Color.GRAY);
        txtHP.setBounds(150, 110, 150, 25);

        JLabel lblAP = new JLabel("AP");
        lblAP.setBounds(20, 150, 120, 25);

        txtAP = new JTextField(placeholderAP);
        txtAP.setForeground(Color.GRAY);
        txtAP.setBounds(150, 150, 150, 25);

        addPlaceholder(txtNama, placeholderNama);
        addPlaceholder(txtLevel, placeholderLevel);
        addPlaceholder(txtHP, placeholderHP);
        addPlaceholder(txtAP, placeholderAP);

        btnSave = new JButton("Save Hero");
        btnSave.setBounds(120, 190, 100, 30);
        
        btnSave.addActionListener(e -> saveHero());

        add(lblNama);
        add(txtNama);
        add(lblLevel);
        add(txtLevel);
        add(lblHP);
        add(txtHP);
        add(lblAP);
        add(txtAP);
        add(btnSave);
    }
    
    private void saveHero() {
        try {
            String name = txtNama.getText();
            int level = Integer.parseInt(txtLevel.getText());
            int hp = Integer.parseInt(txtHP.getText());
            int ap = Integer.parseInt(txtAP.getText());
            
            currentHero = new Hero(name, level, hp, ap);
            JOptionPane.showMessageDialog(this, "Hero berhasil disimpan!\n" +
                "Hero sekarang bernama " + name + " dengan Level " + level);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Pastikan semua field diisi dengan angka yang valid!");
        }
    }
    
    public Hero getCurrentHero() {
        return currentHero;
    }
    
    // TAMBAHKAN METHOD INI
    public void setCurrentHero(Hero hero) {
        this.currentHero = hero;
        if (hero != null) {
            txtNama.setText(hero.getName());
            txtLevel.setText(String.valueOf(hero.getLevel()));
            txtHP.setText(String.valueOf(hero.getHp()));
            txtAP.setText(String.valueOf(hero.getAp()));
        }
    }
    
    // TAMBAHKAN METHOD INI
    public void updateDisplay() {
        if (currentHero != null) {
            txtNama.setText(currentHero.getName());
            txtLevel.setText(String.valueOf(currentHero.getLevel()));
            txtHP.setText(String.valueOf(currentHero.getHp()));
            txtAP.setText(String.valueOf(currentHero.getAp()));
        }
    }
    
    // TAMBAHKAN METHOD INI
    public void clearHero() {
        currentHero = null;
        txtNama.setText("Masukkan nama hero");
        txtNama.setForeground(Color.GRAY);
        txtLevel.setText("Masukkan level hero");
        txtLevel.setForeground(Color.GRAY);
        txtHP.setText("Masukkan HP hero");
        txtHP.setForeground(Color.GRAY);
        txtAP.setText("Masukkan AP hero");
        txtAP.setForeground(Color.GRAY);
    }

    private void addPlaceholder(JTextField field, String placeholder) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }
}