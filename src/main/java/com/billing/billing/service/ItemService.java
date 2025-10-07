package com.billing.billing.service;

import com.billing.billing.dto.ItemRequest;
import com.billing.billing.dto.ItemResponse;

import java.util.List;

public interface ItemService {

    ItemResponse createItem(ItemRequest request);

    ItemResponse getItemById(Long id);

    List<ItemResponse> getAllItems();

    ItemResponse updateItem(Long id, ItemRequest request);

    void deleteItem(Long id);
}