package gridwise.repository;

import gridwise.exception.PenyimpananException;
import gridwise.model.Simulasi;
import java.util.List;

public interface SimulasiRepository {
    void simpan(Simulasi s) throws PenyimpananException;
    List<Simulasi> ambilSemua() throws PenyimpananException;
    Simulasi cariById(int id) throws PenyimpananException;
}