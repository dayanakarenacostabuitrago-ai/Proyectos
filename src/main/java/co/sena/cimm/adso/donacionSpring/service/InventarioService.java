package co.sena.cimm.adso.donacionSpring.service;

import co.sena.cimm.adso.donacionSpring.dto.response.InventarioResponse;

import java.util.List;

public interface InventarioService {

    List<InventarioResponse> consultarInventario();

    InventarioResponse consultarPorTipoSangre(String tipoSangre);

    void actualizarInventario(String tipoSangre, Integer cantidadMl);
}