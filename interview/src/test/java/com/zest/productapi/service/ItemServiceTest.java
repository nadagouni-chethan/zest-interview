package com.zest.productapi.service;

import com.zest.productapi.dto.request.ItemRequest;
import com.zest.productapi.dto.response.ItemResponse;
import com.zest.productapi.entity.Item;
import com.zest.productapi.entity.Product;
import com.zest.productapi.exception.ResourceNotFoundException;
import com.zest.productapi.repository.ItemRepository;
import com.zest.productapi.repository.ProductRepository;
import com.zest.productapi.service.impl.ItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Product product;
    private Item item;
    private ItemRequest itemRequest;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .productName("Test Product")
                .createdBy("admin")
                .createdOn(LocalDateTime.now())
                .build();

        item = Item.builder()
                .id(1L)
                .product(product)
                .quantity(5)
                .build();

        itemRequest = new ItemRequest();
        itemRequest.setQuantity(5);
    }

    @Test
    void addItemToProduct_WhenProductExists_ShouldReturnItem() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse result = itemService.addItemToProduct(1L, itemRequest);

        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(5);
        assertThat(result.getProductId()).isEqualTo(1L);
    }

    @Test
    void addItemToProduct_WhenProductNotExists_ShouldThrowException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.addItemToProduct(99L, itemRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateItem_WhenExists_ShouldReturnUpdatedItem() {
        ItemRequest updateRequest = new ItemRequest();
        updateRequest.setQuantity(10);

        Item updatedItem = Item.builder().id(1L).product(product).quantity(10).build();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenReturn(updatedItem);

        ItemResponse result = itemService.updateItem(1L, updateRequest);

        assertThat(result.getQuantity()).isEqualTo(10);
    }

    @Test
    void deleteItem_WhenExists_ShouldSucceed() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThatNoException().isThrownBy(() -> itemService.deleteItem(1L));
        verify(itemRepository).delete(item);
    }
}
