package bean;

import model.Habilidade;
import service.HabilidadeService;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("habilidadeConverter")
public class HabilidadeConverter implements Converter {

    private HabilidadeService habilidadeService = new HabilidadeService();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) return null;
        return habilidadeService.buscarPorId(Long.parseLong(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) return "";
        return String.valueOf(((Habilidade) value).getId());
    }
}
