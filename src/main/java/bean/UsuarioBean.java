package bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import model.Usuario;
import service.UsuarioService;

@Named("usuarioBean")
@SessionScoped
public class UsuarioBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private UsuarioService usuarioService = new UsuarioService();

    private List<Usuario> usuarios = new ArrayList<>();
    private Usuario usuario;
    

    private String filtroNome;
    private String filtroEmail;
    private String filtroStatus = "ATIVO"; 

   
    private String abaAtiva = "lista";
    private int paginaAtual = 1;
    private final int registrosPorPagina = 5;

    @PostConstruct
    public void init() {
        usuario = new Usuario();
        pesquisar();
    }

    public void carregarUsuarios() {
        try {
            usuarios = usuarioService.listarTodos();
            if (usuarios == null) usuarios = new ArrayList<>();
        } catch (Exception e) {
            usuarios = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao sincronizar dados: " + e.getMessage());
        }
    }

    public void novoUsuario() {
        usuario = new Usuario();
        usuario.setAtivo(true);
        this.abaAtiva = "cadastro";
    }

    public void pesquisar() {
        try {
            this.paginaAtual = 1; 
            carregarUsuarios();
            
            List<Usuario> filtrados = new ArrayList<>();
            for (Usuario u : usuarios) {
                boolean atendeNome = (filtroNome == null || filtroNome.trim().isEmpty()) || 
                                     (u.getNome() != null && u.getNome().toLowerCase().contains(filtroNome.toLowerCase().trim()));
                
                boolean atendeEmail = (filtroEmail == null || filtroEmail.trim().isEmpty()) || 
                                      (u.getEmail() != null && u.getEmail().toLowerCase().contains(filtroEmail.toLowerCase().trim()));
                
                boolean atendeStatus = true;
                if ("ATIVO".equals(filtroStatus)) {
                    atendeStatus = u.getAtivo();
                } else if ("INATIVO".equals(filtroStatus)) {
                    atendeStatus = !u.getAtivo();
                }

                if (atendeNome && atendeEmail && atendeStatus) {
                    filtrados.add(u);
                }
            }
            usuarios = filtrados;
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Filtro", e.getMessage());
        }
    }

    public void limparFiltros() {
        this.filtroNome = "";
        this.filtroEmail = "";
        this.filtroStatus = "ATIVO";
        this.paginaAtual = 1;
        pesquisar();
    }

    public void salvar() {
        try {
            if (usuario.getId() != null && usuario.getId().equals(0L)) {
                usuario.setId(null);
            }
            usuario = usuarioService.salvar(usuario);
            
          
            FacesContext context = FacesContext.getCurrentInstance();
            AnuncioBean anuncioBean = context.getApplication().evaluateExpressionGet(context, "#{anuncioBean}", AnuncioBean.class);
            if (anuncioBean != null) {
                anuncioBean.atualizarListaUsuarios();
            }

            pesquisar();
            novoUsuario();
            this.abaAtiva = "lista";
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Registro de usuário atualizado com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro ao Salvar", e.getMessage());
        }
    }

    public void editar(Usuario u) {
        this.usuario = u;
        this.abaAtiva = "cadastro";
    }

    public void remover(Usuario u) {
        try {
            u.setAtivo(false);
            usuarioService.salvar(u);
            
           
            FacesContext context = FacesContext.getCurrentInstance();
            AnuncioBean anuncioBean = context.getApplication().evaluateExpressionGet(context, "#{anuncioBean}", AnuncioBean.class);
            if (anuncioBean != null) {
                anuncioBean.atualizarListaUsuarios();
            }
            
            pesquisar();
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Usuário desativado (Exclusão Lógica) com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível desativar: " + e.getMessage());
        }
    }
    
    public void visualizar(Usuario u) {
        this.usuario = u;
        this.abaAtiva = "visualizar";
    }

    public void voltarLista() {
        this.abaAtiva = "lista";
        pesquisar();
    }


    public List<Usuario> getUsuariosPagina() {
        if (usuarios == null || usuarios.isEmpty()) return new ArrayList<>();
        int inicio = (paginaAtual - 1) * registrosPorPagina;
        int fim = Math.min(inicio + registrosPorPagina, usuarios.size());
        if (inicio > usuarios.size() || inicio < 0) {
            this.paginaAtual = 1;
            inicio = 0;
            fim = Math.min(registrosPorPagina, usuarios.size());
        }
        return usuarios.subList(inicio, fim);
    }

    public int getTotalPaginas() {
        if (usuarios == null || usuarios.isEmpty()) return 1;
        return (int) Math.ceil((double) usuarios.size() / registrosPorPagina);
    }

    public void proximaPagina() { if (paginaAtual < getTotalPaginas()) paginaAtual++; }
    public void paginaAnterior() { if (paginaAtual > 1) paginaAtual--; }

    private void adicionarMsg(FacesMessage.Severity prioridade, String rotulo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(prioridade, rotulo, detalhe));
    }

    // Getters e Setters
    public List<Usuario> getUsuarios() { return usuarios; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario u) { this.usuario = u; }
    public String getFiltroNome() { return filtroNome; }
    public void setFiltroNome(String f) { this.filtroNome = f; }
    public String getFiltroEmail() { return filtroEmail; }
    public void setFiltroEmail(String f) { this.filtroEmail = f; }
    public String getFiltroStatus() { return filtroStatus; }
    public void setFiltroStatus(String f) { this.filtroStatus = f; }
    public String getAbaAtiva() { return abaAtiva; }
    public void setAbaAtiva(String a) { this.abaAtiva = a; }
    public int getPaginaAtual() { return paginaAtual; }
    public void setPaginaAtual(int p) { this.paginaAtual = p; }
}
