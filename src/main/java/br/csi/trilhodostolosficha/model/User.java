package br.csi.trilhodostolosficha.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Schema(name = "User", description = "Conta de usuário do sistema")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador do usuário", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", unique = true)
    @Schema(description = "Nome do usuário", example = "O Tolo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @NotBlank
    @Email
    @Column(unique = true)
    @Schema(description = "E-mail da conta de usuário", example = "thefool@exemplo.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank
    @Size(min = 6)
    @JsonIgnore
    @Column(name = "password", nullable = false)
    @Schema(description = "Senha da conta de usuário", example = "thefool123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String senha;


    @NotBlank
    @Column(nullable = false, length = 20)
    @Schema(description = "Permissão da conta", example = "ROLE_USER", accessMode = Schema.AccessMode.READ_ONLY)
    private String role = "ROLE_USER";

    @Column(nullable = false)
    @Schema(description = "Indica se a conta está ativa", example = "true", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false)
    @Schema(description = "Data e hora de criação da conta", example = "2026-12-04T20:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @Schema(description = "Data e hora da última atualização da conta", example = "2026-12-04T20:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;

    /*@JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<FichaDoTolo> personagens = new ArrayList<>();*/

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (active == null) {
            active = true;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public User() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getName() {
        return nome;
    }

    public void setName(String name) {
        this.nome = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getPassword() {
        return senha;
    }

    public void setPassword(String password) {
        this.senha = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

}