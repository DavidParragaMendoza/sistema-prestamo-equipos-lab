package com.lab.prestamo_equipos_backend.adapters.out.persistence;

import com.lab.prestamo_equipos_backend.domain.FiltroSolicitudes;
import com.lab.prestamo_equipos_backend.domain.SolicitudPrestamo;
import com.lab.prestamo_equipos_backend.ports.out.SolicitudPrestamoRepositoryPort;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SolicitudPrestamoPersistenceAdapter implements SolicitudPrestamoRepositoryPort {

    private final SpringDataSolicitudPrestamoRepository jpaRepo;

    public SolicitudPrestamoPersistenceAdapter(SpringDataSolicitudPrestamoRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    @Transactional
    public SolicitudPrestamo guardar(SolicitudPrestamo solicitud) {
        var guardada = jpaRepo.saveAndFlush(PersistenceMapper.toEntity(solicitud));
        return PersistenceMapper.toDomain(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SolicitudPrestamo> buscarPorId(UUID id) {
        return jpaRepo.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudPrestamo> buscarPorUnidadId(UUID unidadId) {
        return jpaRepo.findByUnidadId(unidadId).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudPrestamo> buscarPorSolicitante(String solicitanteUsername) {
        return jpaRepo.findBySolicitanteUsernameOrderByCreadaEnDesc(solicitanteUsername).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudPrestamo> buscarConFiltros(FiltroSolicitudes filtro) {
        Specification<SolicitudPrestamoEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtro != null) {
                if (filtro.estado() != null) {
                    predicates.add(cb.equal(root.get("estado"), filtro.estado().name()));
                }
                if (filtro.unidadId() != null) {
                    predicates.add(cb.equal(root.get("unidadId"), filtro.unidadId()));
                }
                if (filtro.solicitanteUsername() != null && !filtro.solicitanteUsername().isBlank()) {
                    predicates.add(cb.equal(root.get("solicitanteUsername"), filtro.solicitanteUsername()));
                }
                if (filtro.desde() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("fin"), filtro.desde()));
                }
                if (filtro.hasta() != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("inicio"), filtro.hasta()));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return jpaRepo.findAll(spec, Sort.by(Sort.Direction.DESC, "creadaEn")).stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }
}
