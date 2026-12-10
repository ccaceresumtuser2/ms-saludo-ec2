package com.saludo.mssaludo.repository;

import com.saludo.mssaludo.model.Carro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarroRepository extends JpaRepository<Carro, Integer> {
}
