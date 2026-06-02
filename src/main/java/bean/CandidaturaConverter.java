package bean;

import model.Candidatura;
import service.CandidaturaService;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("candidaturaConverter")
public class CandidaturaConverter implements Converter {

    private CandidaturaService candidaturaService = new CandidaturaService();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) return null;
        return candidaturaService.buscarPorId(Long.parseLong(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) return "";
        return String.valueOf(((Candidatura) value).getId());
    }
}
