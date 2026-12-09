package com.easyes.easyes_api.usuarios.service;

import com.easyes.easyes_api.exception.BadRequestException;
import com.easyes.easyes_api.exception.UnauthorizedException;
import com.easyes.easyes_api.tenants.model.Tenant;
import com.easyes.easyes_api.tenants.repository.TenantRepository;
import com.easyes.easyes_api.usuarios.dto.LoginRequestDTO;
import com.easyes.easyes_api.usuarios.dto.LoginResponseDTO;
import com.easyes.easyes_api.usuarios.dto.OrganizacionDTO;
import com.easyes.easyes_api.usuarios.dto.RegistoRequestDTO;
import com.easyes.easyes_api.usuarios.model.Usuario;
import com.easyes.easyes_api.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final TenantRepository tenantRepository;

        public LoginResponseDTO login(LoginRequestDTO dto) {

          /*  Usuario usuario = usuarioRepository
                    .findByEmailAndTenantId(dto.email(), dto.tenantId())
                    .orElseThrow(() -> new UnauthorizedException("Credenciales no válidas"));

            if (!passwordEncoder.matches(dto.password(), usuario.getPassword())) {
                throw new UnauthorizedException("Credenciales no válidas");
            }

            if (!usuario.getActivo()) {
                throw new UnauthorizedException("Usuario inactivo");
            }

            String token = jwtService.GenerateToken(
                    usuario.getEmail(),
                    usuario.getTenantId(),
                    usuario.getRol()
            );*/

            List<Usuario> candidatos = (dto.tenantId() != null)
                    ? usuarioRepository.findByEmailAndTenantId(dto.email(), dto.tenantId())
                    .filter(Usuario::getActivo).stream().toList()
                    : usuarioRepository.findByEmailAndActivoTrue(dto.email());

            //Solo contarán usuarios cuyas contraseñas coincidan
            List<Usuario> validos = candidatos.stream()
                    .filter(u -> passwordEncoder.matches(dto.password(), u.getPassword()))
                    .toList();

            if (validos.size() == 1) {
                return crearSesion(validos.get(0));
            }

            List<OrganizacionDTO> organizaciones = validos.stream()
                    .map(u -> new OrganizacionDTO(u.getTenantId(), nombreTenant(u.getTenantId())))
                    .toList();
            return LoginResponseDTO.seleccion(organizaciones);
        }

        private LoginResponseDTO crearSesion(Usuario u) {
            String token = jwtService.GenerateToken(u.getEmail(), u.getTenantId(), u.getRol());
            return LoginResponseDTO.sesion(token, u.getEmail(), u.getNombre(), u.getRol(), u.getTenantId());
        }

        public String nombreTenant(Integer tenantId) {
            return tenantRepository.findById(tenantId)
                    .map(Tenant::getNombre)
                    .orElse("Organización: "+ tenantId);
        }

            /*return new LoginResponseDTO(
                    token,
                    usuario.getEmail(),
                    usuario.getNombre(),
                    usuario.getRol(),
                    usuario.getTenantId()
            );
        }*/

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

            return crearSesion(usuarioGuardado);
        }
}
