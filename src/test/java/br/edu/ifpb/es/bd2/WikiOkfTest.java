package br.edu.ifpb.es.bd2;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Revisão (lint) do LLM Wiki em wiki/, no formato OKF 0.3.
 *
 * Confere o que dá para conferir sem um LLM: frontmatter, notas de rodapé, links (inclusive para os
 * arquivos do repositório citados como fonte), índices e o formato do log. Um link quebrado aqui
 * costuma significar que o código mudou e o wiki ficou para trás.
 */
class WikiOkfTest {

    private static final Path RAIZ = Path.of("wiki");
    private static final Set<String> RESERVADOS = Set.of("index.md", "log.md");
    private static final Set<String> STATUS = Set.of("draft", "stable", "deprecated");
    private static final Pattern LINK = Pattern.compile("(?<!!)\\[([^\\]]*)]\\(([^)\\s]+)\\)");
    private static final Pattern ITEM_INDICE = Pattern.compile("^\\* \\[([^\\]]+)]\\(([^)]+)\\) - (.+)$");
    private static final Pattern NOTA = Pattern.compile("\\[\\^([^\\]]+)]");
    private static final Pattern DATA_LOG = Pattern.compile("^## (\\d{4}-\\d{2}-\\d{2})$");

    private static List<Path> arquivos;
    private static Map<Path, Map<String, Object>> conceitos;

    @BeforeAll
    static void carregar() throws IOException {
        assertTrue(Files.isDirectory(RAIZ), "Diretório wiki/ não encontrado");
        try (Stream<Path> s = Files.walk(RAIZ)) {
            arquivos = s.filter(p -> p.toString().endsWith(".md"))
                    .filter(p -> !p.getFileName().toString().startsWith("."))
                    .sorted().toList();
        }
        conceitos = new HashMap<>();
        for (Path arquivo : arquivos) {
            if (RESERVADOS.contains(arquivo.getFileName().toString())) {
                continue;
            }
            Map<String, Object> fm = frontmatter(ler(arquivo));
            if (fm != null && fm.get("type") != null) {
                conceitos.put(arquivo, fm);
            }
        }
        assertFalse(conceitos.isEmpty(), "O wiki não tem nenhuma página");
    }

    @Test
    void indiceDaRaizDeclaraOPacote() throws IOException {
        Map<String, Object> fm = frontmatter(ler(RAIZ.resolve("index.md")));
        assertNotNull(fm, "wiki/index.md precisa de frontmatter com okf_version");
        assertEquals("0.3", fm.get("okf_version"), "okf_version deve ser a string \"0.3\"");
        assertTexto(fm.get("title"), "title do pacote");
        assertTexto(fm.get("description"), "description do pacote");
    }

    @Test
    void todaPaginaMarkdownEConceitoOuEsquema() throws IOException {
        for (Path arquivo : arquivos) {
            String nome = arquivo.getFileName().toString();
            if (RESERVADOS.contains(nome) || conceitos.containsKey(arquivo)) {
                continue;
            }
            // Arquivos sem type são ignorados pelo OKF; só o esquema pode ficar assim.
            assertEquals("AGENTS.md", nome, arquivo + " não tem 'type' no frontmatter");
            assertEquals(RAIZ.resolve("AGENTS.md"), arquivo);
        }
    }

    @Test
    void frontmatterDosConceitos() {
        conceitos.forEach((arquivo, fm) -> {
            String onde = arquivo.toString();
            assertTexto(fm.get("type"), onde + ": type");
            assertTexto(fm.get("title"), onde + ": title");
            assertTexto(fm.get("description"), onde + ": description");
            Object status = fm.get("status");
            assertTrue(status == null || STATUS.contains(status.toString()), onde + ": status inválido " + status);
            Map<?, ?> generated = assertMapa(fm.get("generated"), onde + ": generated");
            assertTexto(generated.get("by"), onde + ": generated.by");
            assertNotNull(generated.get("at"), onde + ": generated.at");
            assertTrue(LocalDate.parse(generated.get("at").toString()).getYear() >= 2026, onde + ": generated.at");
        });
    }

    @Test
    void notasDeRodapeBatemComAsFontes() throws IOException {
        for (Map.Entry<Path, Map<String, Object>> e : conceitos.entrySet()) {
            String onde = e.getKey().toString();
            String corpo = corpo(ler(e.getKey()));
            Object lista = e.getValue().get("sources");
            assertTrue(lista instanceof List<?> l && !l.isEmpty(), onde + ": sources vazio");
            Set<String> ids = new LinkedHashSet<>();
            for (Object fonte : (List<?>) lista) {
                Map<?, ?> f = assertMapa(fonte, onde + ": item de sources");
                assertTexto(f.get("resource"), onde + ": sources[].resource");
                String id = String.valueOf(f.get("id"));
                assertTrue(ids.add(id), onde + ": id de fonte repetido " + id);
                assertTrue(corpo.contains("\n[^" + id + "]: "), onde + ": falta a definição da nota [^" + id + "]");
            }
            // Definições ficam no início da linha; o resto do texto só cita.
            Matcher m = NOTA.matcher(semCodigo(corpo.replaceAll("(?m)^\\[\\^[^\\]]+]:.*$", "")));
            Set<String> usadas = new LinkedHashSet<>();
            while (m.find()) {
                usadas.add(m.group(1));
            }
            assertEquals(ids, usadas, onde + ": as notas citadas no texto devem ser exatamente os ids de sources");
        }
    }

    @Test
    void linksApontamParaArquivosExistentes() throws IOException {
        List<String> quebrados = new ArrayList<>();
        for (Path arquivo : arquivos) {
            String texto = semCodigo(ler(arquivo));
            assertFalse(texto.contains("[["), arquivo + ": use links Markdown, não [[wikilinks]]");
            Matcher m = LINK.matcher(texto);
            while (m.find()) {
                String alvo = m.group(2);
                if (alvo.matches("^[a-zA-Z][a-zA-Z0-9+.-]*:.*")) {
                    continue; // URL absoluta
                }
                alvo = alvo.replaceFirst("#.*$", "").replace("%20", " ");
                if (alvo.isEmpty()) {
                    continue;
                }
                Path destino = alvo.startsWith("/") ? RAIZ.resolve(alvo.substring(1)) : arquivo.getParent().resolve(alvo);
                if (!Files.exists(destino.normalize())) {
                    quebrados.add(arquivo + " -> " + m.group(2));
                }
            }
        }
        assertTrue(quebrados.isEmpty(), "Links quebrados:\n" + String.join("\n", quebrados));
    }

    @Test
    void indicesListamTodasAsPaginasComADescricaoDelas() throws IOException {
        Map<Path, String[]> raiz = itensDoIndice(RAIZ.resolve("index.md"));
        for (Map.Entry<Path, Map<String, Object>> e : conceitos.entrySet()) {
            Path pagina = e.getKey().normalize();
            String titulo = e.getValue().get("title").toString();
            String descricao = e.getValue().get("description").toString();
            assertItem(raiz, pagina, titulo, descricao, "wiki/index.md");

            Path indicePasta = pagina.getParent().resolve("index.md");
            if (!indicePasta.equals(RAIZ.resolve("index.md"))) {
                assertTrue(Files.exists(indicePasta), "Falta " + indicePasta);
                assertItem(itensDoIndice(indicePasta), pagina, titulo, descricao, indicePasta.toString());
            }
        }
    }

    @Test
    void indicesDeSubpastaNaoTemFrontmatter() throws IOException {
        for (Path arquivo : arquivos) {
            if (arquivo.getFileName().toString().equals("index.md") && !arquivo.equals(RAIZ.resolve("index.md"))) {
                assertFalse(ler(arquivo).startsWith("---"), arquivo + " não pode ter frontmatter");
            }
        }
    }

    @Test
    void logTemDatasIsoDaMaisRecenteParaAMaisAntiga() throws IOException {
        String log = ler(RAIZ.resolve("log.md"));
        assertFalse(log.startsWith("---"), "log.md não pode ter frontmatter");
        List<LocalDate> datas = new ArrayList<>();
        for (String linha : log.split("\n")) {
            if (linha.startsWith("## ")) {
                Matcher m = DATA_LOG.matcher(linha.strip());
                assertTrue(m.matches(), "Título do log fora do formato '## AAAA-MM-DD': " + linha);
                datas.add(LocalDate.parse(m.group(1)));
            }
        }
        assertFalse(datas.isEmpty(), "log.md sem nenhuma data");
        for (int i = 1; i < datas.size(); i++) {
            assertTrue(datas.get(i).isBefore(datas.get(i - 1)), "Datas do log fora de ordem: " + datas);
        }
    }

    // ---------------------------------------------------------------- apoio

    private static void assertItem(Map<Path, String[]> itens, Path pagina, String titulo, String descricao, String indice) {
        String[] item = itens.get(pagina);
        if (item == null) {
            fail(indice + " não lista " + pagina);
        }
        assertEquals(titulo, item[0], indice + ": título de " + pagina);
        assertEquals(descricao, item[1], indice + ": a descrição de " + pagina + " deve ser igual à do frontmatter");
    }

    private static Map<Path, String[]> itensDoIndice(Path indice) throws IOException {
        Map<Path, String[]> itens = new HashMap<>();
        for (String linha : corpo(ler(indice)).split("\n")) {
            Matcher m = ITEM_INDICE.matcher(linha.strip());
            if (m.matches()) {
                Path alvo = indice.getParent().resolve(m.group(2)).normalize();
                itens.put(alvo, new String[]{m.group(1), m.group(3)});
            }
        }
        return itens;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> frontmatter(String texto) {
        if (!texto.startsWith("---\n")) {
            return null;
        }
        int fim = texto.indexOf("\n---\n", 4);
        assertTrue(fim > 0, "Frontmatter sem fechamento");
        Object yaml = new Yaml().load(texto.substring(4, fim));
        assertTrue(yaml instanceof Map, "Frontmatter deve ser um mapa YAML");
        Map<String, Object> mapa = (Map<String, Object>) yaml;
        // O SnakeYAML lê datas como Date; o teste compara como texto ISO.
        if (mapa.get("generated") instanceof Map<?, ?> g && g.get("at") instanceof java.util.Date d) {
            ((Map<String, Object>) g).put("at", d.toInstant().atZone(java.time.ZoneOffset.UTC).toLocalDate().toString());
        }
        return mapa;
    }

    private static String corpo(String texto) {
        if (!texto.startsWith("---\n")) {
            return texto;
        }
        return texto.substring(texto.indexOf("\n---\n", 4) + 5);
    }

    /** Remove blocos de código e trechos entre crases, onde colchetes não são links. */
    private static String semCodigo(String texto) {
        return texto.replaceAll("(?s)```.*?```", "").replaceAll("`[^`\n]*`", "");
    }

    private static String ler(Path arquivo) throws IOException {
        return Files.readString(arquivo, StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static void assertTexto(Object valor, String campo) {
        assertTrue(valor != null && !valor.toString().isBlank(), campo + " é obrigatório");
    }

    private static Map<?, ?> assertMapa(Object valor, String campo) {
        assertTrue(valor instanceof Map, campo + " deve ser um mapa");
        return (Map<?, ?>) valor;
    }
}
