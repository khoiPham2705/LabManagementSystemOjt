package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.repository.ConfigRepository;
import com.labmanagement.warehouse.util.ConfigValidationException;
import com.labmanagement.warehouse.util.GatewayUserUtil;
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

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConfigServiceTest {

    @Mock
    private ConfigRepository configRepository;

    @InjectMocks
    private ConfigService configService;

    private Config testConfig;
    private final String VALID_CONFIG_ID = "507f1f77bcf86cd799439011";
    private final String VALID_USER_ID = "507f1f77bcf86cd799439012";

    @BeforeEach
    void setUp() {
        testConfig = Config.builder()
                .id(VALID_CONFIG_ID)
                .configCode("CON-0001")
                .name("Test Config")
                .description("Test Description")
                .value("Test Value")
                .createdAt(new Date())
                .updatedAt(new Date())
                .createdBy(VALID_USER_ID)
                .updatedBy(VALID_USER_ID)
                .isDeleted(false)
                .build();
    }

    // ===== CREATE CONFIG TESTS =====

    @Test
    void createConfig_WithValidInput_ShouldReturnConfigOutputDTO() {
        // Arrange
        ConfigInputDTO inputDTO = new ConfigInputDTO();
        inputDTO.setName("New Config");
        inputDTO.setDescription("New Description");
        inputDTO.setValue("New Value");

        Config savedConfig = Config.builder()
                .id(VALID_CONFIG_ID)
                .configCode("CON-0002")
                .name("New Config")
                .description("New Description")
                .value("New Value")
                .createdBy(VALID_USER_ID)
                .updatedBy(VALID_USER_ID)
                .isDeleted(false)
                .build();

        when(configRepository.findByNameAndIsDeletedFalse("New Config")).thenReturn(Optional.empty());
        when(configRepository.count()).thenReturn(1L);
        when(configRepository.save(any(Config.class))).thenReturn(savedConfig);

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act
            ConfigOutputDTO result = configService.createConfig(inputDTO);

            // Assert
            assertNotNull(result);
            assertEquals(VALID_CONFIG_ID, result.getId());
            assertEquals("CON-0002", result.getConfigCode());
            assertEquals("New Config", result.getName());
            assertEquals("New Description", result.getDescription());
            assertEquals("New Value", result.getValue());
            verify(configRepository, times(1)).save(any(Config.class));
        }
    }

    @Test
    void createConfig_WithMissingName_ShouldThrowValidationException() {
        // Arrange
        ConfigInputDTO inputDTO = new ConfigInputDTO();
        inputDTO.setName("");
        inputDTO.setDescription("Description");
        inputDTO.setValue("Value");

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                    () -> configService.createConfig(inputDTO));
            assertTrue(exception.getErrors().containsKey("name"));
            verify(configRepository, never()).save(any(Config.class));
        }
    }

    @Test
    void createConfig_WithMissingDescription_ShouldThrowValidationException() {
        // Arrange
        ConfigInputDTO inputDTO = new ConfigInputDTO();
        inputDTO.setName("Config Name");
        inputDTO.setDescription("");
        inputDTO.setValue("Value");

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                    () -> configService.createConfig(inputDTO));
            assertTrue(exception.getErrors().containsKey("description"));
            verify(configRepository, never()).save(any(Config.class));
        }
    }

    @Test
    void createConfig_WithMissingValue_ShouldThrowValidationException() {
        // Arrange
        ConfigInputDTO inputDTO = new ConfigInputDTO();
        inputDTO.setName("Config Name");
        inputDTO.setDescription("Description");
        inputDTO.setValue("");

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                    () -> configService.createConfig(inputDTO));
            assertTrue(exception.getErrors().containsKey("value"));
            verify(configRepository, never()).save(any(Config.class));
        }
    }

    @Test
    void createConfig_WithDuplicateName_ShouldThrowValidationException() {
        // Arrange
        ConfigInputDTO inputDTO = new ConfigInputDTO();
        inputDTO.setName("Test Config");
        inputDTO.setDescription("Description");
        inputDTO.setValue("Value");

        when(configRepository.findByNameAndIsDeletedFalse("Test Config")).thenReturn(Optional.of(testConfig));

        try (MockedStatic<GatewayUserUtil> mockedStatic = mockStatic(GatewayUserUtil.class)) {
            mockedStatic.when(GatewayUserUtil::getCurrentUserId).thenReturn(VALID_USER_ID);

            // Act & Assert
            ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                    () -> configService.createConfig(inputDTO));
            assertTrue(exception.getErrors().containsKey("name"));
            assertTrue(exception.getErrors().get("name").contains("already existed"));
            verify(configRepository, never()).save(any(Config.class));
        }
    }

    // ===== GET CONFIG BY ID TESTS =====

    @Test
    void getConfigById_WithValidId_ShouldReturnConfigOutputDTO() {
        // Arrange
        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));

        // Act
        ConfigOutputDTO result = configService.getConfigById(VALID_CONFIG_ID);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_CONFIG_ID, result.getId());
        assertEquals("Test Config", result.getName());
        verify(configRepository, times(1)).findByIdAndIsDeletedFalse(VALID_CONFIG_ID);
    }

    @Test
    void getConfigById_WithInvalidId_ShouldThrowIllegalArgumentException() {
        // Arrange
        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> configService.getConfigById(VALID_CONFIG_ID));
        assertTrue(exception.getMessage().contains("Configuration not found"));
        verify(configRepository, times(1)).findByIdAndIsDeletedFalse(VALID_CONFIG_ID);
    }

    @Test
    void getConfigById_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> configService.getConfigById(invalidId));
        verify(configRepository, never()).findByIdAndIsDeletedFalse(anyString());
    }

    // ===== GET CONFIG BY CODE TESTS =====

    @Test
    void getConfigByCode_WithValidCode_ShouldReturnConfigOutputDTO() {
        // Arrange
        when(configRepository.findByConfigCodeAndIsDeletedFalse("CON-0001")).thenReturn(testConfig);

        // Act
        ConfigOutputDTO result = configService.getConfigByCode("CON-0001");

        // Assert
        assertNotNull(result);
        assertEquals("CON-0001", result.getConfigCode());
        assertEquals("Test Config", result.getName());
        verify(configRepository, times(1)).findByConfigCodeAndIsDeletedFalse("CON-0001");
    }

    @Test
    void getConfigByCode_WithInvalidCode_ShouldThrowIllegalArgumentException() {
        // Arrange
        when(configRepository.findByConfigCodeAndIsDeletedFalse("INVALID-CODE")).thenReturn(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> configService.getConfigByCode("INVALID-CODE"));
        assertTrue(exception.getMessage().contains("Configuration not found with Code"));
        verify(configRepository, times(1)).findByConfigCodeAndIsDeletedFalse("INVALID-CODE");
    }

    @Test
    void getConfigByCode_WithNullCode_ShouldThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> configService.getConfigByCode(null));
        assertTrue(exception.getMessage().contains("code must not be null or empty"));
        verify(configRepository, never()).findByConfigCodeAndIsDeletedFalse(anyString());
    }

    @Test
    void getConfigByCode_WithEmptyCode_ShouldThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> configService.getConfigByCode(""));
        assertTrue(exception.getMessage().contains("code must not be null or empty"));
        verify(configRepository, never()).findByConfigCodeAndIsDeletedFalse(anyString());
    }

    // ===== GET ALL CONFIGS TESTS =====

    @Test
    void getAllConfigs_ShouldReturnPagedResults() {
        // Arrange
        List<Config> configs = Arrays.asList(testConfig);
        Page<Config> configPage = new PageImpl<>(configs, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);
        when(configRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(configPage);

        // Act
        Page<ConfigOutputDTO> result = configService.getAllConfigs();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Config", result.getContent().get(0).getName());
        verify(configRepository, times(1)).findByIsDeletedFalse(any(PageRequest.class));
    }

    // ===== SEARCH AND SORT CONFIGS TESTS =====

    @Test
    void searchAndSortConfigs_WithSearchTerm_ShouldReturnMatchedConfigs() {
        // Arrange
        List<Config> configs = Arrays.asList(testConfig);
        Page<Config> configPage = new PageImpl<>(configs, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);
        when(configRepository.searchActiveConfig(eq("Test"), any(PageRequest.class))).thenReturn(configPage);

        // Act
        Page<ConfigOutputDTO> result = configService.searchAndSortConfigs("Test", "createdAt", "desc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(configRepository, times(1)).searchActiveConfig(eq("Test"), any(PageRequest.class));
    }

    @Test
    void searchAndSortConfigs_WithoutSearchTerm_ShouldReturnAllConfigs() {
        // Arrange
        List<Config> configs = Arrays.asList(testConfig);
        Page<Config> configPage = new PageImpl<>(configs, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")), 1);
        when(configRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(configPage);

        // Act
        Page<ConfigOutputDTO> result = configService.searchAndSortConfigs(null, "createdAt", "desc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(configRepository, times(1)).findByIsDeletedFalse(any(PageRequest.class));
    }

    @Test
    void searchAndSortConfigs_WithAscendingSort_ShouldSortAscending() {
        // Arrange
        List<Config> configs = Arrays.asList(testConfig);
        Page<Config> configPage = new PageImpl<>(configs, PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")), 1);
        when(configRepository.findByIsDeletedFalse(any(PageRequest.class))).thenReturn(configPage);

        // Act
        Page<ConfigOutputDTO> result = configService.searchAndSortConfigs(null, "name", "asc", 0, 10);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(configRepository, times(1)).findByIsDeletedFalse(any(PageRequest.class));
    }

    // ===== UPDATE CONFIG TESTS =====

    @Test
    void updateConfig_WithValidNameChange_ShouldUpdateConfig() {
        // Arrange
        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        updateDTO.setName("Updated Config");

        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));
        when(configRepository.findByNameAndIdNotAndIsDeletedFalse("Updated Config", VALID_CONFIG_ID)).thenReturn(Optional.empty());
        when(configRepository.save(any(Config.class))).thenReturn(testConfig);

        // Act
        ConfigOutputDTO result = configService.updateConfig(VALID_CONFIG_ID, updateDTO);

        // Assert
        assertNotNull(result);
        verify(configRepository, times(1)).save(any(Config.class));
    }

    @Test
    void updateConfig_WithValidDescriptionChange_ShouldUpdateConfig() {
        // Arrange
        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        updateDTO.setDescription("Updated Description");

        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));
        when(configRepository.save(any(Config.class))).thenReturn(testConfig);

        // Act
        ConfigOutputDTO result = configService.updateConfig(VALID_CONFIG_ID, updateDTO);

        // Assert
        assertNotNull(result);
        verify(configRepository, times(1)).save(any(Config.class));
    }

    @Test
    void updateConfig_WithValidValueChange_ShouldUpdateConfig() {
        // Arrange
        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        updateDTO.setValue("Updated Value");

        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));
        when(configRepository.save(any(Config.class))).thenReturn(testConfig);

        // Act
        ConfigOutputDTO result = configService.updateConfig(VALID_CONFIG_ID, updateDTO);

        // Assert
        assertNotNull(result);
        verify(configRepository, times(1)).save(any(Config.class));
    }

    @Test
    void updateConfig_WithNoFieldsProvided_ShouldThrowValidationException() {
        // Arrange
        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));

        // Act & Assert
        ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                () -> configService.updateConfig(VALID_CONFIG_ID, updateDTO));
        assertTrue(exception.getErrors().containsKey("general"));
        assertTrue(exception.getErrors().get("general").contains("Nothing to update"));
        verify(configRepository, never()).save(any(Config.class));
    }

    @Test
    void updateConfig_WithDuplicateName_ShouldThrowValidationException() {
        // Arrange
        Config existingConfig = Config.builder()
                .id("507f1f77bcf86cd799439099")
                .name("Existing Config")
                .build();

        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        updateDTO.setName("Existing Config");

        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));
        when(configRepository.findByNameAndIdNotAndIsDeletedFalse("Existing Config", VALID_CONFIG_ID))
                .thenReturn(Optional.of(existingConfig));

        // Act & Assert
        ConfigValidationException exception = assertThrows(ConfigValidationException.class,
                () -> configService.updateConfig(VALID_CONFIG_ID, updateDTO));
        assertTrue(exception.getErrors().containsKey("name"));
        assertTrue(exception.getErrors().get("name").contains("already existed"));
        verify(configRepository, never()).save(any(Config.class));
    }

    @Test
    void updateConfig_WithInvalidId_ShouldThrowIllegalArgumentException() {
        // Arrange
        ConfigUpdateInputDTO updateDTO = new ConfigUpdateInputDTO();
        updateDTO.setName("Updated Config");
        when(configRepository.findByIdAndIsDeletedFalse(VALID_CONFIG_ID)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> configService.updateConfig(VALID_CONFIG_ID, updateDTO));
        assertTrue(exception.getMessage().contains("Configuration not found"));
        verify(configRepository, never()).save(any(Config.class));
    }

    // ===== DELETE CONFIG TESTS =====

    @Test
    void deleteConfig_WithValidId_ShouldSoftDeleteAndReturnTrue() {
        // Arrange
        when(configRepository.findById(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));
        when(configRepository.save(any(Config.class))).thenReturn(testConfig);

        // Act
        boolean result = configService.deleteConfig(VALID_CONFIG_ID);

        // Assert
        assertTrue(result);
        verify(configRepository, times(1)).save(any(Config.class));
    }

    @Test
    void deleteConfig_WithInvalidId_ShouldReturnFalse() {
        // Arrange
        when(configRepository.findById(VALID_CONFIG_ID)).thenReturn(Optional.empty());

        // Act
        boolean result = configService.deleteConfig(VALID_CONFIG_ID);

        // Assert
        assertFalse(result);
        verify(configRepository, never()).save(any(Config.class));
    }

    @Test
    void deleteConfig_WithAlreadyDeletedConfig_ShouldReturnFalse() {
        // Arrange
        testConfig.setDeleted(true);
        when(configRepository.findById(VALID_CONFIG_ID)).thenReturn(Optional.of(testConfig));

        // Act
        boolean result = configService.deleteConfig(VALID_CONFIG_ID);

        // Assert
        assertFalse(result);
        verify(configRepository, never()).save(any(Config.class));
    }

    @Test
    void deleteConfig_WithInvalidObjectIdFormat_ShouldThrowException() {
        // Arrange
        String invalidId = "invalid-id";

        // Act & Assert
        assertThrows(Exception.class, () -> configService.deleteConfig(invalidId));
        verify(configRepository, never()).save(any(Config.class));
    }

    // ===== GET CONFIGS BY IDS TESTS =====

    @Test
    void getConfigsByIds_WithValidIds_ShouldReturnListOfConfigs() {
        // Arrange
        List<String> ids = Arrays.asList(VALID_CONFIG_ID, "507f1f77bcf86cd799439013");
        List<Config> configs = Arrays.asList(testConfig);
        when(configRepository.findAllByIdInAndIsDeletedFalse(anyList())).thenReturn(configs);

        // Act
        List<ConfigOutputDTO> result = configService.getConfigsByIds(ids);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(configRepository, times(1)).findAllByIdInAndIsDeletedFalse(anyList());
    }

    @Test
    void getConfigsByIds_WithInvalidIds_ShouldReturnEmptyList() {
        // Arrange
        List<String> ids = Arrays.asList("invalid-id", "another-invalid");
        when(configRepository.findAllByIdInAndIsDeletedFalse(anyList())).thenReturn(Arrays.asList());

        // Act
        List<ConfigOutputDTO> result = configService.getConfigsByIds(ids);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getConfigsByIds_WithEmptyList_ShouldReturnEmptyList() {
        // Arrange
        List<String> ids = Arrays.asList();
        when(configRepository.findAllByIdInAndIsDeletedFalse(anyList())).thenReturn(Arrays.asList());

        // Act
        List<ConfigOutputDTO> result = configService.getConfigsByIds(ids);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
