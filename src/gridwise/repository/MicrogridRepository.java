package gridwise.repository;

import gridwise.exception.PenyimpananException;
import gridwise.model.Microgrid;

public interface MicrogridRepository {
    Microgrid muat() throws PenyimpananException;
    void simpan(Microgrid mg) throws PenyimpananException;
}