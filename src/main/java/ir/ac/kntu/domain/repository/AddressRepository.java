package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Province;

import java.util.List;

public interface AddressRepository {
    List<Address> getAllAddressesByUserId(int userId) throws Exception;

    Address getAddressById(int addressId) throws Exception;

    List<Province> getAllProvinces() throws Exception;

    Province getProvinceById(int provinceId) throws Exception;

    boolean isProvinceValid(int provinceId) throws Exception;

    void addAddress(Address address) throws Exception;

    void deleteAddress(int addressId, int userId) throws Exception;

    boolean isAddressValid(int addressId) throws Exception;
}
