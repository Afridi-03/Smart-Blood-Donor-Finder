import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DonorManager manager = new DonorManager();
        Notifiable alertService = new AlertService();

        while (true) {
            System.out.println("\n=========================================");
            System.out.println("       SMART BLOOD DONOR FINDER          ");
            System.out.println("=========================================");
            System.out.println("1. Donor Register");
            System.out.println("2. Patient Search & Smart Filter");
            System.out.println("3. Emergency Request & Match Alert");
            System.out.println("4. Auto-Eligibility Verification (By Name)");
            System.out.println("5. Record Completed Donation (Reset to 0 Days)");
            System.out.println("6. View All Donors (Privacy Protected)");
            System.out.println("7. Save & Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 7.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter Donor Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Area (e.g., Mirpur, Dhanmondi): ");
                        String area = sc.nextLine();
                        System.out.print("Enter Phone Number: ");
                        String phone = sc.nextLine();
                        System.out.print("Enter Age (18-60): ");
                        int age = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Blood Group (A+, A-, B+, B-, O+, O-, AB+, AB-): ");
                        String bg = sc.nextLine();
                        System.out.print("Days since last donation (enter 100 if never donated): ");
                        int days = sc.nextInt();
                        sc.nextLine();

                        manager.registerDonor(name, area, phone, age, bg, days);
                    } catch (InvalidAgeException | InvalidBloodGroupException | DonorNotEligibleException | IllegalArgumentException e) {
                        System.out.println("Registration Error: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid number input! Please try again.");
                        sc.nextLine();
                    }
                    break;

                case 2:
                    try {
                        System.out.print("Enter Required Blood Group: ");
                        String reqBg = sc.nextLine();
                        System.out.print("Search by Area too? (yes/no): ");
                        String filterArea = sc.nextLine().trim();

                        System.out.print("Donation Type (1 for Whole Blood [90d], 2 for Platelet [14d]): ");
                        int type = sc.nextInt();
                        sc.nextLine();
                        DonationProcess process = (type == 2) ? new Platelet() : new WholeBlood();

                        ArrayList<Donor> results;
                        if (filterArea.equalsIgnoreCase("yes")) {
                            System.out.print("Enter Area: ");
                            String area = sc.nextLine();
                            results = manager.searchDonor(reqBg, area, process);
                        } else {
                            results = manager.searchDonor(reqBg, process);
                        }

                        if (results.isEmpty()) {
                            System.out.println("No eligible donors found matching your criteria.");
                        } else {
                            System.out.println("\n--- Matched Eligible Donors ---");
                            for (Donor d : results) {
                                System.out.println("Name: " + d.getName() + " | BG: " + d.getBloodGroup()
                                        + " | Area: " + d.getArea() + " | Last Donated: " + d.getLastDonationDate() + " days ago");
                            }
                        }
                    } catch (InvalidBloodGroupException e) {
                        System.out.println("Search Error: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input! Please enter 1 or 2.");
                        sc.nextLine();
                    }
                    break;

                case 3:
                    try {
                        System.out.print("Enter Patient Name: ");
                        String pName = sc.nextLine();
                        System.out.print("Enter Patient Area: ");
                        String pArea = sc.nextLine();
                        System.out.print("Enter Required Blood Group: ");
                        String reqBg = sc.nextLine();
                        System.out.print("Donation Type (1 for Whole Blood, 2 for Platelet): ");
                        int type = sc.nextInt();
                        sc.nextLine();

                        DonationProcess process = (type == 2) ? new Platelet() : new WholeBlood();
                        String typeName = (type == 2) ? "Platelet" : "Whole Blood";
                        Recipient recipient = new Recipient(pName.trim(), pArea.trim(), reqBg.trim());

                        ArrayList<Donor> results = manager.searchDonor(reqBg, pArea, process);
                        if (results.isEmpty()) {
                            results = manager.searchDonor(reqBg, process);
                        }

                        if (results.isEmpty()) {
                            System.out.println("No eligible donor available right now for emergency alert.");
                        } else {
                            for (Donor d : results) {
                                alertService.triggerEmergencyAlert(d, recipient, typeName);
                            }
                        }
                    } catch (InvalidBloodGroupException e) {
                        System.out.println("Alert Error: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input!");
                        sc.nextLine();
                    }
                    break;

                case 4:
                    try {
                        System.out.print("Enter Donor Name to Verify: ");
                        String dName = sc.nextLine();
                        System.out.print("Check for (1 for Whole Blood [90d], 2 for Platelet [14d]): ");
                        int type = sc.nextInt();
                        sc.nextLine();
                        DonationProcess process = (type == 2) ? new Platelet() : new WholeBlood();

                        manager.checkSingleDonorEligibility(dName, process);
                    } catch (DonorNotEligibleException e) {
                        System.out.println("Verification Failed: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input!");
                        sc.nextLine();
                    }
                    break;

                case 5:
                    System.out.print("Enter Donor Name who just donated blood: ");
                    String donatedName = sc.nextLine();
                    manager.recordCompletedDonation(donatedName);
                    break;

                case 6:
                    manager.viewAllDonors();
                    break;

                case 7:
                    manager.saveToFile();
                    System.out.println("All records saved to donors.txt. Exiting...");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid option! Please choose between 1 and 7.");
            }
        }
    }
}
