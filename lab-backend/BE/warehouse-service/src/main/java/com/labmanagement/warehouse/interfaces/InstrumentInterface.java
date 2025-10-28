package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;


import org.springframework.data.domain.Page;

public interface InstrumentInterface {
    InstrumentOutputDTO createInstrument(InstrumentInputDTO instrument);
    Page<InstrumentOutputDTO> getAllInstruments();
    InstrumentOutputDTO getInstrumentById(String id);
    InstrumentOutputDTO updateInstrument(String id, InstrumentUpdateInputDTO instrument);
    boolean deleteInstrument(String id);
    Page<InstrumentOutputDTO> searchAndSortInstruments(String searchTerm, String sortBy, String sortDirection, int page, int size);
}
