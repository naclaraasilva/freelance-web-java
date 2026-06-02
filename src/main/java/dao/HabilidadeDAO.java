package dao;

import model.Habilidade;
import service.HabilidadeService;
import util.JPAUtil;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

public class HabilidadeDAO extends GenericDAO<Habilidade> {
	
    public HabilidadeDAO() {
        super(Habilidade.class);
    }

    public void softDelete(Habilidade habilidade) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            habilidade.setAtivo(false);
            em.merge(habilidade);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }


    public List<Habilidade> buscarComFiltrosEPaginacao(String nome, String status, int inicio, int maximo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT h FROM Habilidade h WHERE 1=1");
            
            if (nome != null && !nome.trim().isEmpty()) {
                jpql.append(" AND LOWER(h.nome) LIKE :nome");
            }
            if ("ativos".equals(status)) {
                jpql.append(" AND h.ativo = true");
            } else if ("inativos".equals(status)) {
                jpql.append(" AND h.ativo = false");
            }

    
            jpql.append(" ORDER BY h.nome ASC");

            TypedQuery<Habilidade> query = em.createQuery(jpql.toString(), Habilidade.class);

            if (nome != null && !nome.trim().isEmpty()) {
                query.setParameter("nome", "%" + nome.toLowerCase() + "%");
            }

            query.setFirstResult(inicio);
            query.setMaxResults(maximo);

            return query.getResultList();
        } finally {
            em.close();
        }
    }


    public long contarComFiltros(String nome, String status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT COUNT(h) FROM Habilidade h WHERE 1=1");
            
            if (nome != null && !nome.trim().isEmpty()) {
                jpql.append(" AND LOWER(h.nome) LIKE :nome");
            }
            if ("ativos".equals(status)) {
                jpql.append(" AND h.ativo = true");
            } else if ("inativos".equals(status)) {
                jpql.append(" AND h.ativo = false");
            }

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);

            if (nome != null && !nome.trim().isEmpty()) {
                query.setParameter("nome", "%" + nome.toLowerCase() + "%");
            }

            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
