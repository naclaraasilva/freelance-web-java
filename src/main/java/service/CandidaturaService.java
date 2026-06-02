package service;

import dao.CandidaturaDAO;
import model.Candidatura;
import model.StatusCandidatura;

import java.util.List;

public class CandidaturaService {

    private CandidaturaDAO candidaturaDAO = new CandidaturaDAO();

    public Candidatura salvar(Candidatura candidatura) {
        return candidaturaDAO.atualizar(candidatura);
    }

    public void excluir(Candidatura candidatura) {
        if (candidatura.getId() != null)
            candidaturaDAO.remover(candidatura.getId());
    }

    public List<Candidatura> listarTodos() {
        return candidaturaDAO.buscarTodos();
    }

    public List<Candidatura> buscarPorAnuncio(Long anuncioId) {
        return candidaturaDAO.buscarPorAnuncio(anuncioId);
    }

    public List<Candidatura> buscarPorUsuario(Long usuarioId) {
        return candidaturaDAO.buscarPorUsuario(usuarioId);
    }

    public List<Candidatura> buscarPorStatus(StatusCandidatura status) {
        return candidaturaDAO.buscarPorStatus(status);
    }

    public Candidatura buscarPorId(Long id) {
        return candidaturaDAO.buscarPorId(id);
    }
}
