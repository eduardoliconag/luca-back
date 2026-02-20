package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Cheques;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.consultaChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroChequesDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ChequesRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ManejoChequesServiceImpl implements ManejoChequesService{

    private final ChequesRepository chequesRepository;

    public ManejoChequesServiceImpl(ChequesRepository chequesRepository){
        this.chequesRepository = chequesRepository;
    }

    @Override
    public Page<consultaChequesDTO> obtenerCheques(FiltroChequesDTO filtros){
        return chequesRepository.obtenerCheques(filtros.getBeneficiario(), filtros.getCuentaOrigen(),
                            filtros.getNoOperacion(), filtros.getReferencia(), filtros.getConcepto(),
                            PageRequest.of(filtros.getPage(), 30))
                            .map(ConsultaChequesProjection::toDto);
    }

    public int altaCheques(List<Cheques> listaCheques){
        chequesRepository.saveAll(listaCheques);

        return 0;
    }
}
