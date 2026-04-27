package com.example.onlinelearning.dto.response;

import java.util.List;

public class RecommendResourceResponse {
    private String requestId;
    private List<RecommendResourceItem> items;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public List<RecommendResourceItem> getItems() {
        return items;
    }

    public void setItems(List<RecommendResourceItem> items) {
        this.items = items;
    }
}

