import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class enemyskillpanel extends JPanel {

    public JTextField txtSkillName;
    public JTextField txtDamage;
    public JButton btnAdd;
    public JButton btnDelete;
    
    private java.util.List<Skill> skills;

    public enemyskillpanel() {
        setLayout(null);
        setBorder(new TitledBorder("Edit Skill Enemy"));
        
        skills = new java.util.ArrayList<>();

        String phSkill = "Masukkan skill musuh";
        String phDamage = "Masukkan damage skill";

        JLabel lblSkill = new JLabel("Nama Skill");
        lblSkill.setBounds(20, 30, 120, 25);

        txtSkillName = new JTextField(phSkill);
        txtSkillName.setForeground(Color.GRAY);
        txtSkillName.setBounds(150, 30, 150, 25);

        JLabel lblDamage = new JLabel("Damage");
        lblDamage.setBounds(20, 70, 120, 25);

        txtDamage = new JTextField(phDamage);
        txtDamage.setForeground(Color.GRAY);
        txtDamage.setBounds(150, 70, 150, 25);

        addPlaceholder(txtSkillName, phSkill);
        addPlaceholder(txtDamage, phDamage);

        btnAdd = new JButton("Add");
        btnAdd.setBounds(70, 120, 100, 30);
        btnAdd.addActionListener(e -> addSkill());

        btnDelete = new JButton("Delete");
        btnDelete.setBounds(180, 120, 100, 30);
        btnDelete.addActionListener(e -> deleteSkill());

        add(lblSkill);
        add(txtSkillName);
        add(lblDamage);
        add(txtDamage);
        add(btnAdd);
        add(btnDelete);
    }
    
    // PERBAIKAN: Tambah method untuk add skill dengan popup
    private void addSkill() {
        try {
            String name = txtSkillName.getText();
            if (name.isEmpty() || name.equals("Masukkan skill musuh")) {
                JOptionPane.showMessageDialog(this, "Error: Nama skill tidak boleh kosong!");
                return;
            }
            
            double damage = Double.parseDouble(txtDamage.getText());
            
            Skill skill = new Skill(name, damage);
            skills.add(skill);
            
            // PERBAIKAN: Tampilkan popup konfirmasi
            JOptionPane.showMessageDialog(this, 
                "Skill dengan nama " + name + " dengan " + damage + 
                " damage berhasil ditambahkan!");
                
            // Reset fields
            txtSkillName.setText("");
            txtDamage.setText("");
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Pastikan damage berupa angka!");
        }
    }
    
    // PERBAIKAN: Tambah method untuk delete skill dengan popup
    private void deleteSkill() {
        String name = txtSkillName.getText();
        if (name.isEmpty() || name.equals("Masukkan skill musuh")) {
            JOptionPane.showMessageDialog(this, "Error: Masukkan nama skill yang ingin dihapus!");
            return;
        }
        
        Skill toRemove = null;
        for (Skill skill : skills) {
            if (skill.getName().equals(name)) {
                toRemove = skill;
                break;
            }
        }
        
        if (toRemove != null) {
            skills.remove(toRemove);
            JOptionPane.showMessageDialog(this,
                "Skill dengan nama " + name + " berhasil dihapus!");
            txtSkillName.setText("");
            txtDamage.setText("");
        } else {
            JOptionPane.showMessageDialog(this,
                "Skill dengan nama " + name + " tidak ditemukan!");
        }
    }
    
    public java.util.List<Skill> getSkills() {
        return skills;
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