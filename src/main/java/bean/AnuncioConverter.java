package bean;

import model.Anuncio;
import service.AnuncioService;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("anuncioConverter")
public class AnuncioConverter implements Converter {

    private AnuncioService anuncioService = new AnuncioService();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) return null;
        return anuncioService.buscarPorId(Long.parseLong(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) return "";
        return String.valueOf(((Anuncio) value).getId());
    }
}
