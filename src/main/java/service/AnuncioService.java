package service;

import dao.AnuncioDAO;
import model.Anuncio;

import java.util.List;

public class AnuncioService {

    private AnuncioDAO anuncioDAO = new AnuncioDAO();

    public Anuncio salvar(Anuncio anuncio) {
        return anuncioDAO.atualizar(anuncio);
    }

    public void excluir(Anuncio anuncio) {
        if (anuncio.getId() != null)
            anuncioDAO.remover(anuncio.getId());
    }

    public List<Anuncio> listarTodos() {
        return anuncioDAO.buscarTodos();
    }

    public List<Anuncio> listarAtivos() {
        return anuncioDAO.buscarAnunciosAtivos();
    }

    public List<Anuncio> buscarPorTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return listarTodos();
        }
        return anuncioDAO.buscarPorTitulo(titulo);
    }

    public List<Anuncio> buscarPorUsuario(Long usuarioId) {
        return anuncioDAO.buscarPorUsuario(usuarioId);
    }

    public Anuncio buscarPorId(Long id) {
        return anuncioDAO.buscarPorId(id);
    }
}
