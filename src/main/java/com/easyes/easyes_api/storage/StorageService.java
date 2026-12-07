package com.easyes.easyes_api.storage;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface StorageService {

    String subirArchivo(MultipartFile archivo, Long transaccionId);
    void eliminarArchivo(String url);
    InputStream obtenerArchivo(String url);

}
