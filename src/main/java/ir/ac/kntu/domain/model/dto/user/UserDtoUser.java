package ir.ac.kntu.domain.model.dto.user;

public class UserDtoUser {
    private String username;
    private String email;
    private String number;
    private String name;
    private String role;
    private double balance;
    private boolean isBlock;
    private boolean isVerified;
    private String nationalCode;
    private String shopName;
    private String shopSerial;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean isBlock() {
        return isBlock;
    }

    public void setBlock(boolean block) {
        isBlock = block;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public String getNationalCode() {
        return nationalCode;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getShopSerial() {
        return shopSerial;
    }

    public void setShopSerial(String shopSerial) {
        this.shopSerial = shopSerial;
    }

    @Override
    public String toString() {
        return "userDtoUser{" +
                "username: " + username + '\n' +
                "email: " + email + '\n' +
                "number: " + number + '\n' +
                "name: " + name + '\n' +
                "role: " + role + '\n' +
                "balance: " + balance + '\n' +
                "isBlock: " + isBlock + '\n' +
                '}';
    }
}
