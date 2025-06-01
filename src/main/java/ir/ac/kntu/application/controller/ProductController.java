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

    private ProductService productCon = ProductService.getInstance();
    private CurrentUser currUser = CurrentUser.getInstance();

    // user
    public List<ProductDtoUser> getAllProductsUser() throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }

        List<Product> products;
        try {
            products = productCon.getAllProducts();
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
                countInUserCart = productCon.getCountProductInUserCart(currUser.getUserId(), p.getId());
            } catch (Exception e) {
                throw new Exception("Error happened, try again later");
            }

            dtoProduct.setProductPartOne(p.getId(), p.getShopName(), p.getSellerUsername(), p.getName());
            dtoProduct.setProductPartTwo(p.getPrice(), Math.min(25, p.getStock()), p.getWeightFactor(), p.getCreateDate());
            dtoProduct.setProductPartThree(p.getTotalPurchased(), p.getCategory(), countInUserCart, p.getDescription());
            dtoProduct.setProductPartFour(p.getUserRate(), p.getAverageRate(), p.getRateCount());

            dtoProducts.add(dtoProduct);
        }
        return dtoProducts;
    }

    private boolean canProductShownToUser(String sellerUsername, boolean available) {
        try {
            return available && !productCon.usernameNotExistOrBlocked(sellerUsername);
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
            products = productCon.getProductsInUserCart(currUser.getUserId());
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
                countInUserCart = productCon.getCountProductInUserCart(currUser.getUserId(), p.getId());
            } catch (Exception e) {
                throw new Exception("Error happened, try again later");
            }

            if (!isProductStockAndUserCartCountValid(p, countInUserCart)) {
                continue; // continue and delete from server
            }

            dtoProduct.setProductPartOne(p.getId(), p.getShopName(), p.getSellerUsername(), p.getName());
            dtoProduct.setProductPartTwo(p.getPrice(), Math.min(25, p.getStock()), p.getWeightFactor(), p.getCreateDate());
            dtoProduct.setProductPartThree(p.getTotalPurchased(), p.getCategory(), countInUserCart, p.getDescription());
            dtoProduct.setProductPartFour(p.getUserRate(), p.getAverageRate(), p.getRateCount());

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

        productCon.deleteFromUserCart(productId, currUser.getUserId());
    }

    public void addToUserCart(int productId) throws Exception {
        if (!"user".equals(currUser.getRole())) {
            throw new Exception("You are not a user");
        }
        if (productCon.getCountProductInUserCart(currUser.getUserId(), productId) > 0) {
            throw new Exception("This product is already exists in your card");
        }
        Product product;
        try {
            product = productCon.getProductById(productId);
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


        productCon.addToUserCart(productId, currUser.getUserId());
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
        if (count > productCon.getProductStock(productId)) {
            throw new Exception("The product is not available in this amount");
        }

        productCon.changeProductCountInUserCart(productId, currUser.getUserId(), count);
    }
}

