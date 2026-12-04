package com.easyes.easyes_api.comprobantes.service;

import com.easyes.easyes_api.comprobantes.dto.ComprobanteResponseDTO;
import com.easyes.easyes_api.comprobantes.model.Comprobante;
import com.easyes.easyes_api.comprobantes.repository.ComprobanteRepository;
import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.security.TenantContext;
import com.easyes.easyes_api.storage.StorageService;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import jakarta.transaction.TransactionScoped;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComprobanteService {

    private final ComprobanteRepository comprobanteRepository;
    private final TransaccionRepository transaccionRepository;
    private final StorageService storageService;

    private  static final long MAX_TAMANIO = 10 * 1024 * 1024; //Equivale a 10 MB
    private static final List<String> TIPOS_PERMITIDOS = List.of(
            "image/jpeg",
            "image/png",
            "image/PNG",
            "image/webp",
            "application/pdf"
    );

    @Transactional
    public ComprobanteResponseDTO subirComprobante(Long transaccionId, MultipartFile archivo) {
        //Verificar si la transacción existe
        if(!transaccionRepository.existsById(transaccionId)) {
            throw new ResourceNotFoundException("Transacción no encontrada con el id: " + transaccionId);
        }

        //Validar el tipo de archivo
        if(!TIPOS_PERMITIDOS.contains(archivo.getContentType())) {
            throw new RuntimeException("Tipo de archivo no permitido, solo se aceptan: JPG, PNG, WEBP Y PDF");
        }

        //Validar tamaño
        if(archivo.getSize() > MAX_TAMANIO) {
            throw new RuntimeException("El archivo excede el límite permitodo de 10 MB");
        }

        //Subir a MinIO
        String url = storageService.subirArchivo(archivo, transaccionId);

        //Obtener el usuario actual
        String usuarioActual = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        //Guardar registro en la BD
        Comprobante comprobante = new Comprobante();
        comprobante.setTransaccionId(transaccionId);
        comprobante.setNombreArchivo(url.substring(url.lastIndexOf("/") + 1 ));
        comprobante.setNombreOriginal(archivo.getOriginalFilename());
        comprobante.setTipoContenido(archivo.getContentType());
        comprobante.setTamanio(archivo.getSize());
        comprobante.setUrl(url);
        comprobante.setCreatedBy(usuarioActual);

        Comprobante guardado = comprobanteRepository.save(comprobante);
        return toDTO(guardado);
    }

    @Transactional(readOnly = true)
    public List<ComprobanteResponseDTO> obtenerPorTransaccion(Long transaccionId) {
        if(!transaccionRepository.existsById(transaccionId)) {
            throw new ResourceNotFoundException("No se encontró la transacción con el ID: " + transaccionId);
        }

        return comprobanteRepository.findByTransaccionId(transaccionId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void eliminarComprobante(Long id) {
        Comprobante comprobante = comprobanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado con el id: " + id));
        //Primero se elimina de MinIO
        storageService.eliminarArchivo(comprobante.getUrl());

        //Eliminar de la BD
        comprobanteRepository.deleteById(id);
    }

    private ComprobanteResponseDTO toDTO(Comprobante comprobante) {
        return new ComprobanteResponseDTO(
                comprobante.getId(),
                comprobante.getTransaccionId(),
                comprobante.getNombreOriginal(),
                comprobante.getTipoContenido(),
                comprobante.getTamanio(),
                comprobante.getUrl(),
                comprobante.getCreatedAt(),
                comprobante.getCreatedBy()
        );
    }

    @Transactional(readOnly = true)
    public Comprobante obtenerParaLectura(Long id) {
        Comprobante c = comprobanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante no encontrado con el id: " + id));
        Transaccion t = transaccionRepository.findById(c.getTransaccionId())
                .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada"));

        //Un comprobante que viene de un tenant diferente se sirve como no encontrado, no como prohibido
        if(!t.getTenantId().equals(TenantContext.tenantActual())) {
            throw new ResourceNotFoundException("Comprobante no encontrado con el id: " + id);
        }
        return c;
    }

    public InputStream abrir(Comprobante c) {
        return storageService.obtenerArchivo(c.getUrl());
    }
}
