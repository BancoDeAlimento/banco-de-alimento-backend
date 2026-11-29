package br.recife.bancodealimentos.servico;

import br.recife.bancodealimentos.dominio.FaixaIdade;
import br.recife.bancodealimentos.dominio.FormaEntrega;
import br.recife.bancodealimentos.dominio.TipoContato;
import br.recife.bancodealimentos.dominio.TipoDoador;
import br.recife.bancodealimentos.dominio.TipoEntidade;
import br.recife.bancodealimentos.repositorio.PedidoRepository;
import br.recife.bancodealimentos.web.dto.DoacaoRequest;
import br.recife.bancodealimentos.web.dto.EntidadeRequest;
import br.recife.bancodealimentos.web.dto.PedidoRequest;
import br.recife.bancodealimentos.web.dto.RespostaCadunico;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Cria alguns registros de exemplo quando app.dados-demonstracao=true e o banco está vazio.
 * Usa os mesmos serviços da API (cifragem, auditoria e regras valem igual). Serve para a
 * demonstração: no Render o H2 é em memória e começa vazio a cada reinício.
 */
@Component
public class DadosDemonstracao implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosDemonstracao.class);

    private final boolean ativo;
    private final PedidoRepository pedidos;
    private final PedidoService pedidoService;
    private final DoacaoService doacaoService;
    private final EntidadeService entidadeService;

    public DadosDemonstracao(@Value("${app.dados-demonstracao:false}") boolean ativo,
                             PedidoRepository pedidos,
                             PedidoService pedidoService,
                             DoacaoService doacaoService,
                             EntidadeService entidadeService) {
        this.ativo = ativo;
        this.pedidos = pedidos;
        this.pedidoService = pedidoService;
        this.doacaoService = doacaoService;
        this.entidadeService = entidadeService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!ativo || pedidos.count() > 0) {
            return;
        }

        pedidoService.criar(new PedidoRequest("Maria (demonstração)", "Ibura", 4, FaixaIdade.DE_18_A_59,
                "81 90000-0001", TipoContato.TELEFONE, null, null, RespostaCadunico.SIM, null, true), null);
        pedidoService.criar(new PedidoRequest("Zé (demonstração)", "Perto da Ponte da Boa Vista", 1,
                FaixaIdade.A_PARTIR_60, null, null, null, null, RespostaCadunico.NAO_SEI, null, true), null);
        pedidoService.criar(new PedidoRequest("Joana (demonstração)", "Alto José do Pinho", 3, FaixaIdade.DE_12_A_17,
                "CRAS Alto José do Pinho", TipoContato.RECADO_CRAS_ENTIDADE, null, null, RespostaCadunico.NAO,
                "CRAS Alto José do Pinho", true), null);

        doacaoService.criar(new DoacaoRequest("Mercado Boa Compra (demonstração)", TipoDoador.EMPRESA,
                "81 90000-0002", "Arroz e feijão", "50 kg", FormaEntrega.PRECISA_COLETA, "Boa Viagem", null, true));
        doacaoService.criar(new DoacaoRequest("Feira da Madalena (demonstração)", TipoDoador.FEIRA,
                "81 90000-0003", "Hortaliças e frutas", "10 caixas", FormaEntrega.LEVA_AO_BANCO, null, null, true));

        entidadeService.criar(new EntidadeRequest("Cozinha Solidária Esperança (demonstração)",
                TipoEntidade.COZINHA_SOLIDARIA, "11.222.333/0001-81", "81 90000-0004", "Ibura", 2020,
                "Refeições diárias para 80 pessoas", true));
        entidadeService.criar(new EntidadeRequest("Associação Mãos Amigas (demonstração)", TipoEntidade.OSC,
                null, "81 90000-0005", "Várzea", 2015, null, true));

        log.info("Dados de demonstração criados (3 pedidos, 2 doações, 2 entidades).");
    }
}
