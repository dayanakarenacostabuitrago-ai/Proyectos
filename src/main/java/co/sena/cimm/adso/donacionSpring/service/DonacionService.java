package co.sena.cimm.adso.donacionSpring.service;

import co.sena.cimm.adso.donacionSpring.dto.request.DonacionRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonacionResponse;

import java.util.List;

public interface DonacionService {
    
    DonacionResponse registrar(DonacionRequest request);
    
    List<DonacionResponse> listarTodos();
    
    DonacionResponse buscarPorId(Long idDonacion);
    
    List<DonacionResponse> buscarPorDonante(Long idDonante);

    byte[] exportarHistorialPdf();
}