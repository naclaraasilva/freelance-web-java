package bean;

import model.Usuario;
import service.UsuarioService;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("usuarioConverter")
public class UsuarioConverter implements Converter {

    private UsuarioService usuarioService = new UsuarioService();

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) return null;
        return usuarioService.buscarPorId(Long.parseLong(value));
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) return "";
        return String.valueOf(((Usuario) value).getId());
    }
}
