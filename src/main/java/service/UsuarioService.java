package service;

import dao.UsuarioDAO;
import model.Usuario;

import java.util.List;

public class UsuarioService {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario salvar(Usuario usuario) {
        return usuarioDAO.atualizar(usuario);
    }

    public void excluir(Usuario usuario) {
        if (usuario.getId() != null)
            usuarioDAO.remover(usuario.getId());
    }

    public List<Usuario> listarTodos() {
        return usuarioDAO.buscarTodos();
    }

    public List<Usuario> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return listarTodos();
        }
        return usuarioDAO.buscarPorNome(nome);
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioDAO.buscarPorEmail(email);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioDAO.buscarPorId(id);
    }
}
