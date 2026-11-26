package com.veterinary.pet.dto;

import java.util.List;

public class VentaCatalogosDTO {

    private List<CatalogoDTO> propietarios;
    private List<ProductoVentaDTO> productos;

    public VentaCatalogosDTO() {
    }

public VentaCatalogosDTO(List<CatalogoDTO> propietarios, List<ProductoVentaDTO> productos) {
        this.propietarios = propietarios;
        this.productos = productos;
    }

    public List<CatalogoDTO> getPropietarios() {
        return propietarios;
    }

    public List<ProductoVentaDTO> getProductos() {
        return productos;
    }

    public void setPropietarios(List<CatalogoDTO> propietarios) {
        this.propietarios = propietarios;
    }
}
