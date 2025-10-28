package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import java.util.List;

import org.springframework.data.domain.Page;

public interface ConfigInterface {


    ConfigOutputDTO createConfig(ConfigInputDTO input);

    
    Page<ConfigOutputDTO> getAllConfigs();

    ConfigOutputDTO getConfigById(String id);

    ConfigOutputDTO updateConfig(String id, ConfigUpdateInputDTO input);

    boolean deleteConfig(String id);

    Page<ConfigOutputDTO> searchAndSortConfigs(String searchTerm, String sortBy, String sortDirection, int page, int size);

    List<ConfigOutputDTO> getConfigsByIds(List<String> ids);
}
