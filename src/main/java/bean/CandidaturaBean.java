package bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import model.Anuncio;
import model.Candidatura;
import model.StatusCandidatura;
import model.Usuario;
import service.AnuncioService;
import service.CandidaturaService;
import service.UsuarioService;

@Named("candidaturaBean")
@SessionScoped
public class CandidaturaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final CandidaturaService candidaturaService = new CandidaturaService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final AnuncioService anuncioService = new AnuncioService();

    private List<Candidatura> candidaturas = new ArrayList<>();
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Anuncio> anuncios = new ArrayList<>();
    private Candidatura candidatura;
    
    private String abaAtiva = "lista"; 
    private String filtroCandidato = "";
    private String filtroAnuncio = "";
    private String filtroSoftDelete = "ativos";

    private int paginaAtual = 1;
    private int registrosPorPagina = 5;

    @PostConstruct
    public void init() {
 
        carregarDadosIniciais();
        this.abaAtiva = "lista";
    }

    public void carregarDadosIniciais() {
        try {
            candidaturas = candidaturaService.listarTodos();
            usuarios = usuarioService.listarTodos();
            anuncios = anuncioService.listarTodos();
            
            if (candidaturas == null) candidaturas = new ArrayList<>();
            if (usuarios == null) usuarios = new ArrayList<>();
            if (anuncios == null) anuncios = new ArrayList<>();
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao carregar dados: " + e.getMessage());
        }
    }

    public void carregarCandidaturas() {
        try {
            candidaturas = candidaturaService.listarTodos();
            if (candidaturas == null) candidaturas = new ArrayList<>();
        } catch (Exception e) {
            candidaturas = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao carregar candidaturas: " + e.getMessage());
        }
    }

    public void pesquisar() {
        try {
            List<Candidatura> listaCompleta = candidaturaService.listarTodos();
            if (listaCompleta == null) listaCompleta = new ArrayList<>();

            final String buscaCandidato = (filtroCandidato != null) ? filtroCandidato.trim().toLowerCase() : "";
            final String buscaAnuncio = (filtroAnuncio != null) ? filtroAnuncio.trim().toLowerCase() : "";

            this.candidaturas = listaCompleta.stream()
                .filter(c -> {
                    boolean bateCandidato = true;
                    boolean bateAnuncio = true;

                    if (!buscaCandidato.isEmpty()) {
                        bateCandidato = c.getUsuario() != null 
                                     && c.getUsuario().getNome() != null 
                                     && c.getUsuario().getNome().toLowerCase().contains(buscaCandidato);
                    }

                    if (!buscaAnuncio.isEmpty()) {
                        bateAnuncio = c.getAnuncio() != null 
                                   && c.getAnuncio().getTitulo() != null 
                                   && c.getAnuncio().getTitulo().toLowerCase().contains(buscaAnuncio);
                    }

                    return bateCandidato && bateAnuncio;
                })
                .collect(Collectors.toList());
            
            this.paginaAtual = 1;

        } catch (Exception e) {
            candidaturas = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao filtrar candidaturas: " + e.getMessage());
        }
    }

    public void limparFiltro() {
        this.filtroCandidato = "";
        this.filtroAnuncio = "";
        this.filtroSoftDelete = "ativos";
        this.paginaAtual = 1;
        carregarCandidaturas();
    }

    public void novaCandidatura() {
        candidatura = new Candidatura();
        candidatura.setUsuario(null); 
        candidatura.setAnuncio(null);  
        candidatura.setStatus(model.StatusCandidatura.PENDENTE);
        
    
        try {
            usuarios = usuarioService.listarTodos();
            anuncios = anuncioService.listarTodos();
        } catch(Exception e) {}
        
        this.abaAtiva = "cadastro";
    }

    public void salvar() {
        try {
      
            if (candidatura.getId() != null && candidatura.getId().equals(0L)) {
                candidatura.setId(null);
            }
            
            if (candidatura.getId() == null) {
                candidatura.setStatus(model.StatusCandidatura.PENDENTE);
            }
            
            candidaturaService.salvar(candidatura);
            carregarCandidaturas();
            
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Candidatura salva com sucesso!");
            this.abaAtiva = "lista"; 
        } catch (Exception e) {
            e.printStackTrace();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao salvar: " + e.getMessage());
            this.abaAtiva = "lista"; 
        }
    }

    public void editar(Candidatura c) {
        this.candidatura = c;
        try {
            usuarios = usuarioService.listarTodos();
            anuncios = anuncioService.listarTodos();
        } catch(Exception e) {}
        this.abaAtiva = "cadastro"; 
    }

    public void visualizar(Candidatura c) {
        this.candidatura = c;
        this.abaAtiva = "visualizar";
    }

    public void voltarLista() {
        this.abaAtiva = "lista";
    }

    public void aprovarCandidatura() {
        try {
            if (candidatura != null && candidatura.getStatus() == model.StatusCandidatura.PENDENTE) {
                candidatura.setStatus(model.StatusCandidatura.APROVADA);
                candidaturaService.salvar(candidatura);
                carregarCandidaturas();
                adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Proposta APROVADA com sucesso!");
            }
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao aprovar: " + e.getMessage());
        }
    }

    public void recusarCandidatura() {
        try {
            if (candidatura != null && candidatura.getStatus() == model.StatusCandidatura.PENDENTE) {
                candidatura.setStatus(model.StatusCandidatura.REJEITADA);
                candidaturaService.salvar(candidatura);
                carregarCandidaturas();
                adicionarMsg(FacesMessage.SEVERITY_WARN, "Aviso de Sistema", "Proposta RECUSADA com sucesso!");
            }
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao recusar: " + e.getMessage());
        }
    }

    public void concluirCandidatura() {
        try {
            if (candidatura != null && candidatura.getStatus() == model.StatusCandidatura.APROVADA) {
                candidatura.setStatus(model.StatusCandidatura.CONCLUIDA);
                candidaturaService.salvar(candidatura);
                carregarCandidaturas();
                adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Proposta CONCLUÍDA com sucesso!");
            }
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao concluir: " + e.getMessage());
        }
    }

    public boolean isStatusEditavel() {
        return candidatura != null && candidatura.getStatus() == model.StatusCandidatura.PENDENTE;
    }

    public boolean isStatusAprovada() {
        return candidatura != null && candidatura.getStatus() == model.StatusCandidatura.APROVADA;
    }

    public void remover(Candidatura c) {
        try {
            candidaturaService.excluir(c);
            carregarCandidaturas();
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Estado da candidatura alterado!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao alterar estado: " + e.getMessage());
        }
    }

    public int getTotalPaginas() {
        double totalRegistros = candidaturas.size();
        return (int) Math.ceil(totalRegistros / registrosPorPagina);
    }

    public void proximaPagina() {
        if (paginaAtual < getTotalPaginas()) paginaAtual++;
    }

    public void paginaAnterior() {
        if (paginaAtual > 1) paginaAtual--;
    }

    public StatusCandidatura[] getStatusDisponiveis() {
        return StatusCandidatura.values();
    }

    private void adicionarMsg(FacesMessage.Severity prioridade, String rotulo, String detalhe) {
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getFlash().setKeepMessages(true);
        context.addMessage(null, new FacesMessage(prioridade, rotulo, detalhe));
    }

    // Getters e Setters
    public List<Candidatura> getCandidaturas() { return candidaturas; }
    public List<Usuario> getUsuarios()             { return usuarios; }
    public List<Anuncio> getAnuncios()             { return anuncios; }
    public Candidatura getCandidatura()            { return candidatura; }
    public void setCandidatura(Candidatura c)      { this.candidatura = c; }
    public String getAbaAtiva()                    { return abaAtiva; }
    public void setAbaAtiva(String abaAtiva)       { this.abaAtiva = abaAtiva; }
    public String getFiltroCandidato()             { return filtroCandidato; }
    public void setFiltroCandidato(String f)       { this.filtroCandidato = f; }
    public String getFiltroAnuncio()               { return filtroAnuncio; }
    public void setFiltroAnuncio(String f)         { this.filtroAnuncio = f; }
    public String getFiltroSoftDelete()            { return filtroSoftDelete; }
    public void setFiltroSoftDelete(String f)      { this.filtroSoftDelete = f; }
    public int getPaginaAtual()                    { return paginaAtual; }
    public void setPaginaAtual(int paginaAtual)    { this.paginaAtual = paginaAtual; }
}
