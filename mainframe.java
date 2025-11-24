import javax.swing.*;
public class mainframe extends JFrame {
    private editenemypanel enemyPanel;
    private editheropanel heroPanel;

    public mainframe() {
        setTitle("Hero & Enemy Editor");
        setSize(900, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        
        // PERBAIKAN: Create panels dalam urutan yang benar
        enemyPanel = new editenemypanel();
        heroPanel = new editheropanel();
        
        // PERBAIKAN: Connect panels setelah kedua panel dibuat
        heroPanel.setEnemyPanel(enemyPanel);
        
        tabs.addTab("Edit Hero", heroPanel);
        tabs.addTab("Edit Enemy", enemyPanel);
        add(tabs);
        
        // PERBAIKAN: Debug info
        System.out.println("MainFrame initialized - HeroPanel connected to EnemyPanel");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            mainframe frame = new mainframe();
            frame.setVisible(true);
        });
    } 
}