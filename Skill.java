public class Skill {
    private String name;
    private double multiplier;
    
    public Skill(String name, double multiplier) {
        this.name = name;
        this.multiplier = multiplier;
    }
    
    public String getName() { return name; }
    public double getMultiplier() { return multiplier; }
}