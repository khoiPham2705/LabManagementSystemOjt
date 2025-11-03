package com.labmanagement.instrument.interfaces;

import com.labmanagement.instrument.dto.CatalogNumberOutputDTO;


import java.util.List;

public interface CatalogNumberInterface {
    List<CatalogNumberOutputDTO> getAllCatalogNumber();

    CatalogNumberOutputDTO getCatalogNumberById(String id);
    
}
