package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.dto.ReagentUpdateInputDTO;
import org.springframework.data.domain.Page;
import java.util.List;


public interface ReagentInterface {

    ReagentOutputDTO createReagent(ReagentInputDTO data);
    Page<ReagentOutputDTO> getAllReagents();
    ReagentOutputDTO getReagentById(String id);
    ReagentOutputDTO getReagentByCode(String code);
    ReagentOutputDTO updateReagent(String id, ReagentUpdateInputDTO data);
    boolean deleteReagent(String id);
    List<ReagentOutputDTO> getReagentsByIds(List<String> ids);
    Page<ReagentOutputDTO> searchAndSortReagents(String searchTerm, String sortBy, String sortDirection, int page, int size);

}
