package dao;

import model.Avaliacao;
import util.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

public class AvaliacaoDAO extends GenericDAO<Avaliacao> {

    public AvaliacaoDAO() {
        super(Avaliacao.class);
    }

    // Consulta robusta com filtros e paginação
    public List<Avaliacao> buscarComFiltrosEPaginacao(String comentario, Integer nota, String status, int inicio, int maximo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT av FROM Avaliacao av LEFT JOIN FETCH av.candidatura c LEFT JOIN FETCH c.usuario LEFT JOIN FETCH c.anuncio WHERE 1=1");
            
            if (comentario != null && !comentario.trim().isEmpty()) {
                jpql.append(" AND LOWER(av.comentario) LIKE :comentario");
            }
            if (nota != null) {
                jpql.append(" AND av.nota = :nota");
            }
            if ("ativos".equals(status)) {
                jpql.append(" AND av.ativo = true");
            } else if ("inativos".equals(status)) {
                jpql.append(" AND av.ativo = false");
            }

            jpql.append(" ORDER BY av.dataAvaliacao DESC");

            TypedQuery<Avaliacao> query = em.createQuery(jpql.toString(), Avaliacao.class);

            if (comentario != null && !comentario.trim().isEmpty()) {
                query.setParameter("comentario", "%" + comentario.toLowerCase() + "%");
            }
            if (nota != null) {
                query.setParameter("nota", nota);
            }

            query.setFirstResult(inicio);
            query.setMaxResults(maximo);

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // Conta o total para calcular as páginas dinamicamente
    public long contarComFiltros(String comentario, Integer nota, String status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT COUNT(av) FROM Avaliacao av WHERE 1=1");
            
            if (comentario != null && !comentario.trim().isEmpty()) {
                jpql.append(" AND LOWER(av.comentario) LIKE :comentario");
            }
            if (nota != null) {
                jpql.append(" AND av.nota = :nota");
            }
            if ("ativos".equals(status)) {
                jpql.append(" AND av.ativo = true");
            } else if ("inativos".equals(status)) {
                jpql.append(" AND av.ativo = false");
            }

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);

            if (comentario != null && !comentario.trim().isEmpty()) {
                query.setParameter("comentario", "%" + comentario.toLowerCase() + "%");
            }
            if (nota != null) {
                query.setParameter("nota", nota);
            }

            return query.getSingleResult();
        } finally {
            em.close();
        }
    }

    public void softDeleteToggle(Avaliacao avaliacao) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            avaliacao.setAtivo(!avaliacao.isAtivo());
            em.merge(avaliacao);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // JOIN FETCH candidatura (e os relacionamentos dela) para evitar LazyInitializationException
    @Override
    public List<Avaliacao> buscarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT av FROM Avaliacao av " +
                    "LEFT JOIN FETCH av.candidatura c " +
                    "LEFT JOIN FETCH c.usuario " +
                    "LEFT JOIN FETCH c.anuncio",
                    Avaliacao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Avaliacao buscarPorCandidatura(Long candidaturaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT av FROM Avaliacao av " +
                    "LEFT JOIN FETCH av.candidatura c " +
                    "LEFT JOIN FETCH c.usuario " +
                    "LEFT JOIN FETCH c.anuncio " +
                    "WHERE c.id = :candidaturaId",
                    Avaliacao.class)
                    .setParameter("candidaturaId", candidaturaId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
}
