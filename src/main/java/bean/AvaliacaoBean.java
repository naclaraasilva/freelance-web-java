package bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import model.Avaliacao;
import model.Candidatura;
import service.AvaliacaoService;
import service.CandidaturaService;

@Named("avaliacaoBean")
@SessionScoped
public class AvaliacaoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final AvaliacaoService avaliacaoService = new AvaliacaoService();
    private final CandidaturaService candidaturaService = new CandidaturaService();

    private List<Avaliacao> avaliacoes = new ArrayList<>();
    private List<Candidatura> candidaturas = new ArrayList<>();
    private Avaliacao avaliacao;

    private String abaAtiva = "lista"; 
    private String filtroComentario;
    private Integer filtroNota;
    private String filtroSoftDelete = "ativos";
    private int paginaAtual = 1;
    private int totalPaginas = 1;
    private final int REGISTROS_POR_PAGINA = 5;

    @PostConstruct
    public void init() {
        novaAvaliacao();
        carregarDados();
    }

    public void carregarDados() {
        try {
            carregarAvaliacoes();
            candidaturas = candidaturaService.listarTodos();
            if (candidaturas == null) candidaturas = new ArrayList<>();
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao carregar dados auxiliares: " + e.getMessage());
        }
    }

    public void carregarAvaliacoes() {
        pesquisar();
    }

    public void pesquisar() {
        try {
            long totalRegistros = avaliacaoService.contarComFiltros(filtroComentario, filtroNota, filtroSoftDelete);
            
            totalPaginas = (int) Math.ceil((double) totalRegistros / REGISTROS_POR_PAGINA);
            if (totalPaginas == 0) totalPaginas = 1;

            if (paginaAtual > totalPaginas) paginaAtual = totalPaginas;

            int inicio = (paginaAtual - 1) * REGISTROS_POR_PAGINA;
            
            avaliacoes = avaliacaoService.buscarComFiltrosEPaginacao(filtroComentario, filtroNota, filtroSoftDelete, inicio, REGISTROS_POR_PAGINA);
            if (avaliacoes == null) avaliacoes = new ArrayList<>();
        } catch (Exception e) {
            avaliacoes = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao carregar avaliações: " + e.getMessage());
        }
    }

    public void novaAvaliacao() {
        avaliacao = new Avaliacao();
        if (avaliacao.getCandidatura() == null) avaliacao.setCandidatura(new Candidatura());
        this.abaAtiva = "formulario"; // Alterna para a tela de cadastro
    }

    public void voltarLista() {
        this.abaAtiva = "lista";
        carregarAvaliacoes();
    }

    public void editar(Avaliacao a) {
        this.avaliacao = a;
        this.abaAtiva = "formulario"; 
    }

    public void visualizar(Avaliacao a) {
        this.avaliacao = a;
        this.abaAtiva = "visualizar";     }


    public void limparFiltros() {
        this.filtroComentario = null;
        this.filtroNota = null;
        this.filtroSoftDelete = "ativos";
        this.paginaAtual = 1;
        pesquisar();
    }

    public void proximaPagina() {
        if (paginaAtual < totalPaginas) {
            paginaAtual++;
            pesquisar();
        }
    }

    public void paginaAnterior() {
        if (paginaAtual > 1) {
            paginaAtual--;
            pesquisar();
        }
    }

    public boolean isAbaAtActiveForm() {
        return "formulario".equals(this.abaAtiva);
    }

    public void salvar() {
        try {
            if (avaliacao.getId() != null && avaliacao.getId().equals(0L)) {
                avaliacao.setId(null);
            }
            avaliacao = avaliacaoService.salvar(avaliacao);
            carregarAvaliacoes();
            voltarLista();
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Avaliação salva com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao salvar avaliação: " + e.getMessage());
        }
    }

    public void remover(Avaliacao a) {
        try {
            avaliacaoService.excluir(a);
            carregarAvaliacoes();
            if (this.avaliacao != null && a.getId().equals(this.avaliacao.getId())) {
                avaliacao = new Avaliacao();
            }
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Avaliação alterada/excluída com sucesso!");
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao excluir avaliação: " + e.getMessage());
        }
    }

    private void adicionarMsg(FacesMessage.Severity prioridade, String rotulo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(prioridade, rotulo, detalhe));
    }

    // --- GETTERS E SETTERS ---
    public List<Avaliacao> getAvaliacoes()     { return avaliacoes; }
    public List<Candidatura> getCandidaturas() { return candidaturas; }
    public Avaliacao getAvaliacao()            { return avaliacao; }
    public void setAvaliacao(Avaliacao a)      { this.avaliacao = a; }

    public String getAbaAtiva() { return abaAtiva; }
    public void setAbaAtiva(String abaAtiva) { this.abaAtiva = abaAtiva; }

    public String getFiltroComentario() { return filtroComentario; }
    public void setFiltroComentario(String filtroComentario) { this.filtroComentario = filtroComentario; }

    public Integer getFiltroNota() { return filtroNota; }
    public void setFiltroNota(Integer filtroNota) { this.filtroNota = filtroNota; }

    public String getFiltroSoftDelete() { return filtroSoftDelete; }
    public void setFiltroSoftDelete(String filtroSoftDelete) { this.filtroSoftDelete = filtroSoftDelete; }

    public int getPaginaAtual() { return paginaAtual; }
    public void setPaginaAtual(int paginaAtual) { this.paginaAtual = paginaAtual; }

    public int getTotalPaginas() { return totalPaginas; }
    public void setTotalPaginas(int totalPaginas) { this.totalPaginas = totalPaginas; }
}
