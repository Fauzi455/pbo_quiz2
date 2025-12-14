public class Enemy {
    private int id;
    private String name;
    private int hp;
    private int maxHp;
    private int ap;
    private int threat;
    private java.util.List<Skill> skills;
    private boolean isBoss;
    
    public Enemy(String name, int hp, int ap, int threat, boolean isBoss) {
        this.id=0;
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.ap = ap;
        this.threat = threat;
        this.skills = new java.util.ArrayList<>();
        this.isBoss = isBoss;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAp() { return ap; }
    public int getThreat() { return threat; }
    public java.util.List<Skill> getSkills() { return skills; }
    public boolean isBoss() { return isBoss; }
    
    public void setHp(int hp) { this.hp = hp; }
    public void addSkill(Skill skill) { skills.add(skill); }
    public void removeSkill(Skill skill) { skills.remove(skill); }
}
