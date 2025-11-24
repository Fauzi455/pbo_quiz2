import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class editheropanel extends JPanel {
    private herostatuspanel heroStatus;
    private skilleditorpanel skillPanel;
    private outputpanel output;
    private editenemypanel enemyPanel;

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

        output = new outputpanel();
        output.setBounds(10, 320, 840, 380);

        add(heroStatus);
        add(skillPanel);
        add(btnSim);
        add(output);
        
        System.out.println("EditHeroPanel initialized");
    }
    
    public void setEnemyPanel(editenemypanel enemyPanel) {
        this.enemyPanel = enemyPanel;
        System.out.println("EnemyPanel connected to HeroPanel");
    }
    
    private void runSimulation() {
        System.out.println("Run Simulation clicked");
        
        try {
            Hero hero = heroStatus.getCurrentHero();
            if (hero == null) {
                output.txtOutput.setText("Error: Hero belum disimpan!\nSilakan save hero terlebih dahulu!");
                System.out.println("Error: Hero null");
                return;
            }
            
            System.out.println("Hero found: " + hero.getName());
            
            // PERBAIKAN: Cek enemy panel connection
            if (enemyPanel == null) {
                output.txtOutput.setText("Error: Enemy panel tidak terhubung!\nRestart aplikasi.");
                System.out.println("Error: EnemyPanel null");
                return;
            }
            
            List<Enemy> enemies = enemyPanel.getEnemies();
            System.out.println("Enemies count: " + enemies.size());
            
            if (enemies.isEmpty()) {
                output.txtOutput.setText("Error: Belum ada enemy yang disimpan!\n\n" +
                        "Silakan pergi ke tab 'Edit Enemy' untuk:\n" +
                        "1. Isi status enemy (nama, HP, AP, Threat)\n" +
                        "2. Klik 'Save Enemy'\n" +
                        "3. Tambah skill enemy (jika ada)\n" +
                        "4. Klik 'Simpan Enemy Lengkap'\n" +
                        "5. Kembali ke tab ini untuk jalankan simulasi");
                return;
            }
            
            // Debug info tentang enemy
            for (Enemy enemy : enemies) {
                System.out.println("Enemy: " + enemy.getName() + " HP: " + enemy.getHp() + " AP: " + enemy.getAp());
            }
            
            // Add skills to hero
            hero.getSkills().clear();
            for (Skill skill : skillPanel.getSkills()) {
                hero.addSkill(skill);
                System.out.println("Added skill: " + skill.getName() + " multiplier: " + skill.getMultiplier());
            }
            
            // Add effects
            hero.getEffects().clear();
            hero.addEffect(new Effect("Shield", 3, -10));
            hero.addEffect(new Effect("Regen", 4, 8));
            
            System.out.println("Running battle simulation...");
            
            // Run battle simulation
            String battleLog = BattleSimulator.simulateBattle(hero, enemies);
            output.txtOutput.setText(battleLog);
            
            System.out.println("Simulation completed successfully");
            
        } catch (Exception e) {
            System.out.println("Error during simulation: " + e.getMessage());
            e.printStackTrace();
            output.txtOutput.setText("Error selama simulasi: " + e.getMessage() + "\n\nCek console untuk detail.");
        }
    }
}