package com.carnitas.api.facturacion.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "secuencia_factura")
public class SecuenciaFactura {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "ultimo_numero", nullable = false)
    private Long ultimoNumero;

    protected SecuenciaFactura() {}

    public Integer getId() { return id; }
    public Long getUltimoNumero() { return ultimoNumero; }
}
