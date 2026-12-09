package br.edu.ifpb.es.bd2;

import br.edu.ifpb.es.bd2.model.Cupom;
import br.edu.ifpb.es.bd2.model.StatusCupom;
import br.edu.ifpb.es.bd2.repository.AvaliacaoRepository;
import br.edu.ifpb.es.bd2.repository.CarrinhoRepository;
import br.edu.ifpb.es.bd2.repository.CategoriaRepository;
import br.edu.ifpb.es.bd2.repository.CupomRepository;
import br.edu.ifpb.es.bd2.repository.PedidoRepository;
import br.edu.ifpb.es.bd2.repository.ProdutoRepository;
import br.edu.ifpb.es.bd2.repository.UsuarioRepository;
import br.edu.ifpb.es.bd2.service.SeedService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeedServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private CarrinhoRepository carrinhoRepository;
    @Mock private CupomRepository cupomRepository;
    @Mock private PedidoRepository pedidoRepository;
    @Mock private AvaliacaoRepository avaliacaoRepository;

    @InjectMocks
    private SeedService service;

    @Test
    @DisplayName("Deve limpar as 7 coleções, removendo os dependentes antes de usuários e produtos")
    void deveLimparTodasAsColecoes() {
        service.limparTudo();

        InOrder ordem = inOrder(avaliacaoRepository, pedidoRepository, carrinhoRepository, cupomRepository,
                produtoRepository, usuarioRepository, categoriaRepository);
        ordem.verify(avaliacaoRepository).deleteAll();
        ordem.verify(pedidoRepository).deleteAll();
        ordem.verify(carrinhoRepository).deleteAll();
        ordem.verify(cupomRepository).deleteAll();
        ordem.verify(produtoRepository).deleteAll();
        ordem.verify(usuarioRepository).deleteAll();
        ordem.verify(categoriaRepository).deleteAll();
    }

    @Test
    @DisplayName("Deve popular cupons com ativos, inativo e expirado")
    @SuppressWarnings("unchecked")
    void devePopularCupons() {
        when(categoriaRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));
        when(usuarioRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        service.popularBanco();

        ArgumentCaptor<List<Cupom>> captor = ArgumentCaptor.forClass(List.class);
        verify(cupomRepository).saveAll(captor.capture());
        Map<String, Cupom> cupons = captor.getValue().stream()
                .collect(Collectors.toMap(Cupom::getCodigo, Function.identity()));

        assertEquals(4, cupons.size());
        assertEquals(StatusCupom.ATIVO, cupons.get("BEMVINDO10").getStatus());
        assertEquals(StatusCupom.ATIVO, cupons.get("FRETE15").getStatus());
        assertEquals(StatusCupom.INATIVO, cupons.get("BLACKFRIDAY30").getStatus());
        assertEquals(StatusCupom.EXPIRADO, cupons.get("VERAO2025").getStatus());
        assertTrue(cupons.get("BEMVINDO10").getDataExpiracao().isAfter(LocalDateTime.now()));
        assertTrue(cupons.get("VERAO2025").getDataExpiracao().isBefore(LocalDateTime.now()));
    }
}
