public class Donor extends Person {
    private String phone;
    private int age;
    private String bloodGroup;
    private int lastDonationDate;

    public Donor(String name, String area, String phone, int age, String bloodGroup, int lastDonationDate) {
        super(name, area);
        this.phone = phone;
        this.age = age;
        this.bloodGroup = bloodGroup.toUpperCase();
        this.lastDonationDate = lastDonationDate;
    }

    public String getPhone() {
        return phone;
    }

    public int getAge() {
        return age;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(int lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }
}
