package com.easyes.easyes_api.comprobantes.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@Profile("prod")
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    @Value("${minio.url}")
    private String minioUrl;

    public String subirArchivo(MultipartFile archivo, Long transaccionId) {
        try {
            //Generar nombres únicos de archivo para evitar duplicados
            String extension = obtenerExtension(archivo.getOriginalFilename());
            String nombreArchivo = "transaccion-" + transaccionId + "/" + UUID.randomUUID() + extension;

            //Subir el archivo a MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(nombreArchivo)
                            .stream(archivo.getInputStream(), archivo.getSize(), -1)
                            .contentType(archivo.getContentType())
                            .build()
            );

            //Devuelve la URL pública del archivo
            return minioUrl + "/" + bucket + "/" + nombreArchivo;
        } catch (Exception e) {
            throw new RuntimeException("Ocuriió un error al subir el archivo a MinIO: " +e.getMessage());
        }
    }

    public void eliminarArchivo(String url) {
        try {
            //Extraer el nombre del objeto en la URL
            String nombreArchivo = url.replace(minioUrl + "/" + bucket + "/", "");

            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(nombreArchivo)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar el archivo de MinIO: " + e.getMessage());
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        if(nombreArchivo == null || !nombreArchivo.contains(".")) {
            return "";
        }

        return nombreArchivo.substring(nombreArchivo.lastIndexOf("."));
    }
}
