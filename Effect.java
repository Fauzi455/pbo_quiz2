public class Effect {
    private String name;
    private int duration;
    private int value;
    
    public Effect(String name, int duration, int value) {
        this.name = name;
        this.duration = duration;
        this.value = value;
    }
    
    public String getName() { return name; }
    public int getDuration() { return duration; }
    public int getValue() { return value; }
    public void setDuration(int duration) { this.duration = duration; }
}