import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;


public class editenemypanel extends JPanel {
    private enemystatuspanel enemyStatus;
    private enemyskillpanel skillPanel;
    private List<Enemy> enemies;
    
    // Tambahkan tombol database
    private JButton btnSaveToDB;
    private JButton btnLoadFromDB;

    public editenemypanel() {
        setLayout(null);
        enemies = new ArrayList<>();
        
        enemyStatus = new enemystatuspanel();
        enemyStatus.setBounds(10, 10, 350, 250);
        
        skillPanel = new enemyskillpanel();
        skillPanel.setBounds(400, 10, 350, 250);
        
        JButton btnSaveComplete = new JButton("Simpan Enemy Lengkap");
        btnSaveComplete.setBounds(300, 270, 200, 35);
        btnSaveComplete.addActionListener(e -> saveCompleteEnemy());
        
        JButton btnClearEnemies = new JButton("Clear All Enemies");
        btnClearEnemies.setBounds(300, 310, 200, 35);
        btnClearEnemies.addActionListener(e -> clearEnemies());
        
        // Tombol Database
        btnSaveToDB = new JButton("Save Enemy ke DB");
        btnSaveToDB.setBounds(10, 270, 140, 35);
        btnSaveToDB.addActionListener(e -> saveEnemyToDatabase());
        
        btnLoadFromDB = new JButton("Load Enemies dari DB");
        btnLoadFromDB.setBounds(160, 270, 140, 35);
        btnLoadFromDB.addActionListener(e -> loadEnemiesFromDatabase());

        add(enemyStatus);
        add(skillPanel);
        add(btnSaveComplete);
        add(btnClearEnemies);
        add(btnSaveToDB);
        add(btnLoadFromDB);
        
        System.out.println("EditEnemyPanel initialized with database features");
    }
    
    private void saveEnemyToDatabase() {
        try {
            Enemy enemy = enemyStatus.getCurrentEnemy();
            if (enemy == null) {
                JOptionPane.showMessageDialog(this, 
                    "Error: Enemy belum dibuat!\nBuat enemy terlebih dahulu di panel status.");
                return;
            }
            
            // Simpan enemy ke database
            int enemyId = db_helper.saveEnemy(enemy);
            enemy.setId(enemyId);
            
            // Simpan skills ke database dan link ke enemy
            for (Skill skill : skillPanel.getSkills()) {
                int skillId = db_helper.saveSkill(skill);
                skill.setId(skillId);
                db_helper.addSkillToEnemy(enemyId, skillId);
            }
            
            JOptionPane.showMessageDialog(this,
                "Enemy berhasil disimpan ke database!\n" +
                "ID Enemy: " + enemyId + "\n" +
                "Nama: " + enemy.getName() + "\n" +
                "HP: " + enemy.getHp() + "\n" +
                "AP: " + enemy.getAp() + "\n" +
                "Threat: " + enemy.getThreat() + "\n" +
                "Tipe: " + (enemy.isBoss() ? "Boss Monster" : "Monster") + "\n" +
                "Skills: " + skillPanel.getSkills().size() + " skill(s)");
            
            System.out.println("Enemy saved to database: " + enemy.getName() + " (ID: " + enemyId + ")");
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error menyimpan enemy ke database:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadEnemiesFromDatabase() {
        try {
            List<Enemy> enemiesFromDB = db_helper.loadAllEnemies();
            
            if (enemiesFromDB.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Tidak ada enemy di database.\nSilakan buat enemy baru dan save ke database.");
                return;
            }
            
            // Buat dialog untuk memilih enemy
            String[] enemyNames = enemiesFromDB.stream()
                .map(e -> e.getId() + " - " + e.getName() + 
                     (e.isBoss() ? " [BOSS]" : "") + 
                     " (HP: " + e.getHp() + ")")
                .toArray(String[]::new);
            
            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Pilih enemy yang ingin dimuat:",
                "Load Enemy dari Database",
                JOptionPane.QUESTION_MESSAGE,
                null,
                enemyNames,
                enemyNames[0]
            );
            
            if (selected != null) {
                // Extract enemy ID from selection
                int enemyId = Integer.parseInt(selected.split(" - ")[0]);
                Enemy selectedEnemy = enemiesFromDB.stream()
                    .filter(e -> e.getId() == enemyId)
                    .findFirst()
                    .orElse(null);
                
                if (selectedEnemy != null) {
                    // Set enemy ke enemyStatus panel
                    enemyStatus.setCurrentEnemy(selectedEnemy);
                    
                    // Clear skill panel dan tambahkan skills dari enemy
                    skillPanel.getSkills().clear();
                    for (Skill skill : selectedEnemy.getSkills()) {
                        skillPanel.getSkills().add(skill);
                    }
                    
                    // Update UI
                    enemyStatus.updateDisplay();
                    
                    JOptionPane.showMessageDialog(this,
                        "Enemy berhasil dimuat dari database!\n" +
                        "Nama: " + selectedEnemy.getName() + "\n" +
                        "Skills: " + selectedEnemy.getSkills().size() + " skill(s)");
                    
                    System.out.println("Enemy loaded from database: " + selectedEnemy.getName());
                }
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error memuat enemies dari database:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void saveCompleteEnemy() {
        try {
            Enemy enemy = enemyStatus.getCurrentEnemy();
            if (enemy == null) {
                JOptionPane.showMessageDialog(this, "Error: Save enemy status terlebih dahulu!");
                return;
            }
            
            // Clear enemies sebelumnya, simpan hanya 1 enemy
            enemies.clear();
            
            // Tambahkan skills ke enemy
            for (Skill skill : skillPanel.getSkills()) {
                enemy.addSkill(skill);
            }
            
            enemies.add(enemy);
            
            JOptionPane.showMessageDialog(this, 
                "Enemy lengkap berhasil disimpan ke memori!\n" +
                "Nama: " + enemy.getName() + "\n" +
                "HP: " + enemy.getHp() + "\n" + 
                "AP: " + enemy.getAp() + "\n" +
                "Threat: " + enemy.getThreat() + "\n" +
                "Tipe: " + (enemy.isBoss() ? "Boss Monster" : "Monster") + "\n" +
                "Skills: " + skillPanel.getSkills().size() + " skill(s)");
                
        } catch (Exception e) {
            System.out.println("Error saving enemy: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void clearEnemies() {
        enemies.clear();
        JOptionPane.showMessageDialog(this, "Semua enemy telah dihapus dari memori!");
    }
    
    public List<Enemy> getEnemies() {
        return enemies;
    }
    
    public boolean hasEnemies() {
        return !enemies.isEmpty();
    }
}