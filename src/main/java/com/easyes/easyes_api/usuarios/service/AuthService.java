package com.easyes.easyes_api.usuarios.service;

import com.easyes.easyes_api.exception.BadRequestException;
import com.easyes.easyes_api.exception.UnauthorizedException;
import com.easyes.easyes_api.usuarios.dto.LoginRequestDTO;
import com.easyes.easyes_api.usuarios.dto.LoginResponseDTO;
import com.easyes.easyes_api.usuarios.dto.RegistoRequestDTO;
import com.easyes.easyes_api.usuarios.model.Usuario;
import com.easyes.easyes_api.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

        public LoginResponseDTO login(LoginRequestDTO dto){
            Usuario usuario = usuarioRepository
                    .findByEmailAndTenantId(dto.email(), dto.tenantId())
                    .orElseThrow(() -> new UnauthorizedException("Credenciales no válidas"));

            if(!passwordEncoder.matches(dto.password(), usuario.getPassword())){
                throw new UnauthorizedException("Credenciales no válidas");
            }

            if(!usuario.getActivo()){
                throw new UnauthorizedException("Usuario inactivo");
            }

            String token = jwtService.GenerateToken(
                    usuario.getEmail(),
                    usuario.getTenantId(),
                    usuario.getRol()
            );

            return new LoginResponseDTO(
                    token,
                    usuario.getEmail(),
                    usuario.getNombre(),
                    usuario.getRol(),
                    usuario.getTenantId()
            );
        }

        public LoginResponseDTO registro(RegistoRequestDTO dto){
            //Verificar si ya existe el email con ese tenant
            usuarioRepository.findByEmailAndTenantId(dto.email(), dto.tenantId())
                    .ifPresent(u ->{
                        throw new BadRequestException("El email "+dto.email() + " ya está registrado en este tenant");
                    });
            //Crear el nuevo usuario
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setTenantId(dto.tenantId());
            nuevoUsuario.setEmail(dto.email());
            nuevoUsuario.setPassword(passwordEncoder.encode(dto.password()));
            nuevoUsuario.setNombre(dto.nombre());
            nuevoUsuario.setRol(dto.rol() != null ? dto.rol() : "USER");
            nuevoUsuario.setActivo(true);

            Usuario usuarioGuardado = usuarioRepository.save(nuevoUsuario);

            //Generar token y devolver respuesta
            String token = jwtService.GenerateToken(
                    usuarioGuardado.getEmail(),
                    usuarioGuardado.getTenantId(),
                    usuarioGuardado.getRol()
            );

            return  new LoginResponseDTO(
                    token,
                    usuarioGuardado.getEmail(),
                    usuarioGuardado.getNombre(),
                    usuarioGuardado.getRol(),
                    usuarioGuardado.getTenantId()
            );
        }
}
