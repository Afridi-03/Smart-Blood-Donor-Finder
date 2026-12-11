import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class BloodDonorGUI extends JFrame {
    private DonorManager manager;
    private Notifiable alertService;
    private DefaultTableModel allDonorsTableModel;

    public BloodDonorGUI() {
        manager = new DonorManager();
        alertService = new AlertService();

        setTitle("Smart Blood Donor Finder");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(180, 20, 30));
        JLabel titleLabel = new JLabel("SMART BLOOD DONOR FINDER");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(titleLabel);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));

        tabbedPane.addTab("1. Register Donor", createRegisterPanel());
        tabbedPane.addTab("2. Search & Filter", createSearchPanel());
        tabbedPane.addTab("3. Emergency Alert", createEmergencyPanel());
        tabbedPane.addTab("4. Eligibility & Record", createManagePanel());
        tabbedPane.addTab("5. All Donors (Privacy)", createViewAllPanel());

        JPanel footerPanel = new JPanel();
        JButton saveExitBtn = new JButton("Save & Exit");
        saveExitBtn.setBackground(new Color(40, 120, 60));
        saveExitBtn.setForeground(Color.WHITE);
        saveExitBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveExitBtn.addActionListener(e -> {
            manager.saveToFile();
            JOptionPane.showMessageDialog(this, "All records saved to donors.txt. Exiting...");
            System.exit(0);
        });
        footerPanel.add(saveExitBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        refreshAllDonorsTable();
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JTextField nameField = new JTextField();
        JTextField areaField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField ageField = new JTextField();
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        JComboBox<String> bgBox = new JComboBox<>(groups);
        JTextField daysField = new JTextField("");

        JButton registerBtn = new JButton("Register Donor");
        registerBtn.setBackground(new Color(180, 20, 30));
        registerBtn.setForeground(Color.WHITE);

        panel.add(new JLabel("Donor Name :"));
        panel.add(nameField);
        panel.add(new JLabel("Area :"));
        panel.add(areaField);
        panel.add(new JLabel("Phone Number :"));
        panel.add(phoneField);
        panel.add(new JLabel("Age (18-60) :"));
        panel.add(ageField);
        panel.add(new JLabel("Blood Group :"));
        panel.add(bgBox);
        panel.add(new JLabel("Days Since Last Donation :"));
        panel.add(daysField);
        panel.add(new JLabel(""));
        panel.add(registerBtn);

        registerBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String area = areaField.getText();
                String phone = phoneField.getText();
                int age = Integer.parseInt(ageField.getText().trim());
                String bg = (String) bgBox.getSelectedItem();
                int days = Integer.parseInt(daysField.getText().trim());

                manager.registerDonor(name, area, phone, age, bg, days);
                JOptionPane.showMessageDialog(this, "Donor registered and saved successfully!");

                nameField.setText("");
                areaField.setText("");
                phoneField.setText("");
                ageField.setText("");
                daysField.setText("");
                refreshAllDonorsTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for Age and Days!", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel topControls = new JPanel(new FlowLayout());
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        JComboBox<String> bgBox = new JComboBox<>(groups);
        JTextField areaField = new JTextField(12);
        JCheckBox areaCheck = new JCheckBox("Filter by Area");
        String[] types = {"Whole Blood (90d)", "Platelet (14d)"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JButton searchBtn = new JButton("Search Donors");

        topControls.add(new JLabel("Needed BG:"));
        topControls.add(bgBox);
        topControls.add(areaCheck);
        topControls.add(new JLabel("Area:"));
        topControls.add(areaField);
        topControls.add(typeBox);
        topControls.add(searchBtn);

        String[] cols = {"Name", "Blood Group", "Area", "Last Donated (Days)"};
        DefaultTableModel searchModel = new DefaultTableModel(cols, 0);
        JTable resultTable = new JTable(searchModel);

        searchBtn.addActionListener(e -> {
            try {
                searchModel.setRowCount(0);
                String reqBg = (String) bgBox.getSelectedItem();
                DonationProcess process = (typeBox.getSelectedIndex() == 1) ? new Platelet() : new WholeBlood();

                ArrayList<Donor> results;
                if (areaCheck.isSelected() && !areaField.getText().trim().isEmpty()) {
                    results = manager.searchDonor(reqBg, areaField.getText(), process);
                } else {
                    results = manager.searchDonor(reqBg, process);
                }

                if (results.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No eligible donors found matching your criteria.");
                } else {
                    for (Donor d : results) {
                        searchModel.addRow(new Object[]{d.getName(), d.getBloodGroup(), d.getArea(), d.getLastDonationDate()});
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Search Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(topControls, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        return panel;
    }

        private JPanel createEmergencyPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));

        JTextField pNameField = new JTextField();
        JTextField pAreaField = new JTextField();
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        JComboBox<String> bgBox = new JComboBox<>(groups);
        String[] types = {"Whole Blood", "Platelet"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JButton alertBtn = new JButton("Send Emergency Match Alert");
        alertBtn.setBackground(new Color(200, 30, 30));
        alertBtn.setForeground(Color.WHITE);

        panel.add(new JLabel("Patient Name:"));
        panel.add(pNameField);
        panel.add(new JLabel("Patient Area:"));
        panel.add(pAreaField);
        panel.add(new JLabel("Required Blood Group:"));
        panel.add(bgBox);
        panel.add(new JLabel("Donation Type:"));
        panel.add(typeBox);
        panel.add(new JLabel(""));
        panel.add(alertBtn);

        alertBtn.addActionListener(e -> {
            try {
                String pName = pNameField.getText().trim();
                String pArea = pAreaField.getText().trim();
                String reqBg = (String) bgBox.getSelectedItem();
                String typeName = (String) typeBox.getSelectedItem();
                DonationProcess process = typeName.equals("Platelet") ? new Platelet() : new WholeBlood();

                Recipient recipient = new Recipient(pName, pArea, reqBg);
                ArrayList<Donor> results = manager.searchDonor(reqBg, pArea, process);
                if (results.isEmpty()) {
                    results = manager.searchDonor(reqBg, process);
                }

                if (results.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No eligible donor available right now for emergency alert.");
                } else {
                    for (Donor d : results) {
                        alertService.triggerEmergencyAlert(d, recipient, typeName);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Alert Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createManagePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JPanel verifyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        verifyPanel.setBorder(BorderFactory.createTitledBorder("4. Auto-Eligibility Verification (By Name)"));
        JTextField verifyNameField = new JTextField(15);
        String[] types = {"Whole Blood (90d)", "Platelet (14d)"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JButton checkBtn = new JButton("Check Eligibility");

        verifyPanel.add(new JLabel("Donor Name:"));
        verifyPanel.add(verifyNameField);
        verifyPanel.add(typeBox);
        verifyPanel.add(checkBtn);

        checkBtn.addActionListener(e -> {
            try {
                DonationProcess process = (typeBox.getSelectedIndex() == 1) ? new Platelet() : new WholeBlood();
                String msg = manager.checkSingleDonorEligibilityGUI(verifyNameField.getText(), process);
                JOptionPane.showMessageDialog(this, msg, "Eligibility Status", JOptionPane.INFORMATION_MESSAGE);
            } catch (DonorNotEligibleException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Not Eligible", JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel recordPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        recordPanel.setBorder(BorderFactory.createTitledBorder("5. Record Completed Donation (Reset Timer to 0 Days)"));
        JTextField recordNameField = new JTextField(18);
        JButton recordBtn = new JButton("Record Donation");

        recordPanel.add(new JLabel("Donor Name:"));
        recordPanel.add(recordNameField);
        recordPanel.add(recordBtn);

        recordBtn.addActionListener(e -> {
            String msg = manager.recordCompletedDonationGUI(recordNameField.getText());
            JOptionPane.showMessageDialog(this, msg);
            refreshAllDonorsTable();
        });

        panel.add(verifyPanel);
        panel.add(recordPanel);
        return panel;
    }

    private JPanel createViewAllPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        String[] cols = {"Name", "Blood Group", "Area", "Age", "Last Donated (Days)", "Phone (Protected)"};
        allDonorsTableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(allDonorsTableModel);

        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.addActionListener(e -> refreshAllDonorsTable());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshAllDonorsTable() {
        allDonorsTableModel.setRowCount(0);
        for (Donor d : manager.getAllDonorsList()) {
            String maskedPhone = d.getPhone().length() >= 4
                    ? d.getPhone().substring(0, 3) + "*****" + d.getPhone().substring(d.getPhone().length() - 3)
                    : "Hidden";
            allDonorsTableModel.addRow(new Object[]{
                    d.getName(), d.getBloodGroup(), d.getArea(), d.getAge(), d.getLastDonationDate(), maskedPhone
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BloodDonorGUI().setVisible(true);
        });
    }
}
