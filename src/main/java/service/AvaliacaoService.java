package service;

import dao.AvaliacaoDAO;
import model.Avaliacao;

import java.util.List;

public class AvaliacaoService {

    private AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();

    public Avaliacao salvar(Avaliacao avaliacao) {
        return avaliacaoDAO.atualizar(avaliacao);
    }

    public void excluir(Avaliacao avaliacao) {
        if (avaliacao.getId() != null)
            avaliacaoDAO.softDeleteToggle(avaliacao);
    }

    public List<Avaliacao> listarTodos() {
        return avaliacaoDAO.buscarTodos();
    }

    public Avaliacao buscarPorCandidatura(Long candidaturaId) {
        return avaliacaoDAO.buscarPorCandidatura(candidaturaId);
    }

    public Avaliacao buscarPorId(Long id) {
        return avaliacaoDAO.buscarPorId(id);
    }

    public List<Avaliacao> buscarComFiltrosEPaginacao(String comentario, Integer nota, String status, int inicio, int maximo) {
        return avaliacaoDAO.buscarComFiltrosEPaginacao(comentario, nota, status, inicio, maximo);
    }

    public long contarComFiltros(String comentario, Integer nota, String status) {
        return avaliacaoDAO.contarComFiltros(comentario, nota, status);
    }
}
