package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.model.PurchaseOrder;
import com.labmanagement.warehouse.model.ReagentSupplyHistory;
import com.labmanagement.warehouse.model.Unit;
import com.labmanagement.warehouse.repository.PurchaseOrderRepository;
import com.labmanagement.warehouse.repository.ReagentSupplyRepository;
import com.labmanagement.warehouse.repository.UnitRepository;
import com.labmanagement.warehouse.util.GatewayUserUtil;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;
import com.labmanagement.warehouse.util.ReagentSupplyValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReagentSupplyServiceTest {

    @Mock
    private ReagentSupplyRepository reagentSupplyRepository;

    @Mock
    private InstrumentClient instrumentClient;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @InjectMocks
    private ReagentSupplyService reagentSupplyService;

    private ReagentSupplyHistory testSupplyHistory;
    private ReagentSupplyInputDTO validInputDTO;
    private ReagentResponseDTO reagentResponseDTO;
    private VendorResponseDTO vendorResponseDTO;
    private CatalogNumberResponseDTO catalogResponseDTO;
    private LotNumberResponseDTO lotResponseDTO;
    private ManufacturerResponseDTO manufacturerResponseDTO;
    private Unit testUnit;
    private PurchaseOrder testPurchaseOrder;

    private final String VALID_SUPPLY_ID = "507f1f77bcf86cd799439011";
    private final String VALID_REAGENT_ID = "507f1f77bcf86cd799439012";
    private final String VALID_PO_ID = "507f1f77bcf86cd799439013";
    private final String VALID_UNIT_ID = "507f1f77bcf86cd799439014";
    private final String VALID_USER_ID = "507f1f77bcf86cd799439015";
    private final String VALID_VENDOR_ID = "507f1f77bcf86cd799439016";
    private final String VALID_CATALOG_ID = "507f1f77bcf86cd799439017";
    private final String VALID_LOT_ID = "507f1f77bcf86cd799439018";
    private final String VALID_MANUFACTURER_ID = "507f1f77bcf86cd799439019";

    @BeforeEach
    void setUp() {
        // Setup Unit
        testUnit = new Unit();
        testUnit.setId(VALID_UNIT_ID);
        testUnit.setUnit("ml");

        // Setup PurchaseOrder
        testPurchaseOrder = new PurchaseOrder();
        testPurchaseOrder.setId(VALID_PO_ID);
        testPurchaseOrder.setPurchaseOrder("PO-2025-0001");

        // Setup DTOs from InstrumentClient
        vendorResponseDTO = new VendorResponseDTO();
        vendorResponseDTO.setId(VALID_VENDOR_ID);
        vendorResponseDTO.setVendorCode("V-001");
        vendorResponseDTO.setVendorName("Test Vendor");
        vendorResponseDTO.setContact("123-456-7890");

        catalogResponseDTO = CatalogNumberResponseDTO.builder()
                .id(VALID_CATALOG_ID)
                .catalogNumber("CAT-001")
                .build();

        lotResponseDTO = LotNumberResponseDTO.builder()
                .id(VALID_LOT_ID)
                .lotNumber("LOT-001")
                .build();

        manufacturerResponseDTO = ManufacturerResponseDTO.builder()
                .id(VALID_MANUFACTURER_ID)
                .manufacturer("Test Manufacturer")
                .build();

        reagentResponseDTO = new ReagentResponseDTO();
        reagentResponseDTO.setId(VALID_REAGENT_ID);
        reagentResponseDTO.setReagentCode("REA-001");
        reagentResponseDTO.setName("Test Reagent");
        reagentResponseDTO.setVendorId(VALID_VENDOR_ID);
        reagentResponseDTO.setCatalogNumberId(VALID_CATALOG_ID);
        reagentResponseDTO.setLotNumberId(VALID_LOT_ID);
        reagentResponseDTO.setManufacturerId(VALID_MANUFACTURER_ID);
        reagentResponseDTO.setExpirationDate(LocalDate.now().plusMonths(6));

        // Setup valid input DTO
        validInputDTO = ReagentSupplyInputDTO.builder()
                .reagentId(VALID_REAGENT_ID)
                .purchaseOrderNumberId(VALID_PO_ID)
                .quantityReceived("100.5")
                .unitOfMeasureId(VALID_UNIT_ID)
                .initialStorageLocation("Storage A1")
                .build();

        // Setup test supply history
        testSupplyHistory = ReagentSupplyHistory.builder()
                .id(VALID_SUPPLY_ID)
                .reagentId(VALID_REAGENT_ID)
                .reagentCode("REA-001")
                .name("Test Reagent")
                .purchaseOrderNumberId(VALID_PO_ID)
                .vendorId(VALID_VENDOR_ID)
                .vendorCode("V-001")
                .vendorName("Test Vendor")
                .contact("123-456-7890")
                .catalogNumberId(VALID_CATALOG_ID)
                .catalogNumber("CAT-001")
                .lotNumberId(VALID_LOT_ID)
                .lotNumber("LOT-001")
                .manufacturerId(VALID_MANUFACTURER_ID)
                .manufacturer("Test Manufacturer")
                .expirationDate(LocalDate.now().plusMonths(6))
                .quantityReceived(100.5)
                .unitOfMeasureId(VALID_UNIT_ID)
                .unit("ml")
                .initialStorageLocation("Storage A1")
                .receivedByUserId(VALID_USER_ID)
                .receiptDate(new Date())
                .status("Received")
                .createdBy(VALID_USER_ID)
                .build();
    }

    // ===== LOG NEW SUPPLY RECEIPT TESTS =====

    @Test
    void logNewSupplyReceipt_WithValidInput_ShouldCreateSupplyHistory() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());
        when(instrumentClient.getReagentById(VALID_REAGENT_ID)).thenReturn(reagentResponseDTO);
        when(instrumentClient.getVendorById(VALID_VENDOR_ID)).thenReturn(vendorResponseDTO);
        when(instrumentClient.getCatalogById(VALID_CATALOG_ID)).thenReturn(catalogResponseDTO);
        when(instrumentClient.getLotById(VALID_LOT_ID)).thenReturn(lotResponseDTO);
        when(instrumentClient.getManufacturerById(VALID_MANUFACTURER_ID)).thenReturn(manufacturerResponseDTO);
        when(reagentSupplyRepository.save(any(ReagentSupplyHistory.class))).thenReturn(testSupplyHistory);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            ReagentSupplyOutputDTO result = reagentSupplyService.logNewSupplyReceipt(validInputDTO);

            // Assert
            assertNotNull(result);
            assertEquals(VALID_SUPPLY_ID, result.getId());
            assertEquals("REA-001", result.getReagentCode());
            assertEquals("Test Reagent", result.getName());
            assertEquals(100.5, result.getQuantityReceived());
            verify(reagentSupplyRepository, times(1)).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithMissingReagentId_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setReagentId(null);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("reagentId"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithMissingPurchaseOrderNumber_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setPurchaseOrderNumberId("");

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("purchaseOrderNumber"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithMissingQuantityReceived_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setQuantityReceived(null);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("quantityReceived"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithInvalidQuantityFormat_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setQuantityReceived("invalid");
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("quantityReceived"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithZeroQuantity_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setQuantityReceived("0");
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("quantityReceived"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithNegativeQuantity_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setQuantityReceived("-10");
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("quantityReceived"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithMissingUnitOfMeasure_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setUnitOfMeasureId(null);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("unitOfMeasureId"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithMissingStorageLocation_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setInitialStorageLocation(null);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("initialStorageLocation"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithInvalidReagentIdFormat_ShouldThrowValidationException() {
        // Arrange
        validInputDTO.setReagentId("invalid-id");
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("reagentId"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithDuplicatePurchaseOrder_ShouldThrowValidationException() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.of(testSupplyHistory));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("purchaseOrderId"));
            assertTrue(exception.getErrors().get("purchaseOrderId").contains("already exist"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithInvalidUnitId_ShouldThrowValidationException() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.empty());
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("UnitId"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithInvalidPOId_ShouldThrowValidationException() {
        // Arrange
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.empty());
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("purchaseOrderId"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    @Test
    void logNewSupplyReceipt_WithReagentNotFoundInInstrumentService_ShouldThrowValidationException() {
        // Arrange
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));
        when(reagentSupplyRepository.findByPurchaseOrderNumberId(VALID_PO_ID)).thenReturn(Optional.empty());
        when(instrumentClient.getReagentById(VALID_REAGENT_ID)).thenReturn(null);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ReagentSupplyValidationException exception = assertThrows(ReagentSupplyValidationException.class,
                    () -> reagentSupplyService.logNewSupplyReceipt(validInputDTO));
            assertTrue(exception.getErrors().containsKey("reagentId"));
            assertTrue(exception.getErrors().get("reagentId").contains("not found in Instrument Service"));
            verify(reagentSupplyRepository, never()).save(any(ReagentSupplyHistory.class));
        }
    }

    // ===== GET SUPPLY HISTORY TESTS =====

    @Test
    void getSupplyHistory_WithSearchTerm_ShouldReturnMatchedResults() {
        // Arrange
        List<ReagentSupplyHistory> historyList = Arrays.asList(testSupplyHistory);
        Page<ReagentSupplyHistory> historyPage = new PageImpl<>(historyList,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(reagentSupplyRepository.findBySearchTerm(eq("Test"), any(PageRequest.class))).thenReturn(historyPage);
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            Page<ReagentSupplyOutputDTO> result = reagentSupplyService.getSupplyHistory("Test", 0, 10, "createdAt", "desc");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("Test Reagent", result.getContent().get(0).getName());
            verify(reagentSupplyRepository, times(1)).findBySearchTerm(eq("Test"), any(PageRequest.class));
        }
    }

    @Test
    void getSupplyHistory_WithoutSearchTerm_ShouldReturnAllResults() {
        // Arrange
        List<ReagentSupplyHistory> historyList = Arrays.asList(testSupplyHistory);
        Page<ReagentSupplyHistory> historyPage = new PageImpl<>(historyList,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(reagentSupplyRepository.findBySearchTerm(eq(""), any(PageRequest.class))).thenReturn(historyPage);
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            Page<ReagentSupplyOutputDTO> result = reagentSupplyService.getSupplyHistory(null, 0, 10, "createdAt", "desc");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            verify(reagentSupplyRepository, times(1)).findBySearchTerm(eq(""), any(PageRequest.class));
        }
    }

    @Test
    void getSupplyHistory_WithAscendingSort_ShouldSortCorrectly() {
        // Arrange
        List<ReagentSupplyHistory> historyList = Arrays.asList(testSupplyHistory);
        Page<ReagentSupplyHistory> historyPage = new PageImpl<>(historyList,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")), 1);

        when(reagentSupplyRepository.findBySearchTerm(eq(""), any(PageRequest.class))).thenReturn(historyPage);
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            Page<ReagentSupplyOutputDTO> result = reagentSupplyService.getSupplyHistory(null, 0, 10, "name", "asc");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            verify(reagentSupplyRepository, times(1)).findBySearchTerm(eq(""), any(PageRequest.class));
        }
    }

    @Test
    void getSupplyHistory_WithNoMatchingResults_ShouldThrowException() {
        // Arrange
        Page<ReagentSupplyHistory> emptyPage = new PageImpl<>(Arrays.asList(),
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 0);

        when(reagentSupplyRepository.findBySearchTerm(eq("NonExistent"), any(PageRequest.class))).thenReturn(emptyPage);

        // Act & Assert
        assertThrows(NoMatchingReagentSupplyException.class,
                () -> reagentSupplyService.getSupplyHistory("NonExistent", 0, 10, "createdAt", "desc"));
    }

    // ===== GET SUPPLY BY ID TESTS =====

    @Test
    void getSupplyById_WithValidId_ShouldReturnSupplyOutputDTO() {
        // Arrange
        when(reagentSupplyRepository.findById(VALID_SUPPLY_ID)).thenReturn(Optional.of(testSupplyHistory));
        when(unitRepository.findById(VALID_UNIT_ID)).thenReturn(Optional.of(testUnit));
        when(purchaseOrderRepository.findById(VALID_PO_ID)).thenReturn(Optional.of(testPurchaseOrder));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            ReagentSupplyOutputDTO result = reagentSupplyService.getSupplyById(VALID_SUPPLY_ID);

            // Assert
            assertNotNull(result);
            assertEquals(VALID_SUPPLY_ID, result.getId());
            assertEquals("Test Reagent", result.getName());
            assertEquals(100.5, result.getQuantityReceived());
            verify(reagentSupplyRepository, times(1)).findById(VALID_SUPPLY_ID);
        }
    }

    @Test
    void getSupplyById_WithInvalidId_ShouldThrowRuntimeException() {
        // Arrange
        when(reagentSupplyRepository.findById(VALID_SUPPLY_ID)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reagentSupplyService.getSupplyById(VALID_SUPPLY_ID));
        assertTrue(exception.getMessage().contains("Reagent supply record not found"));
        verify(reagentSupplyRepository, times(1)).findById(VALID_SUPPLY_ID);
    }
}
