package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
public interface CFDIService {

    String subirCFDI(InputStream fileRead, InputStream fileSave,String name, Long id) throws IOException;

}