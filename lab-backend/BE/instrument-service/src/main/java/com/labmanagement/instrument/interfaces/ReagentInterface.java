package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.dto.ReagentUpdateInputDTO;
import java.util.List;


public interface ReagentInterface {

    ReagentOutputDTO createReagent(ReagentInputDTO data);
    List<ReagentOutputDTO> getAllReagents();
    ReagentOutputDTO getReagentById(String id);
    ReagentOutputDTO getReagentByCode(String code);
    ReagentOutputDTO updateReagent(String id, ReagentUpdateInputDTO data);
    boolean deleteReagent(String id);
    List<ReagentOutputDTO> getReagentsByIds(List<String> ids);
}
