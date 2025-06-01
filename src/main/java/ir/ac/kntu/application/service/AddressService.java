package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Province;
import ir.ac.kntu.domain.repository.AddressRepository;
import ir.ac.kntu.infrastructure.database.DbAddressRepository;

import java.util.List;

public class AddressService {
    private static final AddressService instance = new AddressService();

    private AddressService() {
    }

    public static AddressService getInstance() {
        return instance;
    }

    private final AddressRepository adrRep = DbAddressRepository.getInstance();

    public List<Address> getAllAddressesById(int userId) throws Exception {
        return adrRep.getAllAddressesByUserId(userId);
    }

    public Address getAddressById(int addressId) throws Exception {
        return adrRep.getAddressById(addressId);
    }

    public List<Province> getAllProvinces() throws Exception {
        return adrRep.getAllProvinces();
    }

    public boolean isProvinceValid(int provinceId) throws Exception {
        return adrRep.isProvinceValid(provinceId);
    }

    public void addAddress(Address address) throws Exception {
        adrRep.addAddress(address);
    }

    public void deleteAddress(int addressId, int userId) throws Exception {
        adrRep.deleteAddress(addressId, userId);
    }

    public boolean isAddressValid(int addressId) throws Exception {
        return adrRep.isAddressValid(addressId);
    }
}