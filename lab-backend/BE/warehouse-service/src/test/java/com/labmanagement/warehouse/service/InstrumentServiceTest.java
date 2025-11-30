package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.repository.InstrumentRepository;
import com.labmanagement.warehouse.util.InstrumentValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InstrumentServiceTest {

    @Mock
    private InstrumentRepository instrumentRepository;

    @Mock
    private InstrumentClient instrumentClient;

    @Mock
    private ConfigService configService;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private InstrumentService instrumentService;

    private Instrument testInstrument;
    private InstrumentInputDTO validInputDTO;
    private final String VALID_INSTRUMENT_ID = "507f1f77bcf86cd799439011";
    private final String VALID_USER_ID = "507f1f77bcf86cd799439012";
    private final String VALID_REAGENT_ID_1 = "507f1f77bcf86cd799439013";
    private final String VALID_REAGENT_ID_2 = "507f1f77bcf86cd799439014";
    private final String VALID_CONFIG_ID_1 = "507f1f77bcf86cd799439015";
    private final String VALID_CONFIG_ID_2 = "507f1f77bcf86cd799439016";

    @BeforeEach
    void setUp() {
        testInstrument = Instrument.builder()
                .id(VALID_INSTRUMENT_ID)
                .instrumentCode("INT-0001")
                .name("Test Instrument")
                .status("Ready")
                .reagentIds(Arrays.asList(VALID_REAGENT_ID_1, VALID_REAGENT_ID_2))
                .configurations(Arrays.asList(VALID_CONFIG_ID_1, VALID_CONFIG_ID_2))
                .createdAt(new Date())
                .updatedAt(new Date())
                .createdBy(VALID_USER_ID)
                .updatedBy(VALID_USER_ID)
                .isDeleted(false)
                .lastModeChange(Instrument.ModeChange.builder()
                        .previous(null)
                        .newMode("Ready")
                        .reason("Initial creation")
                        .user(VALID_USER_ID)
                        .time(new Date())
                        .build())
                .build();

        validInputDTO = new InstrumentInputDTO();
        validInputDTO.setName("New Instrument");
        validInputDTO.setStatus("Ready");
        validInputDTO.setReagentIds(Arrays.asList(VALID_REAGENT_ID_1, VALID_REAGENT_ID_2));
        validInputDTO.setConfigurations(Arrays.asList(VALID_CONFIG_ID_1, VALID_CONFIG_ID_2));
    }

    private void mockSecurityContext(String userId) {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(authentication.getPrincipal()).thenReturn(userId);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getCredentials()).thenReturn("mock-jwt-token");
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    private void mockWebClientForReagents(List<Object> reagents) {
        when(instrumentClient.getClient()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/reagents/batch")).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.header(anyString(), anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(reagents));
    }

    // ===== CREATE INSTRUMENT TESTS =====

    @Test
    void createInstrument_WithValidInput_ShouldReturnInstrumentOutputDTO() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.empty());
        when(instrumentRepository.count()).thenReturn(0L);
        
        // Mock save to return instrument with ID
        when(instrumentRepository.save(any(Instrument.class))).thenAnswer(invocation -> {
            Instrument saved = invocation.getArgument(0);
            saved.setId(VALID_INSTRUMENT_ID);
            return saved;
        });
        
        // Mock getInstrumentById call that happens after save
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));
        
        // Mock validation calls
        when(configService.getConfigsByIds(anyList())).thenReturn(Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        ));
        
        mockWebClientForReagents(Arrays.asList(new HashMap<>(), new HashMap<>()));

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        InstrumentOutputDTO result = instrumentService.createInstrument(validInputDTO);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_INSTRUMENT_ID, result.getId());
        assertEquals("INT-0001", result.getInstrumentCode());
        verify(instrumentRepository, times(1)).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithMissingName_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setName("");

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("name"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithEmptyReagentIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setReagentIds(Arrays.asList());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("reagentIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithNullReagentIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setReagentIds(null);

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("reagentIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithEmptyConfigurationIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setConfigurations(Arrays.asList());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("configurationIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithNullConfigurationIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setConfigurations(null);

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("configurationIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithDuplicateName_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.of(testInstrument));

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("name"));
        assertTrue(exception.getErrors().get("name").contains("already existed"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithDuplicateReagentIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setReagentIds(Arrays.asList(VALID_REAGENT_ID_1, VALID_REAGENT_ID_1));
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.empty());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("reagentIds"));
        assertTrue(exception.getErrors().get("reagentIds").contains("duplicate"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithDuplicateConfigIds_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setConfigurations(Arrays.asList(VALID_CONFIG_ID_1, VALID_CONFIG_ID_1));
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.empty());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("configurationIds"));
        assertTrue(exception.getErrors().get("configurationIds").contains("duplicate"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithInvalidReagentIdFormat_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setReagentIds(Arrays.asList("invalid-id"));
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.empty());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("reagentIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithInvalidConfigIdFormat_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        validInputDTO.setConfigurations(Arrays.asList("invalid-id"));
        when(instrumentRepository.findByNameAndIsDeletedFalse("New Instrument")).thenReturn(Optional.empty());

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("configIds"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void createInstrument_WithNoAuthenticatedUser_ShouldThrowValidationException() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.createInstrument(validInputDTO));
        assertTrue(exception.getErrors().containsKey("createdBy"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    // ===== GET INSTRUMENT BY ID TESTS =====

    @Test
    void getInstrumentById_WithValidId_ShouldReturnInstrumentOutputDTO() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        InstrumentOutputDTO result = instrumentService.getInstrumentById(VALID_INSTRUMENT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_INSTRUMENT_ID, result.getId());
        assertEquals("Test Instrument", result.getName());
        verify(instrumentRepository, times(1)).findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID);
    }

    @Test
    void getInstrumentById_WithInvalidId_ShouldReturnNull() {
        // Arrange
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.empty());

        // Act
        InstrumentOutputDTO result = instrumentService.getInstrumentById(VALID_INSTRUMENT_ID);

        // Assert
        assertNull(result);
        verify(instrumentRepository, times(1)).findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID);
    }

    @Test
    void getInstrumentById_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> instrumentService.getInstrumentById(invalidId));
        verify(instrumentRepository, never()).findByIdAndIsDeletedFalse(anyString());
    }

    // ===== GET ALL INSTRUMENTS TESTS =====

    @Test
    void getAllInstruments_ShouldReturnPagedResults() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        List<Instrument> instruments = Arrays.asList(testInstrument);
        Page<Instrument> instrumentPage = new PageImpl<>(instruments,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(instrumentRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(instrumentPage);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        Page<InstrumentOutputDTO> result = instrumentService.getAllInstruments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Instrument", result.getContent().get(0).getName());
    }

    // ===== SEARCH AND SORT INSTRUMENTS TESTS =====

    @Test
    void searchAndSortInstruments_WithSearchTerm_ShouldReturnMatchedInstruments() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        List<Instrument> instruments = Arrays.asList(testInstrument);
        Page<Instrument> instrumentPage = new PageImpl<>(instruments,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(instrumentRepository.searchActiveInstruments(eq("Test"), any(PageRequest.class))).thenReturn(instrumentPage);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        Page<InstrumentOutputDTO> result = instrumentService.searchAndSortInstruments("Test", "createdAt", "desc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(instrumentRepository, times(1)).searchActiveInstruments(eq("Test"), any(PageRequest.class));
    }

    @Test
    void searchAndSortInstruments_WithoutSearchTerm_ShouldReturnAllInstruments() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        List<Instrument> instruments = Arrays.asList(testInstrument);
        Page<Instrument> instrumentPage = new PageImpl<>(instruments,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);

        when(instrumentRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(instrumentPage);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        Page<InstrumentOutputDTO> result = instrumentService.searchAndSortInstruments(null, "createdAt", "desc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(instrumentRepository, times(1)).findByIsDeletedFalse(any(PageRequest.class));
    }

    @Test
    void searchAndSortInstruments_WithAscendingSort_ShouldSortCorrectly() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        List<Instrument> instruments = Arrays.asList(testInstrument);
        Page<Instrument> instrumentPage = new PageImpl<>(instruments,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")), 1);

        when(instrumentRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(instrumentPage);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        Page<InstrumentOutputDTO> result = instrumentService.searchAndSortInstruments(null, "name", "asc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    // ===== UPDATE INSTRUMENT TESTS =====

    @Test
    void updateInstrument_WithValidNameChange_ShouldUpdateInstrument() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        InstrumentUpdateInputDTO updateDTO = new InstrumentUpdateInputDTO();
        updateDTO.setName("Updated Instrument");

        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));
        when(instrumentRepository.findByNameAndIsDeletedFalse("Updated Instrument")).thenReturn(Optional.empty());
        when(instrumentRepository.save(any(Instrument.class))).thenReturn(testInstrument);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        InstrumentOutputDTO result = instrumentService.updateInstrument(VALID_INSTRUMENT_ID, updateDTO);

        // Assert
        assertNotNull(result);
        verify(instrumentRepository, times(1)).save(any(Instrument.class));
    }

    @Test
    void updateInstrument_WithNoFieldsProvided_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        InstrumentUpdateInputDTO updateDTO = new InstrumentUpdateInputDTO();
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.updateInstrument(VALID_INSTRUMENT_ID, updateDTO));
        assertTrue(exception.getErrors().containsKey("general"));
        assertTrue(exception.getErrors().get("general").contains("Nothing to update"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void updateInstrument_WithInvalidId_ShouldReturnNull() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        InstrumentUpdateInputDTO updateDTO = new InstrumentUpdateInputDTO();
        updateDTO.setName("Updated Instrument");
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.empty());

        // Act
        InstrumentOutputDTO result = instrumentService.updateInstrument(VALID_INSTRUMENT_ID, updateDTO);

        // Assert
        assertNull(result);
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void updateInstrument_WithDuplicateName_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        Instrument existingInstrument = Instrument.builder()
                .id("507f1f77bcf86cd799439099")
                .name("Existing Instrument")
                .build();

        InstrumentUpdateInputDTO updateDTO = new InstrumentUpdateInputDTO();
        updateDTO.setName("Existing Instrument");

        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));
        when(instrumentRepository.findByNameAndIsDeletedFalse("Existing Instrument")).thenReturn(Optional.of(existingInstrument));

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.updateInstrument(VALID_INSTRUMENT_ID, updateDTO));
        assertTrue(exception.getErrors().containsKey("name"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void updateInstrument_WithNoAuthenticatedUser_ShouldThrowValidationException() {
        // Arrange
        SecurityContextHolder.clearContext();
        InstrumentUpdateInputDTO updateDTO = new InstrumentUpdateInputDTO();
        updateDTO.setName("Updated Instrument");
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.updateInstrument(VALID_INSTRUMENT_ID, updateDTO));
        assertTrue(exception.getErrors().containsKey("updatedBy"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    // ===== CHANGE INSTRUMENT MODE TESTS =====

    @Test
    void changeInstrumentMode_WithValidInput_ShouldChangeMode() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));
        when(instrumentRepository.save(any(Instrument.class))).thenReturn(testInstrument);

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        InstrumentOutputDTO result = instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, "Maintenance", "Scheduled maintenance");

        // Assert
        assertNotNull(result);
        verify(instrumentRepository, times(1)).save(any(Instrument.class));
    }

    @Test
    void changeInstrumentMode_WithMissingStatus_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, null, "Reason"));
        assertTrue(exception.getErrors().containsKey("status"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void changeInstrumentMode_WithMissingReason_ShouldThrowValidationException() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, "Maintenance", null));
        assertTrue(exception.getErrors().containsKey("reason"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void changeInstrumentMode_WithNoAuthenticatedUser_ShouldThrowValidationException() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act & Assert
        InstrumentValidationException exception = assertThrows(InstrumentValidationException.class,
                () -> instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, "Maintenance", "Reason"));
        assertTrue(exception.getErrors().containsKey("user"));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void changeInstrumentMode_WithSameStatus_ShouldReturnWithoutSaving() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));

        List<Object> reagents = Arrays.asList(new HashMap<>(), new HashMap<>());
        List<ConfigOutputDTO> configs = Arrays.asList(
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_1).build(),
                ConfigOutputDTO.builder().id(VALID_CONFIG_ID_2).build()
        );

        mockWebClientForReagents(reagents);
        when(configService.getConfigsByIds(anyList())).thenReturn(configs);

        // Act
        InstrumentOutputDTO result = instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, "Ready", "Reason");

        // Assert
        assertNotNull(result);
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void changeInstrumentMode_WithInvalidId_ShouldReturnNull() {
        // Arrange
        mockSecurityContext(VALID_USER_ID);
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.empty());

        // Act
        InstrumentOutputDTO result = instrumentService.changeInstrumentMode(VALID_INSTRUMENT_ID, "Maintenance", "Reason");

        // Assert
        assertNull(result);
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    // ===== DELETE INSTRUMENT TESTS =====

    @Test
    void deleteInstrument_WithValidId_ShouldSoftDeleteAndReturnTrue() {
        // Arrange
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.of(testInstrument));
        when(instrumentRepository.save(any(Instrument.class))).thenReturn(testInstrument);

        // Act
        boolean result = instrumentService.deleteInstrument(VALID_INSTRUMENT_ID);

        // Assert
        assertTrue(result);
        verify(instrumentRepository, times(1)).save(any(Instrument.class));
    }

    @Test
    void deleteInstrument_WithInvalidId_ShouldReturnFalse() {
        // Arrange
        when(instrumentRepository.findByIdAndIsDeletedFalse(VALID_INSTRUMENT_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = instrumentService.deleteInstrument(VALID_INSTRUMENT_ID);

        // Assert
        assertFalse(result);
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }

    @Test
    void deleteInstrument_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> instrumentService.deleteInstrument(invalidId));
        verify(instrumentRepository, never()).save(any(Instrument.class));
    }
}
