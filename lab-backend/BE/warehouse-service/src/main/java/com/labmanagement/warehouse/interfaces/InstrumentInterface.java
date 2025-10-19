package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;

import java.util.List;

public interface InstrumentInterface {
    InstrumentOutputDTO createInstrument(InstrumentInputDTO instrument);
    List<InstrumentOutputDTO> getAllInstruments();
    InstrumentOutputDTO getInstrumentById(String id);
    InstrumentOutputDTO updateInstrument(String id, InstrumentUpdateInputDTO instrument);
    boolean deleteInstrument(String id);
}
