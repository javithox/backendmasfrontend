package com.example.demo.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idproducto")
    @JsonProperty("idproducto")
    private Long idproducto;

    @Column(name = "nombreproducto", nullable = false, length = 100)
    @JsonProperty("nombreproducto")
    private String nombreproducto;

    @Column(name = "precioproducto", nullable = false, precision = 10, scale = 2)
    @JsonProperty("precioproducto")
    private BigDecimal precioproducto;

    @Column(name = "categoria", length = 50)
    @JsonProperty("categoria")
    private String categoria;

    @Column(name = "imagen_url")
    @JsonProperty("imagen_url")
    private String imagenUrl;

    public Product() {
    }

    public Product(Long idproducto, String nombreproducto, BigDecimal precioproducto, String categoria,
            String imagenUrl) {
        this.idproducto = idproducto;
        this.nombreproducto = nombreproducto;
        this.precioproducto = precioproducto;
        this.categoria = categoria;
        this.imagenUrl = imagenUrl;
    }

    public Long getIdproducto() {
        return idproducto;
    }

    public void setIdproducto(Long idproducto) {
        this.idproducto = idproducto;
    }

    public String getNombreproducto() {
        return nombreproducto;
    }

    public void setNombreproducto(String nombreproducto) {
        this.nombreproducto = nombreproducto;
    }

    public BigDecimal getPrecioproducto() {
        return precioproducto;
    }

    public void setPrecioproducto(BigDecimal precioproducto) {
        this.precioproducto = precioproducto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }
}
