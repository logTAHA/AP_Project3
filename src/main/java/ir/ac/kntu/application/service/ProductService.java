package ir.ac.kntu.application.service;

import ir.ac.kntu.domain.model.Address;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.domain.repository.ProductRepository;
import ir.ac.kntu.infrastructure.database.DbProductRepository;

import java.util.List;
import java.util.Map;

public class ProductService {
    private static final ProductService instance = new ProductService();

    private ProductService() {
    }

    public static ProductService getInstance() {
        return instance;
    }

    private final ProductRepository prdRep = DbProductRepository.getInstance();

    public boolean usernameNotExistOrBlocked(String username) throws Exception {
        return prdRep.usernameExistOrBlocked(username);
    }

    public List<Product> getAllProducts() throws Exception {
        return prdRep.allProducts();
    }

    public List<Product> getAllSellerProducts(int sellerId) throws Exception {
        return prdRep.allSellerProducts(sellerId);
    }

    public List<Product> getProductsInUserCart(int userId) throws Exception {
        return prdRep.allProductsInUserCart(userId);
    }

    public Map<Product, Integer> getMapProductsInUserCartWithCount(int userId) throws Exception {
        return prdRep.mapProductsInUserCartWithCount(userId);
    }

    public int getProductStock(int productId) throws Exception {
        return prdRep.getProductStock(productId);
    }

    public Product getProductById(int productId) throws Exception {
        return prdRep.getProductById(productId);
    }

    public int getCountProductInUserCart(int userId, int productId) throws Exception {
        return prdRep.getCountProductInUserCart(userId, productId);
    }

    public void deleteFromUserCart(int productId, int userId) throws Exception {
        prdRep.deleteProductFromUserCart(productId, userId);
    }

    public void addToUserCart(int productId, int userId) throws Exception {
        prdRep.addToUserCart(productId, userId);
    }

    public void clearUserCart(int userId) throws Exception {
        prdRep.clearUserCart(userId);
    }

    public void changeProductCountInUserCart(int productId, int userId, int count) throws Exception {
        prdRep.changeProductCountInUserCart(productId, userId, count);
    }

    public Address getProductAddressById(int productId) throws Exception {
        return prdRep.getProductAddressById(productId);
    }

    public void changeProductPrice(int sellerId, int productId, long price) throws Exception {
        prdRep.changeProductPrice(sellerId, productId, price);
    }

    public void changeProductQuantity(int sellerId, int productId, int quantity) throws Exception {
        prdRep.changeProductQuantity(sellerId, productId, quantity);
    }

    public void addProduct(ProductDtoUser product, int sellerId) throws Exception {
        prdRep.addProduct(product, sellerId);
    }

    public void notifMeWhenProductAvailable(int userId, int productId) throws Exception {
        prdRep.notifMeWhenProductAvailable(userId, productId);
    }

    public boolean userSetNotifForProduct(int userId, int productId) throws Exception {
        return prdRep.userSetNotifForProduct(userId, productId);
    }

    public void removeNotifForProduct(int userId, int productId) throws Exception {
        prdRep.removeNotifForProduct(userId, productId);
    }
}
