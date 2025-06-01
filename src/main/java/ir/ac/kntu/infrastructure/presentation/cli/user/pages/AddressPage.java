package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.AddressController;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Province;
import ir.ac.kntu.domain.model.dto.user.UserDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.util.List;
import java.util.Scanner;

public class AddressPage {
    private List<Address> addresses;
    private List<Province> provinces;
    private AddressController adrCon = AddressController.getInstance();
    private Scanner scanner;

    public AddressPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run(UserDtoUser user) {
        updateProvinces();

        while (true) {
            clearHeader(user);
            updateAddresses();
            if (addresses == null) {
                Print.print("error to connecting to server", Print.YELLOW);
                waitForKeySafely();
                return;
            }

            printAddresses();
            boolean canAddAddress = addresses.size() < 4;

            printOptions(canAddAddress);

            String input = prompt("Enter an option: ", Print.GRAY);

            if (handleQuit(input)) {
                return;
            }

            if (handleAddAddress(input, canAddAddress)) {
                continue;
            }

            if (!handleDeleteAddress(input)) {
                continue;
            }

            waitForKeySafely();
        }
    }

    private void clearHeader(UserDtoUser user) {
        try {
            Print.clearUserHeader(user.getUsername(), user.getBalance(), user.getRole());
        } catch (Exception e) {
            // ignored
        }
    }

    private void printOptions(boolean canAddAddress) {
        if (!addresses.isEmpty()) {
            Print.print("Select an address by id to delete it", Print.WHITE);
        }
        if (canAddAddress) {
            Print.print("Press 'a' to add a new address", Print.WHITE);
        }
        Print.print("Press 'q' to go back", Print.WHITE);
    }

    private boolean handleQuit(String input) {
        return "q".equals(input);
    }

    private boolean handleAddAddress(String input, boolean canAddAddress) {
        if ("a".equals(input) && canAddAddress) {
            addNewAddress();
            waitForKeySafely();
            return true;
        }
        return false;
    }

    private boolean handleDeleteAddress(String input) {
        int select;
        try {
            select = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Print.print("Invalid input", Print.RED);
            waitForKeySafely();
            return false;
        }

        if (select < 1 || select > addresses.size()) {
            Print.print("Invalid input", Print.RED);
            waitForKeySafely();
            return false;
        }

        try {
            adrCon.deleteAddress(addresses.get(select - 1).getId());
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            waitForKeySafely();
            return false;
        }

        Print.print("Address \"" + select + "\" deleted successfully", Print.GREEN);
        return true;
    }

    private void waitForKeySafely() {
        try {
            Print.waitForKey();
        } catch (Exception e) {
            // ignored
        }
    }



    public int runSelectAddress() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
        updateAddresses();
        if (addresses == null) {
            Print.print("error to connecting to server", Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return -1;
        }
        printAddresses();

        if (addresses == null || addresses.isEmpty()) {
            return -1;
        }

        Print.print("Press 'q' to go back", Print.RED);
        Print.printNoEnter("Enter an option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();

        if ("q".equals(input)) {
            return -1;
        }

        int select = -1;
        try {
            select = Integer.parseInt(input);
        } catch (Exception ignored) {}
        if (select < 1 || select > addresses.size()) {
            printInvalidInput();
            return -1;
        }

        return addresses.get(select - 1).getId();
    }

    private void printInvalidInput() {
        Print.print("Invalid input", Print.RED);
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }

    private void printAddresses() {
        if (addresses == null || addresses.isEmpty()) {
            Print.print("No address found", Print.YELLOW);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
            return;
        }
        for (int i = 0; i < addresses.size(); i++) {
            Address address = addresses.get(i);
            Print.print("\n--id: " + (i + 1) + "--------------------------------------------", Print.GRAY);
            Print.print("Name: " + address.getAddressName(), Print.CYAN);
            Print.print("Province: " + address.getProvince().getName(), Print.CYAN);
            Print.print("Exact Address: " + address.getExactAddress(), Print.CYAN);
            Print.print("Postal Code: " + address.getPostalCode(), Print.CYAN);
            if (address.getExtraInfo() != null) {
                Print.print("ExtraInfo: " + address.getExtraInfo(), Print.CYAN);
            }
        }
        Print.print("\n-------------------------------------------------", Print.WHITE);
    }

    private void updateAddresses() {
        try {
            addresses = adrCon.getAllUserAddresses();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void updateProvinces() {
        try {
            provinces = adrCon.getAllProvinces();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private void addNewAddress() {
        try {
            Print.clear();
        } catch (Exception ignored) {}

        String addressName = prompt("Enter address name: ", Print.WHITE);
        Province province = selectProvince();
        if (province == null) {
            return;
        }

        String exactAddress = getExactAddress();
        if (exactAddress == null) {
            return;
        }

        String postalCode = getPostalCode();
        if (postalCode == null) {
            return;
        }

        String extraInfo = getExtraInfo();
        if (extraInfo == null) {
            return;
        }
        Address address = new Address();
        address.setAddressName(addressName);
        address.setProvince(province);
        sendAddressToServer(getAddressObject(address,exactAddress,postalCode,extraInfo));

        Print.print("\nAddress added successfully", Print.GREEN);
    }

    private Address getAddressObject(Address adr, String exactAddress, String postalCode, String extraInfo) {
        Address address = new Address();
        address.setAddressName(adr.getAddressName());
        address.setProvince(adr.getProvince());
        address.setExactAddress(exactAddress);
        address.setPostalCode(postalCode);
        address.setExtraInfo(extraInfo);
        return address;
    }

    private void sendAddressToServer(Address address) {
        try {
            adrCon.addAddress(address);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
        }
    }

    private Province selectProvince() {
        System.out.print("\n");
        for (int i = 0; i < provinces.size(); i++) {
            Print.printNoEnter(i + 1 + ": " + provinces.get(i).getName() + "  ", Print.lightPURPLE);
            if (i % 4 == 3) {
                System.out.print("\n");
            }
        }

        String input = prompt("\nEnter province id: ", Print.WHITE);
        int provinceId;
        try {
            provinceId = Integer.parseInt(input);
        } catch (Exception e) {
            Print.print("Invalid input", Print.RED);
            return null;
        }

        if (provinceId < 1 || provinceId > provinces.size()) {
            Print.print("Invalid province id", Print.RED);
            return null;
        }

        return provinces.get(provinceId - 1);
    }

    private String getExactAddress() {
        String address = prompt("Enter exact address: ", Print.WHITE);
        if (address.isBlank() || address.length() < 10) {
            Print.print("Invalid exact address, at least 10 character", Print.RED);
            return null;
        }
        return address;
    }

    private String getPostalCode() {
        String postalCode = prompt("Enter postal code: ", Print.WHITE);
        if (postalCode.length() < 6 || postalCode.length() > 15 || !postalCode.matches("[0-9]+")) {
            Print.print("Invalid postal code, between 6 - 15 digits", Print.RED);
            return null;
        }
        return postalCode;
    }

    private String getExtraInfo() {
        String extra = prompt("Enter extra info (optional): ", Print.WHITE);
        if (extra.length() > 100) {
            Print.print("extra info is so long", Print.RED);
            return null;
        }
        return extra;
    }

    private String prompt(String text, String color) {
        Print.printNoEnter(text, color);
        return scanner.nextLine().trim();
    }
}
