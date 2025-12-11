package dev.pedrovbb.controladorpagamentos.repository;

import dev.pedrovbb.controladorpagamentos.domain.OFXFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OFXFileRepository extends JpaRepository<OFXFile, Long> { }
