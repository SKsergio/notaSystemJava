package com.sistema.notas.service.security;

import com.sistema.notas.dto.security.LoginRequestDTO;
import com.sistema.notas.dto.security.LoginResponseDTO;
import com.sistema.notas.dto.security.RegisterRequestDTO;
import com.sistema.notas.dto.security.UserResponseDTO;
import com.sistema.notas.dto.security.tenant.UserTenantSummaryDTO;
import com.sistema.notas.entity.security.User;
import com.sistema.notas.entity.security.UserTenantAccess;
import com.sistema.notas.exceptions.BadRequestException;
import com.sistema.notas.exceptions.UnauthorizedException;
import com.sistema.notas.respository.security.UserRepository;
import com.sistema.notas.respository.security.UserTenantAccessRepository;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sistema.notas.dto.security.ChangePasswordRequestDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserTenantAccessRepository userTenantAccessRepository;
    private final JwtService jwtService;

    @Transactional
    public LoginResponseDTO login(LoginRequestDTO dto) {

        // 1. Validación de Identidad (Autenticación Global)
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.email(), dto.password()));
        } catch (BadCredentialsException ex) {
            throw new UnauthorizedException("Credenciales invalidas");
        }

        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales invalidas"));

        List<UserTenantAccess> accesses = userTenantAccessRepository.findActiveByUserId(user.getId());

        if (accesses.isEmpty()) {
            if (!user.isSuperAdmin()) {
                throw new UnauthorizedException("El usuario no tiene acceso a ninguna institución.");
            }

            // Superadmin puro: no pertenece a ningun tenant, se emite un token a nivel de plataforma.
            String platformToken = jwtService.generateToken(user, null, null, Set.of(), true);
            return new LoginResponseDTO(
                    platformToken,
                    "Bearer",
                    jwtService.getExpirationMs(),
                    toResponse(user),
                    user.isFirstLogin(),
                    null,
                    List.of());
        }

        // Entra con el ultimo perfil que uso si sigue activo; si no, con el mas antiguo.
        UserTenantAccess selectedAccess = accesses.stream()
                .filter(access -> access.getId().equals(user.getLastAccessId()))
                .findFirst()
                .orElse(accesses.get(0));

        return issueTokenForAccess(user, selectedAccess, accesses);
    }

    @Transactional(readOnly = true)
    public List<UserTenantSummaryDTO> getUserTenants(Integer userId) {
        return userTenantAccessRepository.findTenantsByUserId(userId);
    }

    /**
     * Cambia el perfil activo (colegio + rol) del usuario autenticado y emite un nuevo JWT.
     * El perfil queda guardado como el ultimo usado, para el siguiente login.
     */
    @Transactional
    public LoginResponseDTO switchTenant(Integer userId, Integer accessId) {

        // Solo puede cambiar a una membresia propia, activa y de un colegio activo
        UserTenantAccess access = userTenantAccessRepository
                .findActiveByIdAndUserId(accessId, userId)
                .orElseThrow(() -> new AccessDeniedException(
                    "Acceso denegado: No tienes acceso al perfil especificado."
                ));

        List<UserTenantAccess> accesses = userTenantAccessRepository.findActiveByUserId(userId);
        return issueTokenForAccess(access.getUser(), access, accesses);
    }

    /**
     * Emite el JWT para un perfil concreto y lo recuerda como el ultimo usado por el usuario.
     */
    private LoginResponseDTO issueTokenForAccess(User user, UserTenantAccess selectedAccess,
                                                 List<UserTenantAccess> accesses) {
        // Permisos efectivos: rol base + extras - revocados
        Set<String> effectivePermissions = calculateEffectivePermissions(selectedAccess);

        String token = jwtService.generateToken(
                user,
                selectedAccess.getTenant().getId(),
                selectedAccess.getRole().getName(),
                effectivePermissions,
                user.isSuperAdmin());

        // User es una entidad gestionada dentro de la transaccion: el cambio se guarda al hacer commit
        if (!selectedAccess.getId().equals(user.getLastAccessId())) {
            user.setLastAccessId(selectedAccess.getId());
        }

        return new LoginResponseDTO(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                toResponse(user),
                user.isFirstLogin(),
                toSummary(selectedAccess),
                accesses.stream().map(this::toSummary).toList());
    }

    private UserTenantSummaryDTO toSummary(UserTenantAccess access) {
        return new UserTenantSummaryDTO(
                access.getId(),
                access.getTenant().getId(),
                access.getTenant().getName(),
                access.getRole().getName());
    }
    
    /**
     * Calcula la lista final de permisos aplicando la fórmula de excepciones.
     */
    private Set<String> calculateEffectivePermissions(UserTenantAccess access) {
        // A. Obtener permisos base del Rol
        Set<String> effective = access.getRole().getPermissions().stream()
                .map(p -> p.getCode())
                .collect(java.util.stream.Collectors.toSet());

        if (access.getGrantedPermissions() != null) {
            access.getGrantedPermissions().forEach(p -> effective.add(p.getCode()));
        }

        if (access.getRevokedPermissions() != null) {
            access.getRevokedPermissions().forEach(p -> effective.remove(p.getCode()));
        }

        return effective;
    }

    @Transactional
    public UserResponseDTO register(RegisterRequestDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new BadRequestException("Ya existe un usuario con el correo: " + dto.email());
        }

        User user = new User();
        user.setEmail(dto.email());
        user.setPasswordHash(passwordEncoder.encode(dto.password()));

        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Sesion invalida"));
        return toResponse(user);
    }

    // creo que esto lo voy a pasar a un mapper
    private UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getEmail());
    }

    @Transactional
    public void changePassword(ChangePasswordRequestDTO request) {

        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario no encontrado"));

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword()));

        user.setFirstLogin(false);

        userRepository.save(user);
    }
}
