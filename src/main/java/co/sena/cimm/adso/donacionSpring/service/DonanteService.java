package co.sena.cimm.adso.donacionSpring.service;

import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonanteResponse;

import java.util.List;

public interface DonanteService {
    
    DonanteResponse registrar(DonanteRequest request);
    
    List<DonanteResponse> listarTodos();
    
    DonanteResponse buscarPorId(Long idDonante);
    
    DonanteResponse actualizar(Long idDonante, DonanteRequest request);
    
    void eliminar(Long idDonante);
}