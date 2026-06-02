package model;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habilidades")
@Data
@NoArgsConstructor
@AllArgsConstructor

@ToString(exclude = {"usuarios", "anuncios"})
public class Habilidade implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome da habilidade é obrigatório")
    @Size(min = 2, max = 80, message = "Nome deve ter entre 2 e 80 caracteres")
    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(length = 255)
    private String descricao;

    @ManyToMany(mappedBy = "habilidades", fetch = FetchType.LAZY)
    private List<Usuario> usuarios = new ArrayList<>();

    @ManyToMany(mappedBy = "habilidades", fetch = FetchType.LAZY)
    private List<Anuncio> anuncios = new ArrayList<>();
    
    @Column(nullable = false)
    private boolean ativo = true;

    // --- GETTERS E SETTERS EXPLICITOS PARA O JSF ---
    public Long getId() { return this.id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public List<Anuncio> getAnuncios() { return this.anuncios; }
    public void setAnuncios(List<Anuncio> anuncios) { this.anuncios = anuncios; }
    
    public List<Usuario> getUsuarios() { return this.usuarios; }
    public void setUsuarios(List<Usuario> usuarios) { this.usuarios = usuarios; }
    
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Habilidade)) return false;
        Habilidade other = (Habilidade) o;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
