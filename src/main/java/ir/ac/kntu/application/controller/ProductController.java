package ir.ac.kntu.application.controller;

import ir.ac.kntu.application.activeusers.CurrentUser;
import ir.ac.kntu.application.service.ProductService;
import ir.ac.kntu.domain.model.Product;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;

import java.util.ArrayList;
import java.util.List;

public class ProductController {
    private static final ProductController instance = new ProductController();

    private ProductController() {}

    public static ProductController getInstance() {
        return instance;
    }

    private ProductService productSer = ProductService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    // user
    public List<ProductDtoUser> getAllProductsUser() throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }

        List<Product> products;
        try {
            products = productSer.getAllProducts();
        } catch (Exception e) {
            throw new Exception(e);
        }

        List<ProductDtoUser> dtoProducts = new ArrayList<>();
        for (Product p : products) {
            if (!canProductShownToUser(p.getSellerUsername(), p.isAvailable())) {
                continue; // if product is not available, or user is blocked(or not exist)
            }
            ProductDtoUser dtoProduct = new ProductDtoUser();
            int countInUserCart;
            try {
                countInUserCart = productSer.getCountProductInUserCart(currUser.getUserId(), p.getId());
            } catch (Exception e) {
                throw new Exception("Error happened, try again later");
            }

            dtoProduct.setProductPartOne(p.getId(), p.getShopName(), p.getSellerUsername(), p.getName());
            dtoProduct.setProductPartTwo(p.getPrice(), Math.min(25, p.getStock()), p.getWeightFactor(), p.getCreateDate());
            dtoProduct.setProductPartThree(p.getTotalPurchased(), p.getCategory(), countInUserCart, p.getDescription());
            dtoProduct.setProductPartFour(p.getUserRate(), p.getAverageRate(), p.getRateCount(), p.getComments());

            dtoProducts.add(dtoProduct);
        }
        return dtoProducts;
    }

    private boolean canProductShownToUser(String sellerUsername, boolean available) {
        try {
            return available && !productSer.usernameNotExistOrBlocked(sellerUsername);
        } catch (Exception e) {
            return false;
        }
    }

    private List<Product> helperGetProductsInUserCart() throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }

        List<Product> products;
        try {
            products = productSer.getProductsInUserCart(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Unable to connect");
        }
        return products;
    }

    public List<ProductDtoUser> getProductsInUserCart() throws Exception {
        List<Product> products = helperGetProductsInUserCart();

        List<ProductDtoUser> dtoProducts = new ArrayList<>();
        for (Product p : products) {
            if (!canProductShownToUser(p.getSellerUsername(), p.isAvailable())) {
                deleteFromUserCart(p.getId());
                continue;
            } // if product is not available, or user is blocked(or not exist) product ignored and delete from user cart

            ProductDtoUser dtoProduct = new ProductDtoUser();
            int countInUserCart;
            try {
                countInUserCart = productSer.getCountProductInUserCart(currUser.getUserId(), p.getId());
            } catch (Exception e) {
                throw new Exception("Error happened, try again later");
            }

            if (!isProductStockAndUserCartCountValid(p, countInUserCart)) {
                continue; // continue and delete from server
            }

            dtoProduct.setProductPartOne(p.getId(), p.getShopName(), p.getSellerUsername(), p.getName());
            dtoProduct.setProductPartTwo(p.getPrice(), Math.min(25, p.getStock()), p.getWeightFactor(), p.getCreateDate());
            dtoProduct.setProductPartThree(p.getTotalPurchased(), p.getCategory(), countInUserCart, p.getDescription());
            dtoProduct.setProductPartFour(p.getUserRate(), p.getAverageRate(), p.getRateCount(), p.getComments());

            dtoProducts.add(dtoProduct);
        }
        return dtoProducts;
    }

    private boolean isProductStockAndUserCartCountValid(Product product, int countInUserCart) throws Exception {
        // if it becomes false, we will delete it from server
        if (product.isOutOfStock()) {
            deleteFromUserCart(product.getId());
            return false;
        }
        if (product.getStock() < countInUserCart || countInUserCart > 10 || countInUserCart <= 0) {
            deleteFromUserCart(product.getId());
            return false;
        }
        return true;
    }

    public void deleteFromUserCart(int productId) throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }

        productSer.deleteFromUserCart(productId, currUser.getUserId());
    }

    public void addToUserCart(int productId) throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }
        if (productSer.getCountProductInUserCart(currUser.getUserId(), productId) > 0) {
            throw new Exception("This product is already exists in your card");
        }
        Product product;
        try {
            product = productSer.getProductById(productId);
        } catch (Exception e) {
            throw new Exception("Product is not exist");
        }
        if (product == null) {
            throw new Exception("Product is not exist");
        }
        if (!canProductShownToUser(product.getSellerUsername(), product.isAvailable())) {
            throw new Exception("Product can't add to your cart");
        }
        if (product.getStock() <= 0) {
            throw new Exception("This product is out of stock");
        }


        productSer.addToUserCart(productId, currUser.getUserId());
    }

    public void changeProductCountInUserCart(int productId, int count) throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }
        if (count < 0) {
            throw new Exception("Final count must be positive");
        }
        if (count == 0) {
            deleteFromUserCart(productId);
        }
        if (count > 10) {
            throw new Exception("Final count must be less than 10");
        }
        if (count > productSer.getProductStock(productId)) {
            throw new Exception("The product is not available in this amount");
        }

        productSer.changeProductCountInUserCart(productId, currUser.getUserId(), count);
    }

    // seller
    public List<ProductDtoUser> getAllSellerProducts() throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller");
        }

        List<Product> products;
        try {
            products = productSer.getAllSellerProducts(currUser.getUserId());
        } catch (Exception e) {
            throw new Exception(e);
        }

        List<ProductDtoUser> dtoProducts = new ArrayList<>();
        for (Product p : products) {
            if (!p.isAvailable()) {
                continue;
            }
            ProductDtoUser dtoProduct = new ProductDtoUser();

            dtoProduct.setProductPartOne(p.getId(), p.getShopName(), p.getSellerUsername(), p.getName());
            dtoProduct.setProductPartTwo(p.getPrice(), p.getStock(), p.getWeightFactor(), p.getCreateDate());
            dtoProduct.setProductPartThree(p.getTotalPurchased(), p.getCategory(), 0, p.getDescription());
            dtoProduct.setProductPartFour(p.getUserRate(), p.getAverageRate(), p.getRateCount(), p.getComments());

            dtoProducts.add(dtoProduct);
        }
        return dtoProducts;
    }

    public void changeProductPrice(int productId, long price) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller");
        }
        if (price < 0) {
            throw new Exception("Price must be positive");
        }

        productSer.changeProductPrice(currUser.getUserId(), productId, price);
    }

    public void changeProductQuantity(int productId, int quantity) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller");
        }
        if (quantity < 0) {
            throw new Exception("Price must be positive");
        }

        productSer.changeProductQuantity(currUser.getUserId(), productId, quantity);
    }

    public void addProduct(ProductDtoUser product) throws Exception {
        if (!"seller".equals(currUser.getRole())) {
            throw new Exception("You are not a seller");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new Exception("Product name can't be empty");
        }
        if (product.getDescription() == null || product.getDescription().isBlank()) {
            throw new Exception("Product description can't be empty");
        }
        if (product.getPrice() < 0) {
            throw new Exception("Product price must be positive");
        }
        if (product.getStock() < 0) {
            throw new Exception("Product stock must be positive or zero");
        }
        product.setSellerUsername(currUser.getUsername());
        try {
            productSer.addProduct(product, currUser.getUserId());
        } catch (Exception e) {
            throw new Exception("Unable to add product");
        }
    }

    public void notifMeWhenProductAvailable(int productId) throws Exception {
        try {
            productSer.notifMeWhenProductAvailable(currUser.getUserId(), productId);
        } catch (Exception e) {
            throw new Exception("Unable to notif right now");
        }
    }

    public boolean userSetNotifForProduct(int productId) throws Exception {
        try {
            return productSer.userSetNotifForProduct(currUser.getUserId(), productId);
        } catch (Exception e) {
            throw new Exception("Unable to check status");
        }
    }

    public void removeNotifForProduct(int productId) throws Exception {
        try {
            productSer.removeNotifForProduct(currUser.getUserId(), productId);
        } catch (Exception e) {
            throw new Exception("Unable to delete notif alert");
        }
    }
}

