public class Recipient extends Person {
    private String requiredBloodGroup;

    public Recipient(String name, String area, String requiredBloodGroup) {
        super(name, area);
        this.requiredBloodGroup = requiredBloodGroup.toUpperCase();
    }

    public String getRequiredBloodGroup() {
        return requiredBloodGroup;
    }
}
