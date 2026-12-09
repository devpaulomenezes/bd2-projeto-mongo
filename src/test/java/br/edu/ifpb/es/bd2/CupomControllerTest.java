package br.edu.ifpb.es.bd2;

import br.edu.ifpb.es.bd2.controller.CupomController;
import br.edu.ifpb.es.bd2.dto.CupomResponse;
import br.edu.ifpb.es.bd2.dto.CupomValidacaoResponse;
import br.edu.ifpb.es.bd2.exception.CupomDuplicadoException;
import br.edu.ifpb.es.bd2.exception.GlobalExceptionHandler;
import br.edu.ifpb.es.bd2.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.es.bd2.model.StatusCupom;
import br.edu.ifpb.es.bd2.service.CupomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CupomController.class)
@Import(GlobalExceptionHandler.class)
class CupomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CupomService service;

    private String corpo(String codigo, String percentual, LocalDateTime expiracao) {
        return "{\"codigo\":\"" + codigo + "\",\"percentualDesconto\":" + percentual
                + ",\"dataExpiracao\":\"" + expiracao.withNano(0) + "\"}";
    }

    @Test
    @DisplayName("POST deve criar o cupom e retornar 201")
    void deveCriarCupom() throws Exception {
        LocalDateTime expiracao = LocalDateTime.now().plusDays(5);
        when(service.criar(any())).thenReturn(new CupomResponse("cup-1", "PROMO10",
                new BigDecimal("10.00"), expiracao, StatusCupom.ATIVO));

        mockMvc.perform(post("/cupons").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("promo10", "10.00", expiracao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("PROMO10"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    @DisplayName("POST com desconto acima de 100% e validade no passado deve retornar 400 RFC 7807")
    void deveRejeitarCupomInvalido() throws Exception {
        mockMvc.perform(post("/cupons").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("promo", "150", LocalDateTime.now().minusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.campos").isArray());
        verify(service, never()).criar(any());
    }

    @Test
    @DisplayName("POST com código repetido deve retornar 409")
    void deveRetornarConflito() throws Exception {
        when(service.criar(any())).thenThrow(new CupomDuplicadoException("PROMO10"));

        mockMvc.perform(post("/cupons").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("promo10", "10", LocalDateTime.now().plusDays(1))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"));
    }

    @Test
    @DisplayName("GET de cupom inexistente deve retornar 404")
    void deveRetornarNaoEncontrado() throws Exception {
        when(service.buscarPorId("x")).thenThrow(new RecursoNaoEncontradoException("Cupom", "x"));

        mockMvc.perform(get("/cupons/x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.instance").value("/cupons/x"));
    }

    @Test
    @DisplayName("GET /validar deve informar se o cupom é válido")
    void deveValidarCupom() throws Exception {
        when(service.validar("PROMO10")).thenReturn(new CupomValidacaoResponse(true, "Cupom válido",
                new BigDecimal("10.00")));

        mockMvc.perform(get("/cupons/validar/PROMO10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.percentualDesconto").value(10.00));
    }

    @Test
    @DisplayName("DELETE deve retornar 204")
    void deveRemoverCupom() throws Exception {
        mockMvc.perform(delete("/cupons/cup-1")).andExpect(status().isNoContent());
        verify(service).deletar("cup-1");
    }
}
