package dev.pedrovbb.controladorpagamentos.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Metadados de arquivos OFX importados.
 */
@Entity
@Table(name = "ofx_file")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OFXFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String filename;
    private String checksum;
    private Long size;

    private LocalDateTime importedAt = LocalDateTime.now();

    /** UPLOADED, PARSED, ERROR */
    private String status;

    private String parserVersion;
}
