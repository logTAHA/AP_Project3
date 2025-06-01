package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.AddressService;
import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Province;

import java.util.List;

public class AddressController {
    private static final AddressController instance = new AddressController();

    private AddressController() {
    }

    public static AddressController getInstance() {
        return instance;
    }

    private AddressService addressCon = AddressService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    public List<Address> getAllUserAddresses() throws Exception {
        List<Address> addresses;
        try {
            addresses = addressCon.getAllAddressesById(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Error happened, try again later");
        }

        return addresses.stream().filter(a -> !a.isDeleted()).limit(4).toList();
    }

    public List<Province> getAllProvinces() throws Exception {
        return addressCon.getAllProvinces();
    }

    public void addAddress(Address address) throws Exception {
        if (address == null) {
            throw new Exception("Address is empty");
        }

        if (address.getAddressName() != null && address.getAddressName().length() > 15) {
            throw new Exception("Address name is too long");
        }
        if (address.getAddressName() == null || address.getAddressName().isBlank()) {
            address.setAddressName("Untitled");
        }

        if (!isProvinceValid(address.getProvince().getId())) {
            throw new Exception("Invalid province->" + address.getProvince().getName());
        }

        if (address.getExactAddress() == null || address.getExactAddress().length() > 100 || address.getExactAddress().length() < 10) {
            throw new Exception("Exact address is not valid");
        }

        if (address.getPostalCode() == null) {
            throw new Exception("Postal code is needed");
        }

        if (address.getPostalCode().length() < 6 || address.getPostalCode().length() > 15
                || !address.getPostalCode().matches("[0-9]+")) {
            throw new Exception("Invalid postal code, between 6 - 15 digits");
        }

        if (address.getExtraInfo() != null && address.getExtraInfo().length() > 100) {
            throw new Exception("Extra info is too long");
        }

        address.setUserId(currUser.getUserId());

        addressCon.addAddress(address);
    }

    private boolean isProvinceValid(int provinceId) throws Exception {
        return addressCon.isProvinceValid(provinceId);
    }

    public void deleteAddress(int addressId) throws Exception {
        if (!addressExistsOrCanUserDelete(addressId)) {
            throw new Exception("Address is not exists");
        }

        addressCon.deleteAddress(addressId, currUser.getUserId());
    }

    private boolean addressExistsOrCanUserDelete(int addressId) {
        Address address;
        try {
            address = addressCon.getAddressById(addressId);
        } catch (Exception e) {
            return false;
        }

        if (address == null) {
            return false;
        }
        return address.getUserId() == currUser.getUserId();
    }
}
