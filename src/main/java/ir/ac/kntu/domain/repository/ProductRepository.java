package ir.ac.kntu.domain.repository;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;

import java.util.List;
import java.util.Map;

public interface ProductRepository {
    boolean usernameExistOrBlocked(String username) throws Exception;

    List<Product> allProducts() throws Exception;

    List<Product> allSellerProducts(int sellerId) throws Exception;

    int getCountProductInUserCart(int userId, int productId) throws Exception;

    int getProductStock(int productId) throws Exception;

    Product getProductById(int productId) throws Exception;

    List<Product> allProductsInUserCart(int userId) throws Exception;

    Map<Product, Integer> mapProductsInUserCartWithCount(int userId) throws Exception;

    void deleteProductFromUserCart(int productId, int userId) throws Exception;

    void addToUserCart(int productId, int userId) throws Exception;

    void clearUserCart(int userId) throws Exception;

    void changeProductCountInUserCart(int productId, int userId, int count) throws Exception;

    Address getProductAddressById(int productId) throws Exception;

    void changeProductPrice(int sellerId, int productId, long price) throws Exception;

    void changeProductQuantity(int sellerId, int productId, int quantity) throws Exception;

    void addProduct(ProductDtoUser product, int sellerId) throws Exception;

    void notifMeWhenProductAvailable(int userId, int productId) throws Exception;

    boolean userSetNotifForProduct(int userId, int productId) throws Exception;

    void removeNotifForProduct(int userId, int productId) throws Exception;
}
