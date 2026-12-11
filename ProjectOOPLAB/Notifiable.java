public interface Notifiable {
    void triggerEmergencyAlert(Donor donor, Recipient recipient, String donationType);
}
