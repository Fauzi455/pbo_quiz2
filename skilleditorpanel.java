import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class skilleditorpanel extends JPanel {
    public JTextField txtSkillName;
    public JTextField txtMultiplier;
    public JButton btnAdd;
    public JButton btnDelete;

    private java.util.List<Skill> skills;

    public skilleditorpanel() {
        setLayout(null);
        setBorder(new TitledBorder("Edit Skill Hero"));
        String placeholderSkill = "Masukkan nama skill";
        String placeholderMultiplier = "Masukkan multiplier skill";

        skills = new java.util.ArrayList<>();

        JLabel lblSkill = new JLabel("Nama Skill");
        lblSkill.setBounds(20, 30, 120, 25);

        txtSkillName = new JTextField(placeholderSkill);
        txtSkillName.setForeground(Color.GRAY);
        txtSkillName.setBounds(150, 30, 150, 25);

        JLabel lblMul = new JLabel("Multiplier");
        lblMul.setBounds(20, 70, 120, 25);

        txtMultiplier = new JTextField(placeholderMultiplier);
        txtMultiplier.setForeground(Color.GRAY);
        txtMultiplier.setBounds(150, 70, 150, 25);

        addPlaceholder(txtSkillName, placeholderSkill);
        addPlaceholder(txtMultiplier, placeholderMultiplier);

        btnAdd = new JButton("Add Skill");
        btnAdd.setBounds(70, 120, 100, 30);
        btnAdd.addActionListener(e -> addSkill());

        btnDelete = new JButton("Delete Skill");
        btnDelete.setBounds(180, 120, 100, 30);
        btnDelete.addActionListener(e -> deleteSkill());

        add(lblSkill);
        add(txtSkillName);
        add(lblMul);
        add(txtMultiplier);
        add(btnAdd);
        add(btnDelete);
    }

    private void addSkill() {
        try {
            String name = txtSkillName.getText();
            if (name.isEmpty() || name.equals("Masukkan nama skill")) {
                JOptionPane.showMessageDialog(this, "Error: Nama skill tidak boleh kosong!");
                return;
            }

            double multiplier = Double.parseDouble(txtMultiplier.getText());

            // PERBAIKAN: Validasi multiplier yang realistis
            if (multiplier <= 0) {
                JOptionPane.showMessageDialog(this, "Error: Multiplier harus lebih dari 0!");
                return;
            }

            if (multiplier > 5.0) {
                JOptionPane.showMessageDialog(this,
                        "Warning: Multiplier terlalu besar! Disarankan 1.0 - 3.0\n" +
                                "Contoh: 1.2 untuk +20% damage, 1.5 untuk +50% damage");
                return;
            }

            Skill skill = new Skill(name, multiplier);
            skills.add(skill);

            JOptionPane.showMessageDialog(this,
                    "Skill dengan nama " + name + " dengan multiplier " + multiplier +
                            " berhasil ditambahkan!");

            txtSkillName.setText("");
            txtMultiplier.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error: Pastikan multiplier berupa angka!");
        }
    }

    private void deleteSkill() {
        String name = txtSkillName.getText();
        if (name.isEmpty() || name.equals("Masukkan nama skill")) {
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
            txtMultiplier.setText("");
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