import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class editenemypanel extends JPanel {
    private enemystatuspanel enemyStatus;
    private enemyskillpanel skillPanel;
    private List<Enemy> enemies;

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
        
        add(enemyStatus);
        add(skillPanel);
        add(btnSaveComplete);
        add(btnClearEnemies);
        
        System.out.println("EditEnemyPanel initialized");
    }
    
    private void saveCompleteEnemy() {
        try {
            Enemy enemy = enemyStatus.getCurrentEnemy();
            if (enemy == null) {
                JOptionPane.showMessageDialog(this, "Error: Save enemy status terlebih dahulu!");
                System.out.println("Save failed: Enemy status not saved");
                return;
            }
            
            // Clear enemies sebelumnya, simpan hanya 1 enemy
            enemies.clear();
            
            // Tambahkan skills ke enemy
            for (Skill skill : skillPanel.getSkills()) {
                enemy.addSkill(skill);
                System.out.println("Added enemy skill: " + skill.getName() + " damage: " + skill.getMultiplier());
            }
            
            enemies.add(enemy);
            
            System.out.println("Enemy saved: " + enemy.getName() + " HP: " + enemy.getHp() + " AP: " + enemy.getAp());
            
            JOptionPane.showMessageDialog(this, 
                "Enemy lengkap berhasil disimpan!\n" +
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
        System.out.println("All enemies cleared");
        JOptionPane.showMessageDialog(this, "Semua enemy telah dihapus!");
    }
    
    public List<Enemy> getEnemies() {
        System.out.println("Getting enemies, count: " + enemies.size());
        return enemies;
    }
    
    public boolean hasEnemies() {
        return !enemies.isEmpty();
    }
}