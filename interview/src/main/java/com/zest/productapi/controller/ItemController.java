package com.zest.productapi.controller;

import com.zest.productapi.dto.request.ItemRequest;
import com.zest.productapi.dto.response.ApiResponse;
import com.zest.productapi.dto.response.ItemResponse;
import com.zest.productapi.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@Tag(name = "Items", description = "Item management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ItemController {

    private final ItemService itemService;

    @PostMapping("/product/{productId}")
    @Operation(summary = "Add item to a product")
    public ResponseEntity<ApiResponse<ItemResponse>> addItem(
            @PathVariable Long productId,
            @Valid @RequestBody ItemRequest request) {
        ItemResponse item = itemService.addItemToProduct(productId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(item, "Item added successfully"));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Update item quantity")
    public ResponseEntity<ApiResponse<ItemResponse>> updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody ItemRequest request) {
        ItemResponse item = itemService.updateItem(itemId, request);
        return ResponseEntity.ok(ApiResponse.success(item, "Item updated successfully"));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Delete an item")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable Long itemId) {
        itemService.deleteItem(itemId);
        return ResponseEntity.ok(ApiResponse.success(null, "Item deleted successfully"));
    }
}
