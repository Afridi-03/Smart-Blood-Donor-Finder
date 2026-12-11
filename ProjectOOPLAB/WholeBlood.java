public class WholeBlood extends DonationProcess {
    @Override
    public boolean checkEligibility(int daysSinceLastDonation) {
        return daysSinceLastDonation >= 90;
    }
}
