import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class DonorManager {
    private ArrayList<Donor> donors = new ArrayList<>();
    private final String FILE_NAME = "donors.txt";
    private final List<String> VALID_GROUPS = Arrays.asList("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-");

    public DonorManager() {
        loadFromFile();
    }

    public void validateBloodGroup(String bg) throws InvalidBloodGroupException {
        if (!VALID_GROUPS.contains(bg.trim().toUpperCase())) {
            throw new InvalidBloodGroupException("Invalid Blood Group! Valid groups: A+, A-, B+, B-, O+, O-, AB+, AB-");
        }
    }

    public void registerDonor(String name, String area, String phone, int age, String bloodGroup, int daysSinceLastDonation)
            throws InvalidAgeException, InvalidBloodGroupException, DonorNotEligibleException {
        if (name.trim().isEmpty() || area.trim().isEmpty() || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Name, area, and phone cannot be empty!");
        }
        if (age < 18 || age > 60) {
            throw new InvalidAgeException("Invalid Age! Donor age must be between 18 and 60.");
        }
        if (daysSinceLastDonation < 0) {
            throw new DonorNotEligibleException("Days since last donation cannot be negative!");
        }
        validateBloodGroup(bloodGroup);

        Donor donor = new Donor(name.trim().replace(",", "-"), area.trim().replace(",", "-"),
                phone.trim(), age, bloodGroup.trim().toUpperCase(), daysSinceLastDonation);
        donors.add(donor);
        saveToFile();
        System.out.println("Donor registered and saved successfully!");
    }

    private boolean isCompatible(String donorBG, String patientBG) {
        switch (patientBG) {
            case "O-":
                return donorBG.equals("O-");
            case "O+":
                return donorBG.equals("O-") || donorBG.equals("O+");
            case "A-":
                return donorBG.equals("O-") || donorBG.equals("A-");
            case "A+":
                return donorBG.equals("O-") || donorBG.equals("O+") || donorBG.equals("A-") || donorBG.equals("A+");
            case "B-":
                return donorBG.equals("O-") || donorBG.equals("B-");
            case "B+":
                return donorBG.equals("O-") || donorBG.equals("O+") || donorBG.equals("B-") || donorBG.equals("B+");
            case "AB-":
                return donorBG.equals("O-") || donorBG.equals("A-") || donorBG.equals("B-") || donorBG.equals("AB-");
            case "AB+":
                return true;
            default:
                return false;
        }
    }

    public ArrayList<Donor> searchDonor(String bloodGroup, DonationProcess process) throws InvalidBloodGroupException {
        validateBloodGroup(bloodGroup);
        String cleanBG = bloodGroup.trim().toUpperCase();
        ArrayList<Donor> matched = new ArrayList<>();
        for (Donor d : donors) {
            if (isCompatible(d.getBloodGroup(), cleanBG) && process.checkEligibility(d.getLastDonationDate())) {
                matched.add(d);
            }
        }
        return matched;
    }

    public ArrayList<Donor> searchDonor(String bloodGroup, String area, DonationProcess process) throws InvalidBloodGroupException {
        validateBloodGroup(bloodGroup);
        String cleanBG = bloodGroup.trim().toUpperCase();
        String cleanArea = area.trim();
        ArrayList<Donor> matched = new ArrayList<>();
        for (Donor d : donors) {
            if (isCompatible(d.getBloodGroup(), cleanBG)
                    && d.getArea().equalsIgnoreCase(cleanArea)
                    && process.checkEligibility(d.getLastDonationDate())) {
                matched.add(d);
            }
        }
        return matched;
    }

    public void checkSingleDonorEligibility(String name, DonationProcess process) throws DonorNotEligibleException {
        for (Donor d : donors) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                if (!process.checkEligibility(d.getLastDonationDate())) {
                    throw new DonorNotEligibleException("Donor " + d.getName() + " is NOT eligible yet! Last donated "
                            + d.getLastDonationDate() + " days ago.");
                } else {
                    System.out.println("Donor " + d.getName() + " is ELIGIBLE to donate!");
                    return;
                }
            }
        }
        System.out.println("Donor not found!");
    }

    public void recordCompletedDonation(String name) {
        for (Donor d : donors) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                d.setLastDonationDate(0);
                saveToFile();
                System.out.println("Donation recorded! " + d.getName() + "'s last donation timer is now reset to 0 days.");
                return;
            }
        }
        System.out.println("Donor not found!");
    }

    public void viewAllDonors() {
        if (donors.isEmpty()) {
            System.out.println("No donors registered yet.");
            return;
        }
        System.out.println("\n--- Registered Donors (Privacy Protected) ---");
        for (Donor d : donors) {
            String maskedPhone = d.getPhone().length() >= 4
                    ? d.getPhone().substring(0, 3) + "*****" + d.getPhone().substring(d.getPhone().length() - 3)
                    : "Hidden";
            System.out.println("Name: " + d.getName() + " | BG: " + d.getBloodGroup() + " | Area: " + d.getArea()
                    + " | Age: " + d.getAge() + " | Last Donated: " + d.getLastDonationDate() + " days ago | Phone: " + maskedPhone);
        }
    }

    public ArrayList<Donor> getAllDonorsList() {
        return donors;
    }

    public String checkSingleDonorEligibilityGUI(String name, DonationProcess process) throws DonorNotEligibleException {
        for (Donor d : donors) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                if (!process.checkEligibility(d.getLastDonationDate())) {
                    throw new DonorNotEligibleException("Donor " + d.getName() + " is NOT eligible yet! Last donated "
                            + d.getLastDonationDate() + " days ago.");
                } else {
                    return "Donor " + d.getName() + " is ELIGIBLE to donate!";
                }
            }
        }
        return "Donor not found!";
    }

    public String recordCompletedDonationGUI(String name) {
        for (Donor d : donors) {
            if (d.getName().equalsIgnoreCase(name.trim())) {
                d.setLastDonationDate(0);
                saveToFile();
                return "Donation recorded! " + d.getName() + "'s last donation timer is now reset to 0 days.";
            }
        }
        return "Donor not found!";
    }

    public void saveToFile() {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            for (Donor d : donors) {
                writer.write(d.getName() + "," + d.getArea() + "," + d.getPhone() + ","
                        + d.getAge() + "," + d.getBloodGroup() + "," + d.getLastDonationDate() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    donors.add(new Donor(parts[0], parts[1], parts[2],
                            Integer.parseInt(parts[3]), parts[4], Integer.parseInt(parts[5])));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}
