package service;

import dao.HabilidadeDAO;
import model.Habilidade;

import java.util.List;

public class HabilidadeService {

    private HabilidadeDAO habilidadeDAO = new HabilidadeDAO();

    public Habilidade salvar(Habilidade habilidade) {
        return habilidadeDAO.atualizar(habilidade);
    }

    public void excluir(Habilidade habilidade) {
        if (habilidade.getId() != null) {
            habilidadeDAO.softDelete(habilidade);
        }
    }

    public List<Habilidade> listarTodos() {
        return habilidadeDAO.buscarTodos();
    }

    public Habilidade buscarPorId(Long id) {
        return habilidadeDAO.buscarPorId(id);
    }

    
    public List<Habilidade> buscarComFiltrosEPaginacao(String nome, String status, int inicio, int maximo) {
        return habilidadeDAO.buscarComFiltrosEPaginacao(nome, status, inicio, maximo);
    }

    public long contarComFiltros(String nome, String status) {
        return habilidadeDAO.contarComFiltros(nome, status);
    }
}
