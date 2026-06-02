package bean;

import dao.DashboardDAO;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.InputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;


@Named("dashboardBean")
@ViewScoped
public class DashboardBean implements Serializable {

    private DashboardDAO dashboardDAO;

    private String filtroTempo = "todo";

    private Long totalUsuarios = 0L;
    private Long totalAnuncios = 0L;
    private Long totalCandidaturas = 0L;
    private Long totalAvaliacoes = 0L;
    private Long totalHabilidades = 0L;
    
    private String relatorioHtml;

    public String getFiltroTempo() { return filtroTempo; }
    public void setFiltroTempo(String filtroTempo) { this.filtroTempo = filtroTempo; }
    
    public Long getTotalUsuarios() { return totalUsuarios; }
    public Long getTotalAnuncios() { return totalAnuncios; }
    public Long getTotalCandidaturas() { return totalCandidaturas; }
    public Long getTotalAvaliacoes() { return totalAvaliacoes; }
    public Long getTotalHabilidades() { return totalHabilidades; }
    
    public String getRelatorioHtml() { return relatorioHtml; }

    @PostConstruct
    public void init() {
        dashboardDAO = new DashboardDAO();
        carregarDados();
    }

    public void carregarDados() {
        totalUsuarios = dashboardDAO.countUsuarios(filtroTempo);
        totalAnuncios = dashboardDAO.countAnuncios(filtroTempo);
        totalCandidaturas = dashboardDAO.countCandidaturas(filtroTempo);
        totalAvaliacoes = dashboardDAO.countAvaliacoes(filtroTempo);
        totalHabilidades = dashboardDAO.countHabilidades();
        
        gerarRelatorioHtml();
    }

    private void gerarRelatorioHtml() {
        try {
            InputStream relatorioStream = FacesContext.getCurrentInstance()
                    .getExternalContext().getResourceAsStream("/WEB-INF/reports/dashboard.jrxml");
                    
            if (relatorioStream == null) {
                relatorioHtml = "<div class='text-error'>Erro: Arquivo do relatório não encontrado.</div>";
                return;
            }
            
            JasperReport jasperReport = JasperCompileManager.compileReport(relatorioStream);
            
            Map<String, Object> parametros = new HashMap<>();
            parametros.put("TOTAL_USUARIOS", totalUsuarios);
            parametros.put("TOTAL_ANUNCIOS", totalAnuncios);
            parametros.put("TOTAL_CANDIDATURAS", totalCandidaturas);
            parametros.put("FILTRO_TEMPO", getFiltroLabel());
            
            List<ChartData> chartData = List.of(
                new ChartData("Usuários", totalUsuarios.intValue()),
                new ChartData("Anúncios", totalAnuncios.intValue()),
                new ChartData("Candidaturas", totalCandidaturas.intValue()),
                new ChartData("Avaliações", totalAvaliacoes.intValue()),
                new ChartData("Habilidades", totalHabilidades.intValue())
            );
            
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(chartData);
            
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, dataSource);
            
            // Render page 0 as image with zoom 1.5 for better resolution
            Image image = JasperPrintManager.printPageToImage(jasperPrint, 0, 1.5f);
            BufferedImage bImage = (BufferedImage) image;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bImage, "png", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            
            this.relatorioHtml = "<img src='data:image/png;base64," + base64 + "' style='max-width: 100%; border-radius: 12px; border: 1px solid rgba(255,255,255,0.05);' alt='Gráfico JasperReports'/>";
        } catch (Exception e) {
            e.printStackTrace();
            relatorioHtml = "<div class='text-error'>Erro ao gerar relatório: " + e.getMessage() + "</div>";
        }
    }
    
    private String getFiltroLabel() {
        switch (filtroTempo) {
            case "mes": return "Este Mês";
            case "semana": return "Esta Semana";
            default: return "Todo o Tempo";
        }
    }

    public static class ChartData {
        private String label;
        private Integer value;

        public ChartData(String label, Integer value) {
            this.label = label;
            this.value = value;
        }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public Integer getValue() { return value; }
        public void setValue(Integer value) { this.value = value; }
    }
}
