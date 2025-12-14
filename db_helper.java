import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class db_helper {
    
    // ========== HERO OPERATIONS ==========
    
public static int saveHero(Hero hero) throws SQLException {
    String query = "INSERT INTO hero (name, level, hp, max_hp, ap) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = db_connection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
        
        stmt.setString(1, hero.getName());
        stmt.setInt(2, hero.getLevel());
        stmt.setInt(3, hero.getHp());
        stmt.setInt(4, hero.getMaxHp());
        stmt.setInt(5, hero.getAp());
        stmt.executeUpdate();
        
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            int heroId = rs.getInt(1);
            hero.setId(heroId);
            
            // ===== TAMBAHKAN INI: SIMPAN SKILL-SKILL HERO =====
            System.out.println("Saving skills for hero ID: " + heroId);
            for (Skill skill : hero.getSkills()) {
                // 1. Simpan skill ke tabel skill (jika belum ada)
                int skillId = saveSkill(skill);
                skill.setId(skillId);
                
                // 2. Hubungkan skill dengan hero
                addSkillToHero(heroId, skillId);
                
                System.out.println("  - Skill saved: " + skill.getName() + " (ID: " + skillId + ")");
            }
            // =================================================
            
            return heroId;
        }
    }
    return -1;
}
    
    public static List<Hero> loadAllHeroes() throws SQLException {
        List<Hero> heroes = new ArrayList<>();
        String query = "SELECT * FROM hero ORDER BY name";
        
        try (Connection conn = db_connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Hero hero = new Hero(
                    rs.getString("name"),
                    rs.getInt("level"),
                    rs.getInt("hp"),
                    rs.getInt("ap")
                );
                hero.setId(rs.getInt("id"));
                hero.setHp(rs.getInt("hp")); // Set current HP
                
                // Load hero skills
                List<Skill> heroSkills = loadHeroSkills(hero.getId());
                for (Skill skill : heroSkills) {
                    hero.addSkill(skill);
                }
                
                heroes.add(hero);
            }
        }
        return heroes;
    }
    
    public static void updateHero(Hero hero) throws SQLException {
        String query = "UPDATE hero SET name = ?, level = ?, hp = ?, max_hp = ?, ap = ? WHERE id = ?";
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, hero.getName());
            stmt.setInt(2, hero.getLevel());
            stmt.setInt(3, hero.getHp());
            stmt.setInt(4, hero.getMaxHp());
            stmt.setInt(5, hero.getAp());
            stmt.setInt(6, hero.getId());
            stmt.executeUpdate();
        }
    }
    
    public static void deleteHero(int heroId) throws SQLException {
        String query = "DELETE FROM hero WHERE id = ?";
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, heroId);
            stmt.executeUpdate();
        }
    }
    
    // ========== ENEMY OPERATIONS ==========
    
   public static int saveEnemy(Enemy enemy) throws SQLException {
    String query = "INSERT INTO enemy (name, hp, max_hp, ap, threat, is_boss) VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = db_connection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
        
        stmt.setString(1, enemy.getName());
        stmt.setInt(2, enemy.getHp());
        stmt.setInt(3, enemy.getMaxHp());
        stmt.setInt(4, enemy.getAp());
        stmt.setInt(5, enemy.getThreat());
        stmt.setBoolean(6, enemy.isBoss());
        stmt.executeUpdate();
        
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            int enemyId = rs.getInt(1);
            enemy.setId(enemyId);
            
            // ===== TAMBAHKAN INI: SIMPAN SKILL-SKILL ENEMY =====
            System.out.println("Saving skills for enemy ID: " + enemyId);
            for (Skill skill : enemy.getSkills()) {
                // 1. Simpan skill ke tabel skill (jika belum ada)
                int skillId = saveSkill(skill);
                skill.setId(skillId);
                
                // 2. Hubungkan skill dengan enemy
                addSkillToEnemy(enemyId, skillId);
                
                System.out.println("  - Skill saved: " + skill.getName() + " (ID: " + skillId + ")");
            }
            // ===================================================
            
            return enemyId;
        }
    }
    return -1;
}
    
    public static List<Enemy> loadAllEnemies() throws SQLException {
        List<Enemy> enemies = new ArrayList<>();
        String query = "SELECT * FROM enemy ORDER BY name";
        
        try (Connection conn = db_connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Enemy enemy = new Enemy(
                    rs.getString("name"),
                    rs.getInt("hp"),
                    rs.getInt("ap"),
                    rs.getInt("threat"),
                    rs.getBoolean("is_boss")
                );
                enemy.setId(rs.getInt("id"));
                
                // Load enemy skills
                List<Skill> enemySkills = loadEnemySkills(enemy.getId());
                for (Skill skill : enemySkills) {
                    enemy.addSkill(skill);
                }
                
                enemies.add(enemy);
            }
        }
        return enemies;
    }
    
    // ========== SKILL OPERATIONS ==========
    
    public static int saveSkill(Skill skill) throws SQLException {
    // CEK DULU: Apakah skill dengan nama yang sama sudah ada?
    String checkQuery = "SELECT id FROM skill WHERE name = ?";
    try (Connection conn = db_connection.getConnection();
         PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
        
        checkStmt.setString(1, skill.getName());
        ResultSet rs = checkStmt.executeQuery();
        
        if (rs.next()) {
            // Skill sudah ada, return ID yang sudah ada
            int existingId = rs.getInt("id");
            System.out.println("Skill '" + skill.getName() + "' already exists with ID: " + existingId);
            return existingId;
        }
    }
    
    // Skill belum ada, insert baru
    String insertQuery = "INSERT INTO skill (name, multiplier) VALUES (?, ?)";
    try (Connection conn = db_connection.getConnection();
         PreparedStatement insertStmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
        
        insertStmt.setString(1, skill.getName());
        insertStmt.setDouble(2, skill.getMultiplier());
        insertStmt.executeUpdate();
        
        ResultSet rs = insertStmt.getGeneratedKeys();
        if (rs.next()) {
            int newId = rs.getInt(1);
            System.out.println("New skill '" + skill.getName() + "' saved with ID: " + newId);
            return newId;
        }
    }
    return -1;
}
    
    public static List<Skill> loadAllSkills() throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String query = "SELECT * FROM skill ORDER BY name";
        
        try (Connection conn = db_connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Skill skill = new Skill(
                    rs.getString("name"),
                    rs.getDouble("multiplier")
                );
                skill.setId(rs.getInt("id"));
                skills.add(skill);
            }
        }
        return skills;
    }
    
    // ========== HERO-SKILL RELATIONSHIP ==========
    
    public static void addSkillToHero(int heroId, int skillId) throws SQLException {
        String query = "INSERT INTO hero_skill (hero_id, skill_id) VALUES (?, ?)";
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, heroId);
            stmt.setInt(2, skillId);
            stmt.executeUpdate();
        }
    }
    
    public static List<Skill> loadHeroSkills(int heroId) throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String query = "SELECT s.* FROM skill s " +
                      "JOIN hero_skill hs ON s.id = hs.skill_id " +
                      "WHERE hs.hero_id = ?";
        
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, heroId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Skill skill = new Skill(
                    rs.getString("name"),
                    rs.getDouble("multiplier")
                );
                skill.setId(rs.getInt("id"));
                skills.add(skill);
            }
        }
        return skills;
    }
    
    // ========== ENEMY-SKILL RELATIONSHIP ==========
    
    public static void addSkillToEnemy(int enemyId, int skillId) throws SQLException {
        String query = "INSERT INTO enemy_skill (enemy_id, skill_id) VALUES (?, ?)";
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, enemyId);
            stmt.setInt(2, skillId);
            stmt.executeUpdate();
        }
    }
    
    public static List<Skill> loadEnemySkills(int enemyId) throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String query = "SELECT s.* FROM skill s " +
                      "JOIN enemy_skill es ON s.id = es.skill_id " +
                      "WHERE es.enemy_id = ?";
        
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, enemyId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Skill skill = new Skill(
                    rs.getString("name"),
                    rs.getDouble("multiplier")
                );
                skill.setId(rs.getInt("id"));
                skills.add(skill);
            }
        }
        return skills;
    }
    
    // ========== BATTLE HISTORY ==========
    
    public static void saveBattleResult(String heroName, String enemyName, 
                                        String result, String battleLog) throws SQLException {
        String query = "INSERT INTO battle_history (hero_name, enemy_name, result, battle_log, battle_date) " +
                      "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        
        try (Connection conn = db_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, heroName);
            stmt.setString(2, enemyName);
            stmt.setString(3, result);
            stmt.setString(4, battleLog);
            stmt.executeUpdate();
        }
    }
    
    public static List<BattleHistory> loadBattleHistory() throws SQLException {
        List<BattleHistory> historyList = new ArrayList<>();
        String query = "SELECT * FROM battle_history ORDER BY battle_date DESC";
        
        try (Connection conn = db_connection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                BattleHistory history = new BattleHistory();
                history.setId(rs.getInt("id"));
                history.setHeroName(rs.getString("hero_name"));
                history.setEnemyName(rs.getString("enemy_name"));
                history.setResult(rs.getString("result"));
                history.setBattleLog(rs.getString("battle_log"));
                history.setBattleDate(rs.getTimestamp("battle_date"));
                historyList.add(history);
            }
        }
        return historyList;
    }
}