import javax.swing.JOptionPane;

public class AlertService implements Notifiable {
    @Override
    public void triggerEmergencyAlert(Donor donor, Recipient recipient, String donationType) {
        String alertMsg = "=========================================\n" +
                "       EMERGENCY MATCH ALERT!            \n" +
                "=========================================\n" +
                "Patient Name   : " + recipient.getName() + "\n" +
                "Patient Area   : " + recipient.getArea() + "\n" +
                "Needed Blood   : " + recipient.getRequiredBloodGroup() + " (" + donationType + ")\n" +
                "Matched Donor  : " + donor.getName() + " (" + donor.getBloodGroup() + ")\n" +
                "Donor Area     : " + donor.getArea() + "\n" +
                "Unlocked Phone : " + donor.getPhone() + "\n" +
                "Status         : Instant Alert Sent to Donor!\n" +
                "=========================================";

        JOptionPane.showMessageDialog(null, alertMsg, "Emergency Match Alert!", JOptionPane.WARNING_MESSAGE);
    }
}
