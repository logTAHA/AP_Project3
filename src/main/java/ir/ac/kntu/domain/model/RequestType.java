package ir.ac.kntu.domain.model;

public enum RequestType {
    REGISTER_SHOP,
    PRODUCT_QUALITY_REPORT,
    DISCREPANCY_ORDER_PRODUCT,
    ORDER_NOT_DELIVERED,
    SETTING_PROBLEM,
    OTHER;

    public static RequestType typeOf(String type) {
        return switch (type) {
            case "REGISTER_SHOP" ->  RequestType.REGISTER_SHOP;
            case "PRODUCT_QUALITY_REPORT" ->  RequestType.PRODUCT_QUALITY_REPORT;
            case "DISCREPANCY_ORDER_PRODUCT" ->  RequestType.DISCREPANCY_ORDER_PRODUCT;
            case "ORDER_NOT_DELIVERED" ->  RequestType.ORDER_NOT_DELIVERED;
            case "SETTING_PROBLEM" ->  RequestType.SETTING_PROBLEM;
            case "OTHER" ->  RequestType.OTHER;
            default -> null;
        };
    }
}
