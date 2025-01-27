package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Service
public interface CFDIService {

    String subirCFDI(InputStream inputStream, String name) throws IOException;

}