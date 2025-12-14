import java.util.Date;

public class BattleHistory {
    private int id;
    private String heroName;
    private String enemyName;
    private String result;
    private String battleLog;
    private Date battleDate;
    
    public BattleHistory() {}
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getHeroName() { return heroName; }
    public void setHeroName(String heroName) { this.heroName = heroName; }
    
    public String getEnemyName() { return enemyName; }
    public void setEnemyName(String enemyName) { this.enemyName = enemyName; }
    
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    
    public String getBattleLog() { return battleLog; }
    public void setBattleLog(String battleLog) { this.battleLog = battleLog; }
    
    public Date getBattleDate() { return battleDate; }
    public void setBattleDate(Date battleDate) { this.battleDate = battleDate; }
    
    @Override
    public String toString() {
        return String.format("%s vs %s - %s (%s)", 
            heroName, enemyName, result, battleDate);
    }
}