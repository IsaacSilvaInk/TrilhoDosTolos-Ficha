package br.csi.trilhodostolosficha.controller;

import br.csi.trilhodostolosficha.dto.DadosUsuario;
import br.csi.trilhodostolosficha.dto.UserRegistrationRequest;
import br.csi.trilhodostolosficha.dto.UserUpdateRequest;
import br.csi.trilhodostolosficha.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/users")
@Tag(name = "Usuários", description = "Cadastro e gerenciamento de Jogadores")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Listar usuários", description = "Lista todos os jogadores cadastrados. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Lista retornada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DadosUsuario.class))))
    @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    public ResponseEntity<List<DadosUsuario>> listar() {
        return ResponseEntity.ok(userService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar jogador por ID", description = "Retorna os dados públicos de uma conta. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Jogador encontrado",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "404", description = "Jogador não encontrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"Jogador não encontrado.\"}"))),
            @ApiResponse(responseCode = "403", description = "Jogador sem permissão de administrador")
    })
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador do jogador", example = "1") @PathVariable Long id) {
        return userService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("erro", "Jogador não encontrado.")));
    }

    @PostMapping
    @Operation(summary = "Cadastrar usuário", description = "Cria uma conta pública com a role ROLE_USER. A senha é armazenada com BCrypt.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conta criada",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado",
                    content = @Content(schema = @Schema(example = "{\"erro\":\"E-mail já cadastrado.\"}")))
    })
    public ResponseEntity<?> criar(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.cadastrar(request));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar jogador", description = "Atualiza nome, e-mail e, opcionalmente, senha. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta atualizada",
                    content = @Content(schema = @Schema(implementation = DadosUsuario.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já utilizado"),
            @ApiResponse(responseCode = "404", description = "Jogador não encontrado"),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão de administrador")
    })
    public ResponseEntity<?> atualizar(
            @Parameter(description = "Identificador do jogador", example = "1") @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        try {
            return userService.atualizar(id, request)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("erro", "Jogador não encontrado.")));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("erro", exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir jogador", description = "Remove a conta e os recursos associados. Requer ROLE_ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Conta excluída"),
            @ApiResponse(responseCode = "403", description = "Jogador sem permissão de administrador")
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "Identificador do jogador", example = "1") @PathVariable Long id) {
        userService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
