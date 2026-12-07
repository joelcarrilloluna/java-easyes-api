package com.easyes.easyes_api.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
@Service
@Profile("dev")
public class LocalStorageService implements StorageService {

    @Value("${storage.local.path}")
    private String storagePath;

    @Value("${storage.local.url}")
    private String storageUrl;

    @Override
    public String subirArchivo(MultipartFile archivo, Long transaccionId) {
        try {
            //Crear carpeta de la transacción si no existe
            Path carpeta = Paths.get(storagePath, "transaccion-"+ transaccionId);
            Files.createDirectories(carpeta);

            //Crear nombre único
            String extension = obtenerExtension(archivo.getOriginalFilename());
            String nombreArchivo = UUID.randomUUID() + extension;

            //Guardar archivo
            Path destino = carpeta.resolve(nombreArchivo);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            //Devolver la URL de acceso
            return storageUrl + "/comprobantes/transaccion-" + transaccionId + "/" + nombreArchivo;
        } catch (IOException e){
            throw new RuntimeException("Error al guardar archivo localmente: " + e.getMessage());
        }
    }

    @Override
    public void eliminarArchivo(String url) {
        try {
            //Extraer la ruta relativa de la URL
            String rutaRelativa = url.replace(storageUrl + "/comprobantes/", "");
            Path archivo = Paths.get(storagePath, rutaRelativa);
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            throw new RuntimeException("Error al eliminar archivo local: " + e.getMessage());
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) return "";
        return nombreArchivo.substring(nombreArchivo.lastIndexOf("."));
    }

    @Override
    public InputStream obtenerArchivo(String url) {
        try {
            String rutaRelativa = url.replace(storageUrl + "/comprobantes/", "");
            Path base = Paths.get(storagePath).toAbsolutePath().normalize();
            Path archivo = base.resolve(rutaRelativa).normalize();

            //Defensa contra path transversal: el archivo debe seguir dentro de la carpeta base
            if(!archivo.startsWith(base)){
                throw new SecurityException("Ruta de archivo no encontrada: " + archivo);
            }

            return  Files.newInputStream(archivo);
        }catch (IOException e){
            throw new RuntimeException("Error al obtener archivo localmente: " + e.getMessage());
        }
    }

}
