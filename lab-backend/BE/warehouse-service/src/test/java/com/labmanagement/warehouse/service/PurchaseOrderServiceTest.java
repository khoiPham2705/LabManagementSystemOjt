package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.PurchaseOrderOuputDTO;
import com.labmanagement.warehouse.model.PurchaseOrder;
import com.labmanagement.warehouse.repository.PurchaseOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @InjectMocks
    private PurchaseOrderService purchaseOrderService;

    private PurchaseOrder testPurchaseOrder;
    private final String VALID_PO_ID = "507f1f77bcf86cd799439011";

    @BeforeEach
    void setUp() {
        testPurchaseOrder = new PurchaseOrder();
        testPurchaseOrder.setId(VALID_PO_ID);
        testPurchaseOrder.setPurchaseOrder("PO-2025-0001");
    }

    @Test
    void getPOById_WithValidId_ShouldReturnPurchaseOrderOutputDTO() {
        // Arrange
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));

        // Act
        PurchaseOrderOuputDTO result = purchaseOrderService.getPOById(VALID_PO_ID);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_PO_ID, result.getId());
        assertEquals("PO-2025-0001", result.getPurchaseOrder());
        verify(purchaseOrderRepository, times(1)).findById(VALID_PO_ID);
    }

    @Test
    void getPOById_WithInvalidId_ShouldThrowRuntimeException() {
        // Arrange
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> purchaseOrderService.getPOById(VALID_PO_ID));
        assertTrue(exception.getMessage().contains("Active PO is not found with ID"));
        verify(purchaseOrderRepository, times(1)).findById(VALID_PO_ID);
    }

    @Test
    void getPOById_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> purchaseOrderService.getPOById(invalidId));
        verify(purchaseOrderRepository, never()).findById(anyString());
    }

    @Test
    void getAllPO_WithMultiplePurchaseOrders_ShouldReturnListOfPurchaseOrderOutputDTOs() {
        // Arrange
        PurchaseOrder po1 = new PurchaseOrder();
        po1.setId("507f1f77bcf86cd799439011");
        po1.setPurchaseOrder("PO-2025-0001");

        PurchaseOrder po2 = new PurchaseOrder();
        po2.setId("507f1f77bcf86cd799439012");
        po2.setPurchaseOrder("PO-2025-0002");

        PurchaseOrder po3 = new PurchaseOrder();
        po3.setId("507f1f77bcf86cd799439013");
        po3.setPurchaseOrder("PO-2025-0003");

        List<PurchaseOrder> purchaseOrders = Arrays.asList(po1, po2, po3);
        when(purchaseOrderRepository.findAll()).thenReturn(purchaseOrders);

        // Act
        List<PurchaseOrderOuputDTO> result = purchaseOrderService.getAllPO();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("PO-2025-0001", result.get(0).getPurchaseOrder());
        assertEquals("PO-2025-0002", result.get(1).getPurchaseOrder());
        assertEquals("PO-2025-0003", result.get(2).getPurchaseOrder());
        verify(purchaseOrderRepository, times(1)).findAll();
    }

    @Test
    void getAllPO_WithEmptyRepository_ShouldReturnEmptyList() {
        // Arrange
        when(purchaseOrderRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<PurchaseOrderOuputDTO> result = purchaseOrderService.getAllPO();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(purchaseOrderRepository, times(1)).findAll();
    }

    @Test
    void getAllPO_WithSinglePurchaseOrder_ShouldReturnSingleElementList() {
        // Arrange
        when(purchaseOrderRepository.findAll()).thenReturn(Arrays.asList(testPurchaseOrder));

        // Act
        List<PurchaseOrderOuputDTO> result = purchaseOrderService.getAllPO();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(VALID_PO_ID, result.get(0).getId());
        assertEquals("PO-2025-0001", result.get(0).getPurchaseOrder());
        verify(purchaseOrderRepository, times(1)).findAll();
    }
}
