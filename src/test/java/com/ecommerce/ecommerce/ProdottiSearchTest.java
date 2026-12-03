package com.ecommerce.ecommerce;

import com.ecommerce.ecommerce.api.model.ProdottoDto;
import com.ecommerce.ecommerce.entity.Prodotto;
import com.ecommerce.ecommerce.repository.ProdottoRepository;
import com.ecommerce.ecommerce.security.JwtService;
import com.ecommerce.ecommerce.service.ProdottoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;



import java.math.BigDecimal;
import java.util.List;
@AutoConfigureMockMvc
@SpringBootTest
@ActiveProfiles("test")
public class ProdottiSearchTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService  jwtService;
    @Autowired
    private ProdottoRepository prodottoRepository;
    @Autowired
    private ProdottoService prodottoService;
    @BeforeEach
    public void setup() {
        prodottoRepository.deleteAll();
        List<Prodotto> prodotti = List.of(
                new Prodotto(

                        "SKU-CUF-001",
                        "Cuffie Wireless Noise Cancelling",
                        "Cuffie over-ear Bluetooth con cancellazione attiva del rumore.",
                        "Autonomia fino a 35 ore con ricarica rapida USB-C, cuscinetti in memory foam e connessione multipoint.",
                        "https://example.com/images/cuffie-nc.jpg",
                        "varie",
                        24,
                        1,
                        new BigDecimal("129.99")
                ),
                new Prodotto(

                        "SKU-BOR-002",
                        "Borraccia Termica Acciaio 750ml",
                        "Borraccia in acciaio inox a doppia parete per bevande calde e fredde.",
                        "Mantiene i liquidi freddi fino a 24 ore e caldi fino a 12 ore. Tappo a tenuta stagna privo di BPA.",
                        "https://example.com/images/borraccia-750.jpg",
                        "varie",
                        60,
                        1,
                        new BigDecimal("24.50")
                ),
                new Prodotto(

                        "SKU-ZAI-003",
                        "Zaino Notebook Impermeabile 15.6",
                        "Zaino urbano idrorepellente con scomparto imbottito per laptop.",
                        "Dotato di tasca antifurto posteriore, porta USB integrata e schienale traspirante per spostamenti quotidiani.",
                        "https://example.com/images/zaino-156.jpg",
                        "varie",
                        15,
                        1,
                        new BigDecimal("59.00")
                ),
                new Prodotto(

                        "SKU-LAM-004",
                        "Lampada da Scrivania LED Smart",
                        "Lampada LED regolabile in intensità e temperatura colore.",
                        "Controllo touch e tramite app, modalità lettura anti-abbagliamento e braccio orientabile in alluminio.",
                        "https://example.com/images/lampada-led.jpg",
                        "Illuminazione",
                        38,
                        1,
                        new BigDecimal("44.90")
                ),
                new Prodotto(

                        "SKU-TAP-005",
                        "Tappetino Yoga Antiscivolo",
                        "Tappetino fitness ad alta aderenza con spessore 6 mm.",
                        "Realizzato in TPE ecologico con marcature di allineamento e tracolla inclusa per il trasporto in palestra.",
                        "https://example.com/images/tappetino-yoga.jpg",
                        "Fitness",
                        42,
                        1,
                        new BigDecimal("32.00")
                )
        );

        prodottoRepository.saveAll(prodotti);

    }




    @Test
    void searchProductsAdminServiceTest() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "nome"));

        Page<ProdottoDto> result = prodottoService.searchProductsAdmin(null, "varie", null, null, pageable);

        assert (result!=null);
        assert (3 == result.getTotalElements());
        assert (1 == result.getTotalPages());
        assert (result.getContent().getFirst().getNome().equals("Borraccia Termica Acciaio 750ml"));
    }



    @Test
    void searchProductsAdminControllerWithRole() throws Exception {
        mockMvc.perform(get("/api/admin/products")
                        .with(user("admin").authorities(new SimpleGrantedAuthority("ADMIN")))
                        .param("categoria", "varie")
                        .param("page", "0")
                        .param("elements", "10")
                        .param("sort", "nome,asc"))
                .andExpect(status().isOk());
    }

    @Test
    void searchProductsAdminControllerWithoutRole() throws Exception {
        mockMvc.perform(get("/api/admin/products")
                        .with(user("utente").authorities(new SimpleGrantedAuthority("CUSTOMER")))
                        .param("categoria", "varie")
                        .param("page", "0")
                        .param("elements", "10")
                        .param("sort", "nome,asc"))
                .andExpect(status().isForbidden());
    }






}

