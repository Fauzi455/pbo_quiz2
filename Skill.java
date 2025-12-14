public class Skill {
    private int id;
    private String name;
    private double multiplier;
    
    public Skill(String name, double multiplier) {
        this.id=0;
        this.name = name;
        this.multiplier = multiplier;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public double getMultiplier() { return multiplier; }
}