package bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import model.Habilidade;
import service.HabilidadeService;

@Named("habilidadeBean")
@SessionScoped
public class HabilidadeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final HabilidadeService habilidadeService = new HabilidadeService();

    private List<Habilidade> habilidades = new ArrayList<>();
    private Habilidade habilidade;
    

    private String abaAtiva = "lista"; 
    private String filtroNome;
    private String filtroSoftDelete = "ativos";
    private int paginaAtual = 1;
    private int totalPaginas = 1;
    private final int REGISTROS_POR_PAGINA = 5;

    @PostConstruct
    public void init() {
        novaHabilidade();
        pesquisar();
    }

    public void carregarHabilidades() {
        pesquisar();
    }

    public void pesquisar() {
        try {
           
            long totalRegistros = habilidadeService.contarComFiltros(filtroNome, filtroSoftDelete);
            
            totalPaginas = (int) Math.ceil((double) totalRegistros / REGISTROS_POR_PAGINA);
            if (totalPaginas == 0) totalPaginas = 1;


            if (paginaAtual > totalPaginas) paginaAtual = totalPaginas;

            
            int inicio = (paginaAtual - 1) * REGISTROS_POR_PAGINA;
            
                      habilidades = habilidadeService.buscarComFiltrosEPaginacao(filtroNome, filtroSoftDelete, inicio, REGISTROS_POR_PAGINA);
            if (habilidades == null) habilidades = new ArrayList<>();
        } catch (Exception e) {
            habilidades = new ArrayList<>();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao buscar habilidades: " + e.getMessage());
        }
    }

    public void limparFiltros() {
        this.filtroNome = "";
        this.filtroSoftDelete = "ativos";
        this.paginaAtual = 1;
        pesquisar();
    }

    public void novaHabilidade() {
        this.habilidade = new Habilidade();
        this.abaAtiva = "formulario";
    }

    public void editar(Habilidade h) {
        this.habilidade = h;
        this.abaAtiva = "formulario";
    }

    public void visualizar(Habilidade h) {
        this.habilidade = h;
        this.abaAtiva = "visualizar";
    }

    public void voltarLista() {
        this.abaAtiva = "lista";
        pesquisar();
    }

    public void salvar() {
        try {
            if (habilidade.getId() != null && habilidade.getId().equals(0L)) {
                habilidade.setId(null);
            }
            habilidadeService.salvar(habilidade);
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Habilidade salva com sucesso!");
            voltarLista();
        } catch (Exception e) {
            e.printStackTrace();
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao salvar habilidade: " + e.getMessage());
            voltarLista(); 
        }
    }

    public void remover(Habilidade h) {
        try {
            habilidadeService.excluir(h);
            if (this.habilidade != null && h.getId().equals(this.habilidade.getId())) {
                this.habilidade = new Habilidade();
            }
            adicionarMsg(FacesMessage.SEVERITY_INFO, "Aviso de Sistema", "Habilidade desativada com sucesso!");
            pesquisar(); 
        } catch (Exception e) {
            adicionarMsg(FacesMessage.SEVERITY_ERROR, "Erro de Sistema", "Erro ao excluir habilidade: " + e.getMessage());
        }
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

    private void adicionarMsg(FacesMessage.Severity prioridade, String rotulo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(prioridade, rotulo, detalhe));
    }

  
    public List<Habilidade> getHabilidades()    { return habilidades; }
    public Habilidade getHabilidade()           { return habilidade; }
    public void setHabilidade(Habilidade h)     { this.habilidade = h; }
    
    public String getFiltroNome()               { return filtroNome; }
    public void setFiltroNome(String filtroNome) { this.filtroNome = filtroNome; }

    public String getFiltroSoftDelete() { return filtroSoftDelete; }
    public void setFiltroSoftDelete(String filtroSoftDelete) { this.filtroSoftDelete = filtroSoftDelete; }

    public String getAbaAtiva() { return abaAtiva; }
    public void setAbaAtiva(String abaAtiva) { this.abaAtiva = abaAtiva; }

    public int getPaginaAtual() { return paginaAtual; }
    public void setPaginaAtual(int paginaAtual) { this.paginaAtual = paginaAtual; }

    public int getTotalPaginas() { return totalPaginas; }
    public void setTotalPaginas(int totalPaginas) { this.totalPaginas = totalPaginas; }
}
