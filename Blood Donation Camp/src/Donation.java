import java.time.LocalDate;

/**
 * One blood donation event: which donor gave blood, at which camp, and when.
 */
public class Donation {

    private int id;
    private String donorName;
    private String donorPhone;
    private String bloodGroupCode;
    private String campName;
    private LocalDate date;

    public Donation(int id, String donorName, String donorPhone,
                    String bloodGroupCode, String campName, LocalDate date) {
        this.id = id;
        this.donorName = donorName;
        this.donorPhone = donorPhone;
        this.bloodGroupCode = bloodGroupCode;
        this.campName = campName;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorPhone() {
        return donorPhone;
    }

    public void setDonorPhone(String donorPhone) {
        this.donorPhone = donorPhone;
    }

    public String getBloodGroupCode() {
        return bloodGroupCode;
    }

    public void setBloodGroupCode(String bloodGroupCode) {
        this.bloodGroupCode = bloodGroupCode;
    }

    public String getCampName() {
        return campName;
    }

    public void setCampName(String campName) {
        this.campName = campName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
