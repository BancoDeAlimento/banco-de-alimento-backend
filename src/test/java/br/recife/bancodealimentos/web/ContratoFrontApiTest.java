package br.recife.bancodealimentos.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Trava o contrato combinado com o frontend: os JSONs abaixo são exatamente o que as telas
 * enviam depois de traduzir os valores (ex.: "nao-sei" vira NAO_SEI). Se um destes testes quebrar,
 * a mudança afeta o front e precisa ser combinada com ele.
 */
@SpringBootTest
class ContratoFrontApiTest {

    @Autowired private WebApplicationContext contexto;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private void enviar(String rota, String corpo, int statusEsperado) throws Exception {
        mvc.perform(post(rota).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().is(statusEsperado));
    }

    // ---------------------------------------------------------------- pedido

    @Test
    void pedidoComTelefone() throws Exception {
        enviar("/pedidos", """
                {"nomeOuApelido":"Zé","bairroOuReferencia":"Ibura","numPessoas":3,
                 "faixaIdade":"DE_18_A_59","contato":"81 99999-0000","tipoContato":"TELEFONE",
                 "cadunico":"SIM","consentimentoLgpd":true}
                """, 201);
    }

    @Test
    void pedidoComRecadoNaoEnviaContatoNemTipo() throws Exception {
        enviar("/pedidos", """
                {"nomeOuApelido":"Maria","bairroOuReferencia":"Perto do mercado","numPessoas":5,
                 "faixaIdade":"A_PARTIR_60","cadunico":"NAO_SEI","consentimentoLgpd":true}
                """, 201);
    }

    @Test
    void pedidoAceitaTodasAsFaixasDeIdadeDoFigma() throws Exception {
        for (String faixa : new String[]{"ATE_11", "DE_12_A_17", "DE_18_A_59", "A_PARTIR_60"}) {
            enviar("/pedidos", """
                    {"nomeOuApelido":"Teste","bairroOuReferencia":"Centro","numPessoas":1,
                     "faixaIdade":"%s","consentimentoLgpd":true}
                    """.formatted(faixa), 201);
        }
    }

    @Test
    void pedidoRecusaFaixaDeIdadeAntiga() throws Exception {
        enviar("/pedidos", """
                {"nomeOuApelido":"Teste","bairroOuReferencia":"Centro","numPessoas":1,
                 "faixaIdade":"MENOR_18","consentimentoLgpd":true}
                """, 400);
    }

    @Test
    void pedidoExigeContatoETipoJuntos() throws Exception {
        enviar("/pedidos", """
                {"nomeOuApelido":"Teste","bairroOuReferencia":"Centro","numPessoas":1,
                 "contato":"81 99999-0000","consentimentoLgpd":true}
                """, 400);
    }

    @Test
    void pedidoSemConsentimentoRetornaErroNoCampo() throws Exception {
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nomeOuApelido":"Teste","bairroOuReferencia":"Centro","numPessoas":1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.consentimentoLgpd").exists());
    }

    // ---------------------------------------------------------------- doação

    @Test
    void doacaoDePessoaQueLevaOsAlimentos() throws Exception {
        enviar("/doacoes", """
                {"nomeDoador":"Ana","tipoDoador":"PESSOA_FISICA","contato":"81 98888-0000",
                 "descricaoAlimentos":"Arroz e feijão","quantidadeAproximada":"30 kg",
                 "formaEntrega":"LEVA_AO_BANCO","consentimentoLgpd":true}
                """, 201);
    }

    @Test
    void doacaoSemLocalDeColetaEhAceita() throws Exception {
        // O front ainda não pede o endereço: a equipe combina a coleta pelo contato.
        enviar("/doacoes", """
                {"nomeDoador":"Padaria Central","tipoDoador":"EMPRESA","contato":"81 97777-0000",
                 "descricaoAlimentos":"Pães","formaEntrega":"PRECISA_COLETA","consentimentoLgpd":true}
                """, 201);
    }

    // ---------------------------------------------------------------- entidade

    @Test
    void entidadeSemCnpjMasComAnoDeInicio() throws Exception {
        enviar("/entidades", """
                {"nome":"Cozinha da Vila","tipo":"COZINHA_SOLIDARIA","contato":"81 96666-0000",
                 "bairro":"Ibura","anoInicio":2020,"descricaoAtividades":"Refeições diárias",
                 "consentimentoLgpd":true}
                """, 201);
    }

    @Test
    void entidadeComCnpjAlfanumerico() throws Exception {
        enviar("/entidades", """
                {"nome":"OSC Nova","tipo":"OSC","documento":"12.ABC.345/01DE-35",
                 "contato":"81 95555-0000","bairro":"Várzea","consentimentoLgpd":true}
                """, 201);
    }
}
