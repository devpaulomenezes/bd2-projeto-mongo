package br.edu.ifpb.es.bd2.service;

import br.edu.ifpb.es.bd2.model.Categoria;
import br.edu.ifpb.es.bd2.model.Cupom;
import br.edu.ifpb.es.bd2.model.EnderecoEmbedded;
import br.edu.ifpb.es.bd2.model.Produto;
import br.edu.ifpb.es.bd2.model.Role;
import br.edu.ifpb.es.bd2.model.StatusCupom;
import br.edu.ifpb.es.bd2.model.Usuario;
import br.edu.ifpb.es.bd2.repository.AvaliacaoRepository;
import br.edu.ifpb.es.bd2.repository.CarrinhoRepository;
import br.edu.ifpb.es.bd2.repository.CategoriaRepository;
import br.edu.ifpb.es.bd2.repository.CupomRepository;
import br.edu.ifpb.es.bd2.repository.PedidoRepository;
import br.edu.ifpb.es.bd2.repository.ProdutoRepository;
import br.edu.ifpb.es.bd2.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SeedService {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;
    private final CarrinhoRepository carrinhoRepository;
    private final CupomRepository cupomRepository;
    private final PedidoRepository pedidoRepository;
    private final AvaliacaoRepository avaliacaoRepository;

    public SeedService(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
                       ProdutoRepository produtoRepository, CarrinhoRepository carrinhoRepository,
                       CupomRepository cupomRepository, PedidoRepository pedidoRepository,
                       AvaliacaoRepository avaliacaoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
        this.carrinhoRepository = carrinhoRepository;
        this.cupomRepository = cupomRepository;
        this.pedidoRepository = pedidoRepository;
        this.avaliacaoRepository = avaliacaoRepository;
    }

    /**
     * Limpa as 7 coleções do marketplace. Pedidos, carrinhos e avaliações dependem de usuários e
     * produtos, por isso são removidos primeiro.
     */
    public void limparTudo() {
        avaliacaoRepository.deleteAll();
        pedidoRepository.deleteAll();
        carrinhoRepository.deleteAll();
        cupomRepository.deleteAll();
        produtoRepository.deleteAll();
        usuarioRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    public void popularBanco() {
        // População de Categorias
        List<Categoria> categorias = new ArrayList<>();
        categorias.add(Categoria.builder().nome("Eletrônicos").descricao("Dispositivos eletrônicos em geral").build());
        categorias.add(Categoria.builder().nome("Informática").descricao("Computadores, peças e acessórios").build());
        categorias.add(Categoria.builder().nome("Livros").descricao("Livros impressos e digitais").build());
        categorias.add(Categoria.builder().nome("Moda").descricao("Roupas, calçados e acessórios").build());
        categorias.add(Categoria.builder().nome("Casa e Cozinha").descricao("Utensílios, móveis e decoração").build());
        categorias.add(Categoria.builder().nome("Esporte e Lazer").descricao("Artigos esportivos e suplementos").build());
        categorias = categoriaRepository.saveAll(categorias);

        // População de Usuários
        List<Usuario> usuarios = new ArrayList<>();

        // 1 ADMIN
        usuarios.add(criarUsuario("Admin Master", "admin@marketplace.com", Role.ADMIN));

        // 2 VENDEDOR
        usuarios.add(criarUsuario("Vendedor João", "joao.vendedor@marketplace.com", Role.VENDEDOR));
        usuarios.add(criarUsuario("Vendedora Maria", "maria.vendedora@marketplace.com", Role.VENDEDOR));

        // 5 CLIENTE
        usuarios.add(criarUsuario("Cliente Carlos", "carlos.cliente@email.com", Role.CLIENTE));
        usuarios.add(criarUsuario("Cliente Ana", "ana.cliente@email.com", Role.CLIENTE));
        usuarios.add(criarUsuario("Cliente Pedro", "pedro.cliente@email.com", Role.CLIENTE));
        usuarios.add(criarUsuario("Cliente Julia", "julia.cliente@email.com", Role.CLIENTE));
        usuarios.add(criarUsuario("Cliente Roberto", "roberto.cliente@email.com", Role.CLIENTE));

        usuarios = usuarioRepository.saveAll(usuarios);

        // População de Produtos
        Usuario joao = usuarios.get(1);
        Usuario maria = usuarios.get(2);
        List<Produto> produtos = new ArrayList<>();
        produtos.add(criarProduto("Smartphone X10", "Tela de 6,5 polegadas e 128 GB", "2499.90", 25, categorias.get(0), joao));
        produtos.add(criarProduto("Notebook Pro 14", "16 GB de RAM e SSD de 512 GB", "4599.90", 10, categorias.get(1), joao));
        produtos.add(criarProduto("Clean Code", "Livro sobre boas práticas de programação", "89.90", 40, categorias.get(2), maria));
        produtos.add(criarProduto("Tênis de Corrida", "Tênis leve para treinos diários", "299.90", 30, categorias.get(3), maria));
        produtos.add(criarProduto("Air Fryer 4L", "Fritadeira elétrica sem óleo", "399.90", 15, categorias.get(4), joao));
        produtos.add(criarProduto("Bola de Futebol", "Bola oficial tamanho 5", "129.90", 50, categorias.get(5), maria));
        produtoRepository.saveAll(produtos);

        // População de Cupons (carrinhos, pedidos e avaliações nascem do uso da API)
        LocalDateTime agora = LocalDateTime.now();
        List<Cupom> cupons = new ArrayList<>();
        cupons.add(criarCupom("BEMVINDO10", "10.00", agora.plusMonths(6), StatusCupom.ATIVO));
        cupons.add(criarCupom("FRETE15", "15.00", agora.plusMonths(1), StatusCupom.ATIVO));
        cupons.add(criarCupom("BLACKFRIDAY30", "30.00", agora.plusMonths(3), StatusCupom.INATIVO));
        cupons.add(criarCupom("VERAO2025", "20.00", agora.minusMonths(1), StatusCupom.EXPIRADO));
        cupomRepository.saveAll(cupons);
    }

    private Cupom criarCupom(String codigo, String percentual, LocalDateTime expiracao, StatusCupom status) {
        Cupom cupom = new Cupom();
        cupom.setCodigo(codigo);
        cupom.setPercentualDesconto(new BigDecimal(percentual));
        cupom.setDataExpiracao(expiracao);
        cupom.setStatus(status);
        return cupom;
    }

    private Produto criarProduto(String nome, String descricao, String preco, int estoque, Categoria categoria, Usuario vendedor) {
        return Produto.builder()
                .nome(nome)
                .descricao(descricao)
                .preco(new BigDecimal(preco))
                .estoque(estoque)
                .categoriaId(categoria.getId())
                .categoriaNome(categoria.getNome())
                .vendedorId(vendedor.getId())
                .vendedorNome(vendedor.getNome())
                .build();
    }

    private Usuario criarUsuario(String nome, String email, Role role) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setRole(role);
        
        EnderecoEmbedded endereco = new EnderecoEmbedded();
        endereco.setLogradouro("Rua Fictícia");
        endereco.setNumero("123");
        endereco.setBairro("Centro");
        endereco.setCidade("João Pessoa");
        endereco.setEstado("PB");
        endereco.setCep("58000-000");
        
        usuario.setEnderecos(new ArrayList<>(List.of(endereco)));
        
        return usuario;
    }
}
