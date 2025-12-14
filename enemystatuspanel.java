import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class enemystatuspanel extends JPanel {
    public JTextField txtNama;
    public JTextField txtHP;
    public JTextField txtAP;
    public JTextField txtThreat;
    public JCheckBox chkBoss;
    public JButton btnSave;
    
    private Enemy currentEnemy;

    public enemystatuspanel() {
        setLayout(null);
        setBorder(new TitledBorder("Enemy Status"));
        String phNama = "Masukkan nama musuh";
        String phHP = "Masukkan HP musuh";
        String phAP = "Masukkan AP musuh";
        String phThreat = "Masukkan Threat musuh";

        JLabel lblNama = new JLabel("Nama Enemy");
        lblNama.setBounds(20, 30, 120, 25);

        txtNama = new JTextField(phNama);
        txtNama.setForeground(Color.GRAY);
        txtNama.setBounds(150, 30, 150, 25);

        JLabel lblHP = new JLabel("HP");
        lblHP.setBounds(20, 70, 120, 25);

        txtHP = new JTextField(phHP);
        txtHP.setForeground(Color.GRAY);
        txtHP.setBounds(150, 70, 150, 25);

        JLabel lblAP = new JLabel("AP");
        lblAP.setBounds(20, 110, 120, 25);

        txtAP = new JTextField(phAP);
        txtAP.setForeground(Color.GRAY);
        txtAP.setBounds(150, 110, 150, 25);

        JLabel lblThreat = new JLabel("Threat");
        lblThreat.setBounds(20, 150, 120, 25);

        txtThreat = new JTextField(phThreat);
        txtThreat.setForeground(Color.GRAY);
        txtThreat.setBounds(150, 150, 150, 25);
        
        chkBoss = new JCheckBox("Boss Monster");
        chkBoss.setBounds(20, 190, 150, 25);
        
        addPlaceholder(txtNama, phNama);
        addPlaceholder(txtHP, phHP);
        addPlaceholder(txtAP, phAP);
        addPlaceholder(txtThreat, phThreat);

        btnSave = new JButton("Save Enemy");
        btnSave.setBounds(120, 220, 100, 30);
        btnSave.addActionListener(e -> saveEnemy());

        add(lblNama);
        add(txtNama);
        add(lblHP);
        add(txtHP);
        add(lblAP);
        add(txtAP);
        add(lblThreat);
        add(txtThreat);
        add(chkBoss);
        add(btnSave);
    }
    
    private void saveEnemy() {
        try {
            String name = txtNama.getText();
            if (name.isEmpty() || name.equals("Masukkan nama musuh")) {
                JOptionPane.showMessageDialog(this, "Error: Nama enemy tidak boleh kosong!");
                return;
            }
            
            int hp = Integer.parseInt(txtHP.getText());
            int ap = Integer.parseInt(txtAP.getText());
            int threat = Integer.parseInt(txtThreat.getText());
            boolean isBoss = chkBoss.isSelected();
            
            // PERBAIKAN: Validasi nilai minimal
            if (hp <= 0 || ap <= 0 || threat <= 0) {
                JOptionPane.showMessageDialog(this, "Error: HP, AP, dan Threat harus lebih dari 0!");
                return;
            }
            
            currentEnemy = new Enemy(name, hp, ap, threat, isBoss);
            JOptionPane.showMessageDialog(this, 
                "Enemy berhasil disimpan!\n" +
                (isBoss ? "Boss Monster: " : "Monster: ") + name +
                "\nHP: " + hp + ", AP: " + ap + ", Threat: " + threat);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error: Pastikan HP, AP, dan Threat diisi dengan angka yang valid!");
        }
    }
    
    public Enemy getCurrentEnemy() {
        return currentEnemy;
    }
    
    // TAMBAHKAN METHOD INI
    public void setCurrentEnemy(Enemy enemy) {
        this.currentEnemy = enemy;
        if (enemy != null) {
            txtNama.setText(enemy.getName());
            txtHP.setText(String.valueOf(enemy.getHp()));
            txtAP.setText(String.valueOf(enemy.getAp()));
            txtThreat.setText(String.valueOf(enemy.getThreat()));
            chkBoss.setSelected(enemy.isBoss());
        }
    }
    
    // TAMBAHKAN METHOD INI
    public void updateDisplay() {
        if (currentEnemy != null) {
            txtNama.setText(currentEnemy.getName());
            txtHP.setText(String.valueOf(currentEnemy.getHp()));
            txtAP.setText(String.valueOf(currentEnemy.getAp()));
            txtThreat.setText(String.valueOf(currentEnemy.getThreat()));
            chkBoss.setSelected(currentEnemy.isBoss());
        }
    }
    
    // TAMBAHKAN METHOD INI
    public void clearEnemy() {
        currentEnemy = null;
        txtNama.setText("Masukkan nama musuh");
        txtNama.setForeground(Color.GRAY);
        txtHP.setText("Masukkan HP musuh");
        txtHP.setForeground(Color.GRAY);
        txtAP.setText("Masukkan AP musuh");
        txtAP.setForeground(Color.GRAY);
        txtThreat.setText("Masukkan Threat musuh");
        txtThreat.setForeground(Color.GRAY);
        chkBoss.setSelected(false);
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