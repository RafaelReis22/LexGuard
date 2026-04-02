package br.com.lexguard.infraestrutura;

import br.com.lexguard.dominio.modelo.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RepositorioDocumento extends JpaRepository<Documento, UUID>, RevisionRepository<Documento, UUID, Integer> {
    // 1. O JpaRepository vai fazer os inserts e updates "vivos".
    // 2. O RevisionRepository ganha o superpoder "Máquina do Tempo" buscando os fantasmas.
}
