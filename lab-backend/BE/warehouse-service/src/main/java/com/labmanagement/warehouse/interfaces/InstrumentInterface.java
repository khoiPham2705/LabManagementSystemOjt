package com.labmanagement.warehouse.interfaces;

import com.labmanagement.warehouse.model.Instrument;
import java.util.List;

public interface InstrumentInterface {
    Instrument createInstrument(Instrument instrument);
    List<Instrument> getAllInstruments();
    Instrument getInstrumentById(String id);
    Instrument updateInstrument(String id, Instrument instrument);
    boolean deleteInstrument(String id);
}
