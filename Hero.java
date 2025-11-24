public class Hero {
    private String name;
    private int level;
    private int hp;
    private int maxHp;
    private int ap;
    private java.util.List<Skill> skills;
    private java.util.List<Effect> effects;
    
    public Hero(String name, int level, int hp, int ap) {
        this.name = name;
        this.level = level;
        this.hp = hp;
        this.maxHp = hp;
        this.ap = ap;
        this.skills = new java.util.ArrayList<>();
        this.effects = new java.util.ArrayList<>();
    }
    
    public String getName() { return name; }
    public int getLevel() { return level; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAp() { return ap; }
    public java.util.List<Skill> getSkills() { return skills; }
    public java.util.List<Effect> getEffects() { return effects; }
    
    public void setHp(int hp) { this.hp = hp; }
    public void addSkill(Skill skill) { skills.add(skill); }
    public void removeSkill(Skill skill) { skills.remove(skill); }
    public void addEffect(Effect effect) { effects.add(effect); }
    
    public int calculateBaseDamage() {
        return ap + (level * level);
    }
}