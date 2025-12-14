import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.sql.SQLException;

public class editheropanel extends JPanel {
    private herostatuspanel heroStatus;
    private skilleditorpanel skillPanel;
    private outputpanel output;
    private editenemypanel enemyPanel;
    
    // Tambahkan tombol database
    private JButton btnSaveToDB;
    private JButton btnLoadFromDB;
    private JButton btnClearHeroes;

    public editheropanel() {
        setLayout(null);
        
        heroStatus = new herostatuspanel();
        heroStatus.setBounds(10, 10, 350, 250);

        skillPanel = new skilleditorpanel();
        skillPanel.setBounds(400, 10, 350, 250);

        JButton btnSim = new JButton("Jalankan Simulasi!");
        btnSim.setBounds(300, 270, 200, 35);
        btnSim.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runSimulation();
            }
        });
        
        // Tombol Database
        btnSaveToDB = new JButton("Save Hero ke DB");
        btnSaveToDB.setBounds(10, 270, 140, 35);
        btnSaveToDB.addActionListener(e -> saveHeroToDatabase());
        
        btnLoadFromDB = new JButton("Load Heroes dari DB");
        btnLoadFromDB.setBounds(160, 270, 140, 35);
        btnLoadFromDB.addActionListener(e -> loadHeroesFromDatabase());
        
        btnClearHeroes = new JButton("Clear Hero");
        btnClearHeroes.setBounds(510, 270, 140, 35);
        btnClearHeroes.addActionListener(e -> clearCurrentHero());

        output = new outputpanel();
        output.setBounds(10, 320, 840, 380);

        add(heroStatus);
        add(skillPanel);
        add(btnSim);
        add(btnSaveToDB);
        add(btnLoadFromDB);
        add(btnClearHeroes);
        add(output);
        
        System.out.println("EditHeroPanel initialized with database features");
    }
    
    private void saveHeroToDatabase() {
        try {
            Hero hero = heroStatus.getCurrentHero();
            if (hero == null) {
                JOptionPane.showMessageDialog(this, 
                    "Error: Hero belum dibuat!\nBuat hero terlebih dahulu di panel status.");
                return;
            }
            
            // Simpan hero ke database
            int heroId = db_helper.saveHero(hero);
            hero.setId(heroId);
            
            // Simpan skills ke database dan link ke hero
            for (Skill skill : skillPanel.getSkills()) {
                int skillId = db_helper.saveSkill(skill);
                skill.setId(skillId);
                db_helper.addSkillToHero(heroId, skillId);
            }
            
            JOptionPane.showMessageDialog(this,
                "Hero berhasil disimpan ke database!\n" +
                "ID Hero: " + heroId + "\n" +
                "Nama: " + hero.getName() + "\n" +
                "Level: " + hero.getLevel() + "\n" +
                "HP: " + hero.getHp() + "\n" +
                "AP: " + hero.getAp() + "\n" +
                "Skills: " + skillPanel.getSkills().size() + " skill(s)");
            
            System.out.println("Hero saved to database: " + hero.getName() + " (ID: " + heroId + ")");
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error menyimpan hero ke database:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadHeroesFromDatabase() {
        try {
            List<Hero> heroes = db_helper.loadAllHeroes();
            
            if (heroes.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Tidak ada hero di database.\nSilakan buat hero baru dan save ke database.");
                return;
            }
            
            // Buat dialog untuk memilih hero
            String[] heroNames = heroes.stream()
                .map(h -> h.getId() + " - " + h.getName() + " (Lvl " + h.getLevel() + ")")
                .toArray(String[]::new);
            
            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Pilih hero yang ingin dimuat:",
                "Load Hero dari Database",
                JOptionPane.QUESTION_MESSAGE,
                null,
                heroNames,
                heroNames[0]
            );
            
            if (selected != null) {
                // Extract hero ID from selection
                int heroId = Integer.parseInt(selected.split(" - ")[0]);
                Hero selectedHero = heroes.stream()
                    .filter(h -> h.getId() == heroId)
                    .findFirst()
                    .orElse(null);
                
                if (selectedHero != null) {
                    // Set hero ke heroStatus panel
                    heroStatus.setCurrentHero(selectedHero);
                    
                    // Clear skill panel dan tambahkan skills dari hero
                    skillPanel.getSkills().clear();
                    for (Skill skill : selectedHero.getSkills()) {
                        skillPanel.getSkills().add(skill);
                    }
                    
                    // Update UI
                    heroStatus.updateDisplay();
                    
                    JOptionPane.showMessageDialog(this,
                        "Hero berhasil dimuat dari database!\n" +
                        "Nama: " + selectedHero.getName() + "\n" +
                        "Skills: " + selectedHero.getSkills().size() + " skill(s)");
                    
                    System.out.println("Hero loaded from database: " + selectedHero.getName());
                }
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error memuat heroes dari database:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void clearCurrentHero() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin menghapus hero saat ini?\n" +
            "Ini hanya menghapus dari memori, tidak dari database.",
            "Konfirmasi Clear Hero",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            heroStatus.clearHero();
            skillPanel.getSkills().clear();
            JOptionPane.showMessageDialog(this, "Hero berhasil di-clear dari memori!");
        }
    }
    
    // Metode runSimulation tetap sama...
    private void runSimulation() {
        try {
            Hero hero = heroStatus.getCurrentHero();
            if (hero == null) {
                output.txtOutput.setText("Error: Hero belum disimpan!\nSilakan save hero terlebih dahulu!");
                return;
            }
            
            if (enemyPanel == null || !enemyPanel.hasEnemies()) {
                output.txtOutput.setText("Error: Belum ada enemy yang disimpan!");
                return;
            }
            
            List<Enemy> enemies = enemyPanel.getEnemies();
            
            // Add skills to hero
            hero.getSkills().clear();
            for (Skill skill : skillPanel.getSkills()) {
                hero.addSkill(skill);
            }
            
            // Run battle simulation
            String battleLog = BattleSimulator.simulateBattle(hero, enemies);
            output.txtOutput.setText(battleLog);
            
            // Save battle result to database
            String result = battleLog.contains("MENANG") ? "WIN" : 
                           battleLog.contains("KALAH") ? "LOSE" : "DRAW";
            db_helper.saveBattleResult(
                hero.getName(), 
                enemies.get(0).getName(), 
                result, 
                battleLog
            );
            
        } catch (Exception e) {
            output.txtOutput.setText("Error selama simulasi: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void setEnemyPanel(editenemypanel enemyPanel) {
        this.enemyPanel = enemyPanel;
    }
}