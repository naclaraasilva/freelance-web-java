package dao;

import util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;

public class DashboardDAO {

    public Long countUsuarios(String filtroTempo) {
        return executeCountQuery("SELECT COUNT(u) FROM Usuario u", "u.dataCadastro", filtroTempo);
    }

    public Long countAnuncios(String filtroTempo) {
        return executeCountQuery("SELECT COUNT(a) FROM Anuncio a", "a.dataPublicacao", filtroTempo);
    }

    public Long countCandidaturas(String filtroTempo) {
        return executeCountQuery("SELECT COUNT(c) FROM Candidatura c", "c.dataCandidatura", filtroTempo);
    }

    public Long countAvaliacoes(String filtroTempo) {
        return executeCountQuery("SELECT COUNT(a) FROM Avaliacao a", "a.dataAvaliacao", filtroTempo);
    }

    public Long countHabilidades() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(h) FROM Habilidade h", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    private Long executeCountQuery(String baseQuery, String dateField, String filtroTempo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(baseQuery);
            LocalDateTime startDate = null;

            if ("mes".equals(filtroTempo)) {
                startDate = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay();
                jpql.append(" WHERE ").append(dateField).append(" >= :startDate");
            } else if ("semana".equals(filtroTempo)) {
                startDate = LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
                jpql.append(" WHERE ").append(dateField).append(" >= :startDate");
            }

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
            if (startDate != null) {
                query.setParameter("startDate", startDate);
            }
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
