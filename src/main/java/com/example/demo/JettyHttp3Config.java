package com.example.demo;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.eclipse.jetty.http3.server.HTTP3ServerConnectionFactory;
import org.eclipse.jetty.quic.server.QuicServerConnector;
import org.eclipse.jetty.quic.server.ServerQuicConfiguration;
import org.eclipse.jetty.server.HttpConfiguration;
import org.eclipse.jetty.server.SecureRequestCustomizer;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.springframework.boot.web.embedded.jetty.JettyServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JettyHttp3Config {

    @Bean
    public JettyServletWebServerFactory jettyServletWebServerFactory() {
        JettyServletWebServerFactory factory = new JettyServletWebServerFactory();
        
        // Desabilitar o conector padrão do Spring Boot
        factory.setPort(-1);
        
        factory.addServerCustomizers(server -> {
            // Remover todos os conectores existentes
            for (var connector : server.getConnectors()) {
                server.removeConnector(connector);
            }
            
            // Configurar SSL Context Factory
            SslContextFactory.Server sslContextFactory = new SslContextFactory.Server();
            sslContextFactory.setKeyStorePath("src/main/resources/keystore.p12");
            sslContextFactory.setKeyStorePassword("your-password");
            sslContextFactory.setKeyStoreType("PKCS12");
            sslContextFactory.setIncludeProtocols("TLSv1.3", "TLSv1.2");
            
            // Configurar HTTP Configuration para HTTP/3
            HttpConfiguration httpConfig = new HttpConfiguration();
            httpConfig.setSecureScheme("https");
            httpConfig.setSecurePort(8444);
            httpConfig.addCustomizer(new SecureRequestCustomizer());
            
            // Configurar HTTP/3 com QUIC (porta 8444)
            Path pemWorkDir = Paths.get(System.getProperty("java.io.tmpdir"), "jetty-quic");
            try {
                java.nio.file.Files.createDirectories(pemWorkDir);
            } catch (Exception e) {
                throw new RuntimeException("Failed to create PEM work directory", e);
            }
            ServerQuicConfiguration serverQuicConfig = new ServerQuicConfiguration(sslContextFactory, pemWorkDir);
            
            // Criar conector HTTP/3
            HTTP3ServerConnectionFactory http3Factory = new HTTP3ServerConnectionFactory(serverQuicConfig);
            QuicServerConnector http3Connector = new QuicServerConnector(server, serverQuicConfig, http3Factory);
            http3Connector.setPort(8444);
            server.addConnector(http3Connector);
        });
        
        return factory;
    }
}