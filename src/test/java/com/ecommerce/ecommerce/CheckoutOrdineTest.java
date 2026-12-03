package com.ecommerce.ecommerce;

import com.ecommerce.ecommerce.api.model.OrdineDto;
import com.ecommerce.ecommerce.entity.*;
import com.ecommerce.ecommerce.repository.*;
import com.ecommerce.ecommerce.service.impl.OrdineServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)

public class CheckoutOrdineTest {
    @Mock
    private CarrelloRepository carrelloRepository;

    @Mock
    private RigaCarrelloRepository rigaCarrelloRepository;

    @Mock
    private StatoRepository statoRepository;

    @Mock
    private OrdineRepository ordineRepository;

    @Mock
    private RigaOrdineRepository rigaOrdineRepository;

    @Mock
    private ModelMapper modelMapper;



    @InjectMocks
    private OrdineServiceImpl ordineService;




    private String useruuId;
    private OrdineDto dto;
    private Carrello carrelloAttivo;
    private RigaCarrello rigaCarrello;
    private Stato statoPen;


    @BeforeEach
    void setup() {
        useruuId = UUID.randomUUID().toString();

        dto = new OrdineDto();
        dto.setIndirizzoSpedizione("Via vai via, 8");
        dto.setIndirizzoFatturazione("Via vai via, 8");

        carrelloAttivo = new Carrello();
        carrelloAttivo.setUtente(useruuId);
        carrelloAttivo.setId(1);
        carrelloAttivo.setStato("NEW");

        Prodotto prodotto = new Prodotto();
        prodotto.setPrezzo(new BigDecimal("25.00"));

        rigaCarrello = new RigaCarrello();
        rigaCarrello.setCarrello(carrelloAttivo);
        rigaCarrello.setId(1);
        rigaCarrello.setProdotto(prodotto);
        rigaCarrello.setQuantita(2);

        statoPen = new Stato();
        statoPen.setCodice("PEN");

        when(carrelloRepository.findByUtenteAndStato(useruuId,"NEW")).thenReturn(carrelloAttivo);
        when(rigaCarrelloRepository.findByCarrelloId(carrelloAttivo.getId())).thenReturn(List.of(rigaCarrello));
        when(statoRepository.findByCodice("PEN")).thenReturn(statoPen);

        when(modelMapper.map(any(Ordine.class), eq(OrdineDto.class))).thenAnswer(invocation -> {
            Ordine ordineSalvato = invocation.getArgument(0);
            OrdineDto result = new OrdineDto();
            result.setImporto(ordineSalvato.getImporto());
            result.setCodice(ordineSalvato.getCodice());
            result.setIndirizzoSpedizione(ordineSalvato.getIndirizzoSpedizione());
            result.setIndirizzoFatturazione(ordineSalvato.getIndirizzoFatturazione());
            return result;
        });

    }
    @Test
    void checkoutOrdineTest() throws Exception {
        OrdineDto result = ordineService.createOrder(dto, useruuId);
        ArgumentCaptor<Ordine> ordineCaptor = ArgumentCaptor.forClass(Ordine.class);
        verify(ordineRepository, times(1)).save(ordineCaptor.capture());

        assertNotNull(result);
        assertEquals(new BigDecimal("50.00"), result.getImporto());
        assertEquals(dto.getIndirizzoSpedizione(), result.getIndirizzoSpedizione());
        assertEquals(dto.getIndirizzoFatturazione(), result.getIndirizzoFatturazione());
        assertEquals(ordineCaptor.getValue().getCodice(), result.getCodice());


        verify(rigaOrdineRepository, times(1)).save(any(RigaOrdine.class));
        verify(rigaCarrelloRepository, times(1)).save(rigaCarrello);
        verify(carrelloRepository, times(2)).save(any(Carrello.class));

    }
}
