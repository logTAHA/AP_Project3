package ir.ac.kntu.infrastructure.presentation.cli.user.pages;

import ir.ac.kntu.application.controller.CategoryController;
import ir.ac.kntu.application.controller.ProductController;
import ir.ac.kntu.domain.model.Category;
import ir.ac.kntu.domain.model.dto.user.ProductDtoUser;
import ir.ac.kntu.infrastructure.presentation.cli.Print;
import ir.ac.kntu.infrastructure.presentation.cli.filter.ProductFilter;
import ir.ac.kntu.util.Filter;
import ir.ac.kntu.util.Search;
import ir.ac.kntu.util.Sort;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class ShopPage {
    private int currentPage = 0;
    private int maxPage;
    private int productPerPage = 4;
    private int productInCurrPage;
    private String sortBy = "default";
    private String searchString = null;
    private ProductFilter productFilter = null;

    private List<ProductDtoUser> allProducts;
    private List<Category> categories = new ArrayList<>();
    private ProductController productCon = ProductController.getInstance();
    private CategoryController categoryCon = CategoryController.getInstance();
    private Scanner scanner;

    public ShopPage(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        ProductPage productPage = new ProductPage(scanner);
        updateCategories();
        reset();

        while (true) {
            try {
                Print.clear();
            } catch (Exception ignored) {}

            updateProducts();
            effectSortFilterSearch();

            printProductsInPage();

            printOptions();

            int pageStatus = pageNavigateStatusAndPrint(); // print page navigate icons
            String input = scanner.nextLine().trim().toLowerCase();

            // select Products
            int select = -1;

            try {
                select = Integer.parseInt(input);
            } catch (NumberFormatException e) {/**/}
            if (select >= 1 && select <= productInCurrPage) {
                productPage.run(allProducts.get(currentPage * productPerPage + select - 1));
                continue;
            }
            if ("q".equals(input)) {
                break;
            }
            optionOperator(input, pageStatus);
        }
    }

    private void updateProducts() {
        try {
            allProducts = productCon.getAllProductsUser();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            Print.waitForKey();
        }
    }

    private void updateCategories() {
        try {
            categories = categoryCon.getAllCategories();
        } catch (Exception e) {
            Print.print("Error: " + e.getMessage(), Print.RED);
            Print.waitForKey();
        }
    }

    private void printProduct(int insteadId, ProductDtoUser product) {
        Print.printProductCart(insteadId, product);
    }

    private void printOptions() {
        Print.print("Select product id or:\n", Print.WHITE);
        Print.printNoEnter("a. Sort Products", Print.lightSKY);
        switch (sortBy) {
            case "priceLTH" -> Print.print(" (price low->high)", Print.GRAY);
            case "priceHTL" -> Print.print(" (price high->low)", Print.GRAY);
            case "mostPurchased" -> Print.print(" (most purchased)", Print.GRAY);
            case "mostRecent" -> Print.print(" (most recent)", Print.GRAY);
            case "mostRelevant" -> Print.print(" (most relevant)", Print.GRAY);
            default -> System.out.println();
        }
        if (productFilter == null) {
            Print.print("b. Filter Products", Print.lightSKY);
        } else {
            Print.printNoEnter("b. Filter Products", Print.lightSKY);
            Print.print(" (filtered applied)", Print.GRAY);
        }
        if (searchString == null) {
            Print.print("c. Search", Print.lightSKY);
        } else {
            Print.printNoEnter("c. Search", Print.lightSKY);
            Print.print(" (" + searchString + ")", Print.GRAY);
        }
        Print.print("d. reset", Print.lightSKY);
        Print.print("q. quit\n", Print.RED);
    }

    private int pageNavigateStatusAndPrint() {
        int status;
        if (maxPage == 0) { // just 1 page
            status = 0;
            Print.print("only one page (1/1)", Print.lightPURPLE);
        } else if (currentPage == 0) { // in first page
            status = 1;
            Print.print("\">\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        } else if (currentPage == maxPage) { // in last page
            status = 2;
            Print.print("\"<\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        } else { // between first and last page
            status = 3;
            Print.print("\"<\" or \">\" for navigate pages (" + (currentPage + 1) + "\\" + (maxPage + 1) + ")", Print.lightPURPLE);
        }
        Print.printNoEnter("\nSelect an option: ", Print.GRAY);

        return status;
    }

    private void printProductsInPage() {
        if (allProducts == null) {
            return;
        }

        maxPage = (int) Math.ceil(allProducts.size() / (float) productPerPage);
        if (maxPage != 0) {
            maxPage--;
        }
        productInCurrPage = Math.min((currentPage + 1) * productPerPage, allProducts.size()) - currentPage * productPerPage;

        if (allProducts.isEmpty()) {
            Print.print("\nNo product found\n", Print.YELLOW);
            return;
        }

        for (int i = currentPage * productPerPage; i < Math.min((currentPage + 1) * productPerPage, allProducts.size()); i++) {
            printProduct(i % productPerPage + 1, allProducts.get(i));
        }
    }

    private void navigateOperator(String input, int status) {
        if ("<".equals(input)) {
            if (status == 1 || status == 0) {
                Print.print("Invalid input", Print.YELLOW);
                Print.waitForKey();
                return;
            }
            currentPage--;
        } else if (">".equals(input)) {
            if (status == 2 || status == 0) {
                Print.print("Invalid input", Print.YELLOW);
                Print.waitForKey();
                return;
            }
            currentPage++;
        }
    }

    private void optionOperator(String input, int status) {

        switch (input) {
            // navigate pages
            case "<",">":
                navigateOperator(input, status);
                return;
            // options
            case "a":
                sortPage();
                return;
            case "b":
                filterPage();
                return;
            case "c":
                search();
                return;
            case "d":
                reset();
                return;
            default:
                Print.print("Invalid input", Print.RED);
                Print.waitForKey();;
        }
    }

    private void reset() {
        updateProducts();
        currentPage = 0;
        productFilter = null;
        searchString = null;
        sortBy = "default";
    }

    private void printSortOptionOne() {
        Print.print("\nSort by:\n", Print.GRAY);
        if ("priceLTH".equals(sortBy)) {
            Print.print("a. Price Low to High *", Print.BLUE);
        } else {
            Print.print("a. Price Low to High", Print.WHITE);
        }
        if ("priceHTL".equals(sortBy)) {
            Print.print("b. Price High to Low *", Print.BLUE);
        } else {
            Print.print("b. Price High to Low", Print.WHITE);
        }
        if ("mostPurchased".equals(sortBy)) {
            Print.print("c. Most Purchased *", Print.BLUE);
        } else {
            Print.print("c. Most Purchased", Print.WHITE);
        }
    }

    private void printSortOptionTwo() {
        if ("mostRecent".equals(sortBy)) {
            Print.print("d. Most Recent *", Print.BLUE);
        } else {
            Print.print("d. Most Recent", Print.WHITE);
        }
        if ("mostRelevant".equals(sortBy)) {
            Print.print("e. Most Relevant *", Print.BLUE);
        } else {
            Print.print("e. Most Relevant", Print.WHITE);
        }
        if ("default".equals(sortBy)) {
            Print.print("f. Default *", Print.BLUE);
        } else {
            Print.print("f. Default", Print.WHITE);
        }
    }

    private void sortPage() {
        Print.clear();
        printSortOptionOne();
        printSortOptionTwo();
        Print.printNoEnter("Select an option: ", Print.GRAY);
        String input = scanner.nextLine().trim().toLowerCase();
        // sortBy: "priceLTH", "priceHTL", "mostPurchased", "mostRecent", "mostRelevant"       LTH->Low To High & HTL->High To Low
        String result = switch (input) {
            case "a" -> "priceLTH";
            case "b" -> "priceHTL";
            case "c" -> "mostPurchased";
            case "d" -> "mostRecent";
            case "e" -> "mostRelevant";
            case "f" -> "default";
            default -> null;
        };
        if (result != null) {
            currentPage = 0;
            sortBy = result;
        }
    }

    private void search() {
        Print.clear();
        updateProducts();
        Print.printNoEnter("\nSearch: ", Print.lightSKY);
        String search = scanner.nextLine().trim();
        if (search.isBlank()) {
            return;
        }
        searchString = search;
        currentPage = 0;
        sortBy = "mostRelevant";
    }

    private void filterPage() {
        Print.clear();
        Print.print("\nFilter(in any steps type value or enter to continue)\n", Print.lightSKY);
        ProductFilter filter = new ProductFilter();
        Integer minPriceInt = readIntegerInput("\nMinimum price: ");
        Integer maxPriceInt = readIntegerInput("\nMaximum price: ");
        applyRateFilter(filter);
        String shopName = readStringInput("\nShop name: ");
        boolean existProduct = readBooleanInput("\nJust exist products(y/n)? ");
        Category category = filterPageGetCategory();
        String categoryName = (category == null) ? null : category.getName();
        List<String> child = categoryName == null ? null : new ArrayList<>();
        if (child != null) {
            child.add(categoryName);
        }
        JSONObject detail = (category == null) ? null : filterPageGetDetail(category.getDetail(), categoryName);
        filter.setMinPrice(minPriceInt);
        filter.setMaxPrice(maxPriceInt);
        filter.setShop(shopName);
        filter.setCategoryNames(child == null ? null : getCategoryChild(category, child));
        filter.setCategoryDetail(detail);
        filter.setJustExistsProduct(existProduct);
        productFilter = filter;
        currentPage = 0;
    }

    private void applyRateFilter(ProductFilter filter) {
        Double minRate = readDoubleInput("\nMinimum rate: ");
        Double maxRate = readDoubleInput("\nMaximum rate: ");

        filter.setMinRate(minRate);
        filter.setMaxRate(maxRate);
    }

    private List<String> getCategoryChild(Category parentCategory, List<String> child) {
        for (Category category : categories) {
            if (parentCategory.getId() == category.getParentId()) {
                child.add(category.getName());
                getCategoryChild(category, child);
            }
        }
        return child;
    }

    private Integer readIntegerInput(String prompt) {
        Print.printNoEnter(prompt, Print.WHITE);
        String input = scanner.nextLine().trim();
        if (input.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Print.print("Invalid input, this step will be ignored", Print.YELLOW);
            return null;
        }
    }

    private Double readDoubleInput(String prompt) {
        Print.printNoEnter(prompt, Print.WHITE);
        String input = scanner.nextLine().trim();
        if (input.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Print.print("Invalid input, this step will be ignored", Print.YELLOW);
            return null;
        }
    }

    private String readStringInput(String prompt) {
        Print.printNoEnter(prompt, Print.WHITE);
        String input = scanner.nextLine().trim().toLowerCase();
        if (input.isBlank()) {
            return null;
        }
        return input;
    }

    private boolean readBooleanInput(String prompt) {
        Print.printNoEnter(prompt, Print.WHITE);
        String input = scanner.nextLine().trim().toLowerCase();
        if ("y".equals(input)) {
            return true;
        } else if ("n".equals(input) || input.isBlank()) {
            return false;
        } else {
            Print.print("Invalid input, this step will be ignored", Print.YELLOW);
            return false;
        }
    }

    private Category filterPageGetCategory() {
        Set<Integer> visited = new HashSet<>();
        System.out.print("\n");
        printCategories(null, 0, visited);
        Print.printNoEnter("\nSelect Category(or enter to skip): ", Print.WHITE);
        String input = scanner.nextLine().trim();
        if (input.isBlank()) {
            return null;
        }
        int categoryId;
        try {
            categoryId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Print.print("Invalid input, this step will be ignored", Print.YELLOW);
            return null;
        }
        if (!visited.contains(categoryId)) {
            Print.print("Category does not exist, this will be ignored", Print.YELLOW);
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
                printCategories(c.getId(), level + 1, visited); // don't need to "visited.remove(...)" : any category print once
            }
        }
    }

    private JSONObject filterPageGetDetail(JSONObject detail, String name) {
        if (detail == null || detail.isEmpty()) {
            return null;
        }
        JSONObject filter = new JSONObject();
        Print.print("Category " + name + "(enter to skip each one):", Print.WHITE);
        for (String key : detail.keySet()) {
            Object value = detail.get(key);
            if (value instanceof JSONArray arr) {
                printDetailKey(key, arr);
                String input = scanner.nextLine().trim();
                if (input.isBlank()) {
                    continue;
                }
                Integer choice = parseInt(input);
                if (choice == null) {
                    continue;
                }

                if (choice < 1 || choice > arr.length()) {
                    Print.print("Index out of the bounce, this step will be ignored", Print.YELLOW);
                    continue;
                }
                filter.put(key, arr.get(choice - 1));
                System.out.print("\n");
            }
        }
        return filter;
    }

    private Integer parseInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Print.print("Invalid input, this step will be ignored", Print.YELLOW);
            return null;
        }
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

    private void effectSortFilterSearch() {
        if (allProducts == null) {
            return;
        }
        if (searchString != null) {
            allProducts = Search.searchProductsUserAdvance(allProducts, searchString);
        }
        if (productFilter != null) {
            Filter.filterProducts(allProducts, productFilter);
        }
        Sort.sortProducts(allProducts, sortBy);
    }

    public void seeProductById(int productId) {
        updateProducts();
        ProductDtoUser product = allProducts.stream().filter(p -> p.getId() == productId).findFirst().orElse(null);
        if (product == null) {
            Print.print("Product with ID " + productId + " not found", Print.RED);
            Print.waitForKey();
            return;
        }
        ProductPage productPage = new ProductPage(scanner);
        productPage.run(product);
    }
}