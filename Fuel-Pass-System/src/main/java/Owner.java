public class Owner {
    private String fullName;
    private String nic;
    private String phone;

    public Owner(String fullName, String nic, String phone) {
        this.fullName = fullName;
        this.nic = nic;
        this.phone = phone;
    }

    public String getFullName() { return fullName; }
    public String getNic() { return nic; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return String.format("Owner: %s | NIC: %s | Phone: %s", fullName, nic, phone);
    }
}