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

@SpringBootTest
class DoacoesApiTest {

    @Autowired private WebApplicationContext contexto;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void criaDoacaoSemExporDadosPessoaisNaResposta() throws Exception {
        String corpo = """
                {"nomeDoador":"Mercado Boa Compra","tipoDoador":"EMPRESA",
                 "contato":"81 99999-0000","descricaoAlimentos":"Arroz e feijão",
                 "quantidadeAproximada":"50 kg","formaEntrega":"LEVA_AO_BANCO","consentimentoLgpd":true}
                """;
        mvc.perform(post("/doacoes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.contato").doesNotExist());
    }

    @Test
    void recusaDoacaoSemCamposObrigatorios() throws Exception {
        mvc.perform(post("/doacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"consentimentoLgpd\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nomeDoador").exists())
                .andExpect(jsonPath("$.erros.descricaoAlimentos").exists());
    }

    @Test
    void exigeFormaDeEntrega() throws Exception {
        String corpo = """
                {"nomeDoador":"Ana","tipoDoador":"PESSOA_FISICA","contato":"81 98888-0000",
                 "descricaoAlimentos":"Frutas","consentimentoLgpd":true}
                """;
        mvc.perform(post("/doacoes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.formaEntrega").exists());
    }

    @Test
    void aceitaQuantidadeEmTextoLivre() throws Exception {
        String corpo = """
                {"nomeDoador":"Feira do Bairro","tipoDoador":"FEIRA","contato":"81 97777-0000",
                 "descricaoAlimentos":"Hortaliças","quantidadeAproximada":"10 caixas",
                 "formaEntrega":"PRECISA_COLETA","bairroOuLocal":"Boa Viagem","consentimentoLgpd":true}
                """;
        mvc.perform(post("/doacoes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
    }

    @Test
    void exigeConsentimento() throws Exception {
        String corpo = """
                {"nomeDoador":"Ana","tipoDoador":"PESSOA_FISICA","contato":"81 98888-0000",
                 "descricaoAlimentos":"Frutas","formaEntrega":"PRECISA_COLETA","consentimentoLgpd":false}
                """;
        mvc.perform(post("/doacoes").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.consentimentoLgpd").exists());
    }
}