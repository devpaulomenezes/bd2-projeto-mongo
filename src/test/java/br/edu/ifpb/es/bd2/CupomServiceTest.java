package br.edu.ifpb.es.bd2;

import br.edu.ifpb.es.bd2.dto.CupomRequest;
import br.edu.ifpb.es.bd2.dto.CupomResponse;
import br.edu.ifpb.es.bd2.dto.CupomValidacaoResponse;
import br.edu.ifpb.es.bd2.exception.CupomDuplicadoException;
import br.edu.ifpb.es.bd2.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.es.bd2.model.Cupom;
import br.edu.ifpb.es.bd2.model.StatusCupom;
import br.edu.ifpb.es.bd2.repository.CupomRepository;
import br.edu.ifpb.es.bd2.service.CupomService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CupomServiceTest {

    @Mock
    private CupomRepository repository;

    @InjectMocks
    private CupomService service;

    private Cupom cupom(String codigo, StatusCupom status, LocalDateTime expiracao) {
        Cupom c = new Cupom();
        c.setId("cup-1");
        c.setCodigo(codigo);
        c.setPercentualDesconto(new BigDecimal("10.00"));
        c.setDataExpiracao(expiracao);
        c.setStatus(status);
        return c;
    }

    private CupomRequest request(String codigo, StatusCupom status) {
        return new CupomRequest(codigo, new BigDecimal("10.00"), LocalDateTime.now().plusDays(10), status);
    }

    @Test
    @DisplayName("Deve criar o cupom com código normalizado e status ATIVO por padrão")
    void deveCriarCupomNormalizado() {
        when(repository.existsByCodigo("PROMO10")).thenReturn(false);
        when(repository.save(any(Cupom.class))).thenAnswer(i -> i.getArgument(0));

        CupomResponse criado = service.criar(request("  promo10 ", null));

        assertEquals("PROMO10", criado.codigo());
        assertEquals(StatusCupom.ATIVO, criado.status());
    }

    @Test
    @DisplayName("Deve rejeitar a criação de cupom com código já existente")
    void deveRejeitarCodigoDuplicado() {
        when(repository.existsByCodigo("PROMO10")).thenReturn(true);

        assertThrows(CupomDuplicadoException.class, () -> service.criar(request("promo10", null)));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Deve permitir atualizar o cupom mantendo o próprio código")
    void deveAtualizarMantendoCodigo() {
        when(repository.findById("cup-1")).thenReturn(Optional.of(
                cupom("PROMO10", StatusCupom.ATIVO, LocalDateTime.now().plusDays(1))));
        when(repository.save(any(Cupom.class))).thenAnswer(i -> i.getArgument(0));

        CupomResponse atualizado = service.atualizar("cup-1", request("promo10", StatusCupom.INATIVO));

        assertEquals(StatusCupom.INATIVO, atualizado.status());
        verify(repository, never()).existsByCodigo(any());
    }

    @Test
    @DisplayName("Deve rejeitar a troca de código para um já usado por outro cupom")
    void deveRejeitarTrocaParaCodigoExistente() {
        when(repository.findById("cup-1")).thenReturn(Optional.of(
                cupom("PROMO10", StatusCupom.ATIVO, LocalDateTime.now().plusDays(1))));
        when(repository.existsByCodigo("OUTRO")).thenReturn(true);

        assertThrows(CupomDuplicadoException.class, () -> service.atualizar("cup-1", request("outro", null)));
    }

    @Test
    @DisplayName("Deve lançar 404 ao buscar ou remover cupom inexistente")
    void deveLancarNaoEncontrado() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId("x"));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.deletar("x"));
    }

    @Test
    @DisplayName("Deve validar cupom ativo e dentro da validade")
    void deveValidarCupomAtivo() {
        when(repository.findByCodigo("PROMO10")).thenReturn(Optional.of(
                cupom("PROMO10", StatusCupom.ATIVO, LocalDateTime.now().plusDays(1))));

        CupomValidacaoResponse r = service.validar("promo10");

        assertTrue(r.valido());
        assertEquals(new BigDecimal("10.00"), r.percentualDesconto());
    }

    @Test
    @DisplayName("Deve recusar cupom inexistente, inativo ou sem código")
    void deveRecusarCupomInvalido() {
        when(repository.findByCodigo("NADA")).thenReturn(Optional.empty());
        when(repository.findByCodigo("OFF")).thenReturn(Optional.of(
                cupom("OFF", StatusCupom.INATIVO, LocalDateTime.now().plusDays(1))));

        assertFalse(service.validar("nada").valido());
        CupomValidacaoResponse inativo = service.validar("off");
        assertFalse(inativo.valido());
        assertNull(inativo.percentualDesconto());
        assertFalse(service.validar("  ").valido());
        assertFalse(service.validar(null).valido());
    }

    @Test
    @DisplayName("Deve marcar como EXPIRADO o cupom ativo com data de expiração vencida")
    void deveExpirarCupomVencido() {
        Cupom vencido = cupom("VELHO", StatusCupom.ATIVO, LocalDateTime.now().minusDays(1));
        when(repository.findByCodigo("VELHO")).thenReturn(Optional.of(vencido));

        CupomValidacaoResponse r = service.validar("velho");

        assertFalse(r.valido());
        ArgumentCaptor<Cupom> salvo = ArgumentCaptor.forClass(Cupom.class);
        verify(repository).save(salvo.capture());
        assertEquals(StatusCupom.EXPIRADO, salvo.getValue().getStatus());
    }
}
