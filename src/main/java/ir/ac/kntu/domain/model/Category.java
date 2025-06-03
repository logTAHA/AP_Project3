package ir.ac.kntu.domain.model;

import org.json.JSONObject;

public class Category {
    private int catId;
    private String name;
    private int parentId;
    private JSONObject detail;

    public int getId() {
        return catId;
    }

    public void setId(int catId) {
        this.catId = catId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getParentId() {
        return parentId;
    }

    public void setParentId(int parenId) {
        this.parentId = parenId;
    }

    public JSONObject getDetail() {
        return detail;
    }

    public void setDetail(JSONObject detail) {
        this.detail = detail;
    }

    @Override
    public String toString() {
        return "Category [catId = " + catId + ", name = " + name + ", parentId = " + parentId;
    }
}
