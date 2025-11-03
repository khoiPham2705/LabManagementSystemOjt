package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.LotNumberOutputDTO;


import java.util.List;

public interface LotNumberInterface {
    List<LotNumberOutputDTO> getAllLotNumber();

    LotNumberOutputDTO getLotNumberById(String id);
}
