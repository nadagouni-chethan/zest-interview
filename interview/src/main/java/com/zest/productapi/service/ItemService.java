package com.zest.productapi.service;

import com.zest.productapi.dto.request.ItemRequest;
import com.zest.productapi.dto.response.ItemResponse;

public interface ItemService {
    ItemResponse addItemToProduct(Long productId, ItemRequest request);
    ItemResponse updateItem(Long itemId, ItemRequest request);
    void deleteItem(Long itemId);
}
