package dao;

import model.Candidatura;
import model.StatusCandidatura;
import util.JPAUtil;

import javax.persistence.EntityManager;
import java.util.List;

public class CandidaturaDAO extends GenericDAO<Candidatura> {

    public CandidaturaDAO() {
        super(Candidatura.class);
    }


    @Override
    public List<Candidatura> buscarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Candidatura c " +
                    "LEFT JOIN FETCH c.usuario " +
                    "LEFT JOIN FETCH c.anuncio",
                    Candidatura.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Candidatura> buscarPorAnuncio(Long anuncioId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Candidatura c " +
                    "LEFT JOIN FETCH c.usuario LEFT JOIN FETCH c.anuncio " +
                    "WHERE c.anuncio.id = :anuncioId",
                    Candidatura.class)
                    .setParameter("anuncioId", anuncioId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Candidatura> buscarPorUsuario(Long usuarioId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Candidatura c " +
                    "LEFT JOIN FETCH c.usuario LEFT JOIN FETCH c.anuncio " +
                    "WHERE c.usuario.id = :usuarioId",
                    Candidatura.class)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Candidatura> buscarPorStatus(StatusCandidatura status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT c FROM Candidatura c " +
                    "LEFT JOIN FETCH c.usuario LEFT JOIN FETCH c.anuncio " +
                    "WHERE c.status = :status",
                    Candidatura.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
