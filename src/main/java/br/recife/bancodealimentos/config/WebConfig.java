
package br.recife.bancodealimentos.config;

import br.recife.bancodealimentos.seguranca.AutenticacaoInterceptor;
import br.recife.bancodealimentos.seguranca.LimiteRequisicoesInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LimiteRequisicoesInterceptor limite;
    private final AutenticacaoInterceptor autenticacao;
    private final String[] origensFrontend;

    public WebConfig(
            LimiteRequisicoesInterceptor limite,
            AutenticacaoInterceptor autenticacao,
            @Value("${app.cors.allowed-origin:http://localhost:4200}")
            String origemFrontend) {

        this.limite = limite;
        this.autenticacao = autenticacao;
        // Aceita uma ou mais origens separadas por vírgula (ex.: http://localhost:4200,https://meu-front.onrender.com)
        this.origensFrontend = java.util.Arrays.stream(origemFrontend.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(limite)
                .addPathPatterns(
                        "/pedidos",
                        "/pedidos/**",
                        "/doacoes",
                        "/doacoes/**",
                        "/entidades",
                        "/entidades/**",
                        "/equipe/**"
                )
                .order(0);

        registry.addInterceptor(autenticacao)
                .addPathPatterns("/equipe/**")
                .order(1);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        configurarCors(registry, "/pedidos", "POST");
        configurarCors(registry, "/pedidos/**", "GET");
        configurarCors(registry, "/doacoes", "POST");
        configurarCors(registry, "/entidades", "POST");
        configurarCors(registry, "/impacto", "GET");
    }

    private void configurarCors(
            CorsRegistry registry,
            String caminho,
            String metodo) {

        registry.addMapping(caminho)
                .allowedOrigins(origensFrontend)
                .allowedMethods(metodo, "OPTIONS")
                .allowedHeaders("Content-Type")
                .maxAge(1800);
    }
}
