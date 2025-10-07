package com.billing.billing.service.impl;

import com.billing.billing.dto.ItemRequest;
import com.billing.billing.dto.ItemResponse;
import com.billing.billing.entity.Item;
import com.billing.billing.repository.ItemRepository;
import com.billing.billing.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;

    @Override
    public ItemResponse createItem(ItemRequest request) {
        if (itemRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("Item with name '" + request.getName() + "' already exists");
        }
        Item item = new Item();
        item.setName(request.getName());
        item.setHsnNumber(request.getHsnNumber());
        item.setType(request.getType());
        item = itemRepository.save(item);
        return new ItemResponse(item.getId(), item.getName(), item.getHsnNumber(), item.getType());
    }

    @Override
    public ItemResponse getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
        return new ItemResponse(item.getId(), item.getName(), item.getHsnNumber(), item.getType());
    }

    @Override
    public List<ItemResponse> getAllItems() {
        return itemRepository.findAll().stream()
                .map(item -> new ItemResponse(item.getId(), item.getName(), item.getHsnNumber(), item.getType()))
                .collect(Collectors.toList());
    }

    @Override
    public ItemResponse updateItem(Long id, ItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
        if (!item.getName().equalsIgnoreCase(request.getName()) &&
                itemRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("Item with name '" + request.getName() + "' already exists");
        }
        item.setName(request.getName());
        item.setHsnNumber(request.getHsnNumber());
        item.setType(request.getType());
        item = itemRepository.save(item);
        return new ItemResponse(item.getId(), item.getName(), item.getHsnNumber(), item.getType());
    }

    @Override
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new RuntimeException("Item not found with id: " + id);
        }
        itemRepository.deleteById(id);
    }
}