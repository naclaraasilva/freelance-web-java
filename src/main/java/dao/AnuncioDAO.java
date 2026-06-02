package dao;

import model.Anuncio;
import util.JPAUtil;

import javax.persistence.EntityManager;
import java.util.List;

public class AnuncioDAO extends GenericDAO<Anuncio> {

    public AnuncioDAO() {
        super(Anuncio.class);
    }

 
    @Override
    public List<Anuncio> buscarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT a FROM Anuncio a LEFT JOIN FETCH a.usuario",
                    Anuncio.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Anuncio> buscarPorTitulo(String titulo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT a FROM Anuncio a LEFT JOIN FETCH a.usuario " +
                    "WHERE LOWER(a.titulo) LIKE :titulo",
                    Anuncio.class)
                    .setParameter("titulo", "%" + titulo.toLowerCase() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Anuncio> buscarAnunciosAtivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT a FROM Anuncio a LEFT JOIN FETCH a.usuario " +
                    "WHERE a.ativo = true ORDER BY a.dataPublicacao DESC",
                    Anuncio.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Anuncio> buscarPorUsuario(Long usuarioId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT a FROM Anuncio a LEFT JOIN FETCH a.usuario " +
                    "WHERE a.usuario.id = :usuarioId",
                    Anuncio.class)
                    .setParameter("usuarioId", usuarioId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
