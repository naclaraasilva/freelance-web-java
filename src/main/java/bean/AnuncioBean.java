package bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import model.Anuncio;
import model.Usuario;
import service.AnuncioService;
import service.UsuarioService;

@Named("anuncioBean")
@SessionScoped
public class AnuncioBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private AnuncioService anuncioService = new AnuncioService();
    private UsuarioService usuarioService = new UsuarioService();

    private List<Anuncio> anuncios = new ArrayList<>();
    private List<Usuario> usuarios = new ArrayList<>();
    private Anuncio anuncio;
    
    private String filtroTitulo;
    private BigDecimal filtroValorMin;
    private BigDecimal filtroValorMax;

    // Variáveis de Controle da SPA e Paginação
    private String abaAtiva = "lista";
    private int paginaAtual = 1;
    private final int registrosPorPagina = 5;

    @PostConstruct
    public void init() {
    	anuncio = new Anuncio();
        try {
            // Inicializa as listas uma única vez na criação do Bean
            anuncios = anuncioService.listarTodos();
            usuarios = usuarioService.listarTodos();
        } catch (Exception e) {
            anuncios = new ArrayList<>();
            usuarios = new ArrayList<>();
        }
    }

    public void carregarAnuncios() {
    	try {
            anuncios = anuncioService.listarTodos();
            if (anuncios == null) anuncios = new ArrayList<>();
            
            if (usuarios == null || usuarios.isEmpty()) {
                usuarios = usuarioService.listarTodos();
            }
        } catch (Exception e) {
            anuncios = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR,
                "Erro de Sistema", "Erro ao carregar dados: " + e.getMessage());
        }
    }

    public void novoAnuncio() {
        anuncio = new Anuncio();
        this.abaAtiva = "cadastro";
    }

    public void pesquisar() {
        try {
         
            this.paginaAtual = 1;
            
            anuncios = anuncioService.buscarPorTitulo(filtroTitulo);
            if (anuncios == null) anuncios = new ArrayList<>();
            
      
            if (filtroValorMin != null || filtroValorMax != null) {
                List<Anuncio> filtrados = new ArrayList<>();
                for (Anuncio a : anuncios) {
                    boolean atendeMin = (filtroValorMin == null) || (a.getValor() != null && a.getValor().compareTo(filtroValorMin) >= 0);
                    boolean atendeMax = (filtroValorMax == null) || (a.getValor() != null && a.getValor().compareTo(filtroValorMax) <= 0);
                    if (atendeMin && atendeMax) {
                        filtrados.add(a);
                    }
                }
                anuncios = filtrados;
            }
        } catch (Exception e) {
            anuncios = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR,
                "Erro de Sistema", "Erro ao pesquisar: " + e.getMessage());
        }
    }

    public void limparFiltros() {
        this.filtroTitulo = "";
        this.filtroValorMin = null;
        this.filtroValorMax = null;
        this.paginaAtual = 1;
        carregarAnuncios();
    }

    public void salvar() {
    	try {
            if (anuncio.getId() != null && anuncio.getId().equals(0L)) {
                anuncio.setId(null);
            }
            // TRAVA DE SEGURANÇA DE REGRA DE NEGÓCIO
            if (anuncio.getUsuario() != null && !anuncio.getUsuario().getAtivo()) {
                adicionarMsg(FacesMessage.SEVERITY_ERROR, 
                    "Operação Recusada", "Usuários marcados como INATIVOS não possuem permissão para registrar anúncios.");
                return;
            }

            anuncio = anuncioService.salvar(anuncio);
            carregarAnuncios();
            novoAnuncio();
            this.abaAtiva = "lista"; 
            adicionarMsg(FacesMessage.SEVERITY_INFO,
                "Aviso de Sistema", "Anúncio salvo com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR,
                "Erro de Sistema", "Erro ao salvar: " + e.getMessage());
        }
    }

    public void editar(Anuncio a) {
        this.anuncio = a;
        this.abaAtiva = "cadastro";
    }

    public void remover(Anuncio a) {
        try {
            anuncioService.excluir(a);
            carregarAnuncios();
       
            if (getAnunciosPagina().isEmpty() && paginaAtual > 1) {
                paginaAtual--;
            }
            adicionarMsg(FacesMessage.SEVERITY_INFO,
                "Aviso de Sistema", "Anúncio excluído com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR,
                "Erro de Sistema", "Erro ao excluir: " + e.getMessage());
        }
    }
    
    public void visualizar(Anuncio a) {
        this.anuncio = a;
        this.abaAtiva = "visualizar";
    }
    
    public void voltarLista() {
        this.abaAtiva = "lista";
        pesquisar();
    }
    
    public void atualizarListaUsuarios() {
        try {
            this.usuarios = usuarioService.listarTodos();
        } catch (Exception e) {
            this.usuarios = new ArrayList<>();
        }
    }


    public List<Anuncio> getAnunciosPagina() {
        if (anuncios == null || anuncios.isEmpty()) {
            return new ArrayList<>();
        }
        int inicio = (paginaAtual - 1) * registrosPorPagina;
        int fim = Math.min(inicio + registrosPorPagina, anuncios.size());
        
     
        if (inicio > anuncios.size() || inicio < 0) {
            this.paginaAtual = 1;
            inicio = 0;
            fim = Math.min(registrosPorPagina, anuncios.size());
        }
        return anuncios.subList(inicio, fim);
    }

    public int getTotalPaginas() {
        if (anuncios == null || anuncios.isEmpty()) return 1;
        return (int) Math.ceil((double) anuncios.size() / registrosPorPagina);
    }

    public void proximaPagina() {
        if (paginaAtual < getTotalPaginas()) {
            paginaAtual++;
        }
    }

    public void paginaAnterior() {
        if (paginaAtual > 1) {
            paginaAtual--;
        }
    }

    private void adicionarMsg(FacesMessage.Severity prioridade, String rotulo, String detalhe) {
        FacesContext.getCurrentInstance()
            .addMessage(null, new FacesMessage(prioridade, rotulo, detalhe));
    }

    public List<Anuncio> getAnuncios()          { return anuncios; }
    public List<Usuario> getUsuarios()          { return usuarios; }
    public Anuncio getAnuncio()                 { return anuncio; }
    public void setAnuncio(Anuncio a)           { this.anuncio = a; }
    public String getFiltroTitulo()             { return filtroTitulo; }
    public void setFiltroTitulo(String f)       { this.filtroTitulo = f; }
    
    public BigDecimal getFiltroValorMin()       { return filtroValorMin; }
    public void setFiltroValorMin(BigDecimal f) { this.filtroValorMin = f; }
    public BigDecimal getFiltroValorMax()       { return filtroValorMax; }
    public void setFiltroValorMax(BigDecimal f) { this.filtroValorMax = f; }

    public String getAbaAtiva()                 { return abaAtiva; }
    public void setAbaAtiva(String aba)         { this.abaAtiva = aba; }
    public int getPaginaAtual()                 { return paginaAtual; }
    public void setPaginaAtual(int p)           { this.paginaAtual = p; }
}
