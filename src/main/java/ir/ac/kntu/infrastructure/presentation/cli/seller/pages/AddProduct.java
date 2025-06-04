package ir.ac.kntu.infrastructure.presentation.cli.seller.pages;

import ir.ac.kntu.application.controller.CategoryController;
import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class AddProduct {
    private CategoryController categoryCon = CategoryController.getInstance();
    private ProductController prodCon = ProductController.getInstance();
    private AddressPage addressPage;
    private Scanner scanner;
    private List<Category> categories;

    public AddProduct(Scanner scanner) {
        this.scanner = scanner;
        categories = new ArrayList<>();
        addressPage = new AddressPage(scanner);
    }

    public void run() {
        clear();
        ProductDtoUser product = new ProductDtoUser();

        if (!collectProductBasicInfo(product)) {
            waitForKey();
            return;
        }

        if (!collectProductMetaInfo(product)) {
            waitForKey();
            return;
        }

        try {
            prodCon.addProduct(product);
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            waitForKey();
        }
    }

    private boolean collectProductBasicInfo(ProductDtoUser product) {
        product.setName(prompt("Enter product name: "));
        product.setDescription(prompt("Enter product description: "));

        long price = parseLong(prompt("Enter product price: "));
        if (price <= 0) {
            return false;
        }
        product.setPrice(price);

        int stock = parseInt(prompt("Enter stock: "));
        if (stock < 0) {
            return false;
        }
        product.setStock(stock);

        return true;
    }

    private boolean collectProductMetaInfo(ProductDtoUser product) {
        int addressId = addressPage.runSelectAddress();
        clear();
        if (addressId < 0) {
            Print.print("No address selected", Print.RED);
            return false;
        }
        product.setAddressId(addressId);

        Category category = getCategory();
        if (category == null) {
            return false;
        }

        JSONObject prodDetail = getCategoryDetail(category.getDetail(), category.getName());
        if (prodDetail == null) {
            return false;
        }

        category.setDetail(prodDetail);
        product.setCategory(category);

        return true;
    }

    private String prompt(String prompt) {
        Print.printNoEnter(prompt, Print.WHITE);
        return scanner.nextLine().trim();
    }

    private long parseLong(String input) {
        try {
            long value = Long.parseLong(input);
            if (value <= 0) {
                Print.print("Number must be positive", Print.RED);
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            Print.print("Invalid price", Print.RED);
            return -1L;
        }
    }

    private Category getCategory() {
        updateCategories();
        Set<Integer> visited = new HashSet<>();
        System.out.print("\n");
        if (categories.isEmpty()) {
            Print.print("No categories available, try again later", Print.RED);
            return null;
        }
        printCategories(null, 0, visited);

        Print.printNoEnter("\nSelect Category: ", Print.WHITE);
        String input = scanner.nextLine().trim();
        if (input.isBlank()) {
            Print.print("No category selected", Print.RED);
            return null;
        }
        int categoryId = parseInt(input);
        if (categoryId < 0) {
            Print.print("Invalid input", Print.RED);
            return null;
        }
        if (!visited.contains(categoryId)) {
            Print.print("Category does not exist", Print.RED);
            return null;
        }

        return categories.stream().filter(c -> c.getId() == categoryId).findFirst().orElse(null);
    }

    private void printCategories(Integer parentId, int level, Set<Integer> visited) {
        for (Category c : categories) {
            if ((parentId == null || c.getParentId() == parentId)) {
                // detecting infinity loop
                if (visited.contains(c.getId())) {
                    continue;
                }

                for (int i = 0; i < level; i++) {
                    System.out.print("\t");
                }
                Print.print(c.getId() + ") " + c.getName(), Print.CYAN);

                visited.add(c.getId());
                printCategories(c.getId(), level + 1, visited);
                // don't need to "visited.remove(...)" : any category print once
            }
        }
    }

    private JSONObject getCategoryDetail(JSONObject catDetail, String name) {
        if (catDetail == null || catDetail.isEmpty()) {
            return null;
        }
        JSONObject prodDetail = new JSONObject();

        Print.print("\nCategory " + name + ":", Print.lightPURPLE);

        for (String key : catDetail.keySet()) {
            Object value = catDetail.get(key);
            if (value instanceof JSONArray arr) {
                printDetailKey(key, arr);
                String input = scanner.nextLine().trim();
                int choice = parseInt(input);
                if (input.isBlank() || choice < 0) {
                    Print.print("Invalid choice", Print.RED);
                    return null;
                }
                if (choice < 1 || choice > arr.length()) {
                    Print.print("Invalid input, Index out of the bounce", Print.RED);
                    return null;
                }
                prodDetail.put(key, arr.get(choice - 1));
                System.out.print("\n");
            }
        }

        return prodDetail;
    }

    private void printDetailKey(String key, JSONArray arr) {
        Print.print(key + ":", Print.BLUE);
        for (int i = 0; i < arr.length(); i++) {
            Print.printNoEnter((i + 1) + ")", Print.lightPURPLE);
            Print.printNoEnter("\"" + arr.get(i).toString() + "\"  ", Print.lightSKY);
            if (i % 5 == 4) {
                System.out.print("\n");
            }
        }
    }

    private int parseInt(String input) {
        try {
            int value = Integer.parseInt(input);
            if (value < 0) {
                Print.print("Number must be positive", Print.RED);
                return -1;
            }
            return value;
        } catch (Exception e) {
            Print.print("Invalid input", Print.RED);
            return -1;
        }
    }

    private void updateCategories() {
        try {
            categories = categoryCon.getAllCategories();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            try {
                Print.waitForKey();
            } catch (Exception ignored) {}
        }
    }

    private void clear() {
        try {
            Print.clear();
        } catch (Exception ignored) {}
    }

    private void waitForKey() {
        try {
            Print.waitForKey();
        } catch (Exception ignored) {}
    }
}