package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Service
public interface CFDIService {

    String subirCFDI(MultipartFile file, String name, Long id) throws IOException;

}