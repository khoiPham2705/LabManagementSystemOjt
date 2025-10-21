package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import java.util.List;

public interface ConfigInterface {


    ConfigOutputDTO createConfig(ConfigInputDTO input);

    
    List<ConfigOutputDTO> getAllConfigs();

    ConfigOutputDTO getConfigById(String id);

    ConfigOutputDTO updateConfig(String id, ConfigUpdateInputDTO input);

    boolean deleteConfig(String id);

    List<ConfigOutputDTO> getConfigsByIds(List<String> ids);
}
