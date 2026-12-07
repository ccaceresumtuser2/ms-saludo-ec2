package com.saludo.mssaludo.repository;

import com.saludo.mssaludo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
}
