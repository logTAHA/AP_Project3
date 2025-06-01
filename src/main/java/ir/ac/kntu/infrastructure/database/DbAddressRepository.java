package ir.ac.kntu.infrastructure.database;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Province;
import ir.ac.kntu.domain.repository.AddressRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbAddressRepository implements AddressRepository {
    private static final DbAddressRepository instance = new DbAddressRepository();

    private DbAddressRepository() {
    }

    public static DbAddressRepository getInstance() {
        return instance;
    }

    @Override
    public List<Address> getAllAddressesByUserId(int userId) throws Exception {
        String query = "SELECT * FROM address " +
                "INNER JOIN provinces ON provinces.id = province_id " +
                "WHERE address.user_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, userId);
            List<Address> addresses = new ArrayList<>();

            try (ResultSet resultSet = prs.executeQuery()) {
                while (resultSet.next()) {
                    Address address = getAddressByResult(resultSet);
                    addresses.add(address);
                }
            }
            return addresses;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Address getAddressById(int addressId) throws Exception {
        String query = "SELECT * FROM address " +
                "INNER JOIN provinces ON address.province_id = provinces.id " +
                "WHERE address.id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, addressId);
            Address address;
            try (ResultSet resultSet = prs.executeQuery()) {
                if (!resultSet.next()) {
                    throw new Exception("Address not found, invalid id");
                }
                address = getAddressByResult(resultSet);
            }
            return address;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public Address getAddressById(Connection conn,int addressId) throws Exception {
        String query = "SELECT * FROM address " +
                "INNER JOIN provinces ON address.province_id = provinces.id " +
                "WHERE address.id = ?";
        try (
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, addressId);
            Address address;
            try (ResultSet resultSet = prs.executeQuery()) {
                if (!resultSet.next()) {
                    throw new Exception("Address not found, invalid id");
                }
                address = getAddressByResult(resultSet);
            }
            return address;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    Address getAddressByResult(ResultSet resultSet) throws SQLException {
        Address address = new Address();
        address.setId(resultSet.getInt("address.id"));
        address.setUserId(resultSet.getInt("address.user_id"));
        address.setAddressName(resultSet.getString("address.address_name"));

        Province province = new Province();
        province.setId(resultSet.getInt("provinces.id"));
        province.setName(resultSet.getString("provinces.name"));
        province.setLatitude(resultSet.getDouble("provinces.latitude"));
        province.setLongitude(resultSet.getDouble("provinces.longitude"));
        province.setCreatedAt(resultSet.getTimestamp("provinces.created_at"));

        address.setProvince(province);
        address.setExactAddress(resultSet.getString("address.exact_address"));
        address.setPostalCode(resultSet.getString("address.postal_code"));
        address.setExtraInfo(resultSet.getString("address.extra_info"));
        address.setDeleted(resultSet.getBoolean("address.is_deleted"));
        address.setCreatedAt(resultSet.getTimestamp("address.created_at"));

        return address;
    }

    @Override
    public List<Province> getAllProvinces() throws Exception {
        String query = "SELECT * FROM provinces";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            try (ResultSet resultSet = prs.executeQuery()) {
                List<Province> provinces = new ArrayList<>();
                while (resultSet.next()) {
                    Province province = new Province();
                    province.setId(resultSet.getInt("id"));
                    province.setName(resultSet.getString("name"));
                    province.setLatitude(resultSet.getDouble("latitude"));
                    province.setLongitude(resultSet.getDouble("longitude"));
                    province.setCreatedAt(resultSet.getTimestamp("created_at"));
                    provinces.add(province);
                }
                return provinces;
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Province getProvinceById(int provinceId) throws Exception {
        String query = "SELECT * FROM provinces WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, provinceId);
            try (ResultSet resultSet = prs.executeQuery()) {
                if (resultSet.next()) {
                    Province province = new Province();
                    province.setId(resultSet.getInt("id"));
                    province.setName(resultSet.getString("name"));
                    province.setLatitude(resultSet.getDouble("latitude"));
                    province.setLongitude(resultSet.getDouble("longitude"));
                    province.setCreatedAt(resultSet.getTimestamp("created_at"));
                    return province;
                } else {
                    throw new Exception("Province not found");
                }
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean isProvinceValid(int provinceId) throws Exception {
        String query = "SELECT 1 FROM provinces WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, provinceId);
            try (ResultSet resultSet = prs.executeQuery()){
                return resultSet.next();
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void addAddress(Address address) throws Exception {
        String query = "INSERT INTO address (user_id, address_name, province_id, exact_address, postal_code, extra_info) VALUES (?, ?, ?, ?, ?, ?)";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, address.getUserId());
            prs.setString(2, address.getAddressName());
            prs.setInt(3, address.getProvince().getId());
            prs.setString(4, address.getExactAddress());
            prs.setString(5, address.getPostalCode());
            prs.setString(6, address.getExtraInfo());
            prs.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void deleteAddress(int addressId, int userId) throws Exception {
        String query = "UPDATE address SET is_deleted = 1 WHERE id = ? AND user_id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, addressId);
            prs.setInt(2, userId);
            prs.executeUpdate();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public boolean isAddressValid(int addressId) throws Exception {
        String query = "SELECT * FROM address WHERE id = ?";
        try (
                Connection conn = DbConnect.getConnection();
                PreparedStatement prs = conn.prepareStatement(query)
        ) {
            prs.setInt(1, addressId);
            try (ResultSet resultSet = prs.executeQuery()) {
                if (!resultSet.next()) {
                    return false;
                }
                return !resultSet.getBoolean("is_deleted"); // Check if the address is deleted
            }
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
