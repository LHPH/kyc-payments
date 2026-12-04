package com.kyc.payments.configuration;

import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.integration.ip.tcp.connection.DefaultTcpNetSSLSocketFactorySupport;
import org.springframework.integration.ip.tcp.connection.DefaultTcpSocketSupport;
import org.springframework.integration.ip.tcp.connection.TcpSSLContextSupport;
import org.springframework.integration.ip.tcp.connection.TcpSocketFactorySupport;
import org.springframework.integration.ip.tcp.connection.TcpSocketSupport;

@Configuration
@Profile("prod")
public class SSLConfig {

    @Bean
    public TcpSocketSupport tcpSocketSupport(){

        return new DefaultTcpSocketSupport(false);
    }

    @Bean
    public TcpSSLContextSupport tcpSSLContextSupport(SslBundles sslBundles){
        return ()-> sslBundles.getBundle("kyc-bundle").createSslContext();
    }

    @Bean
    @Primary
    public TcpSocketFactorySupport tcpSocketFactorySupport(TcpSSLContextSupport tcpSSLContextSupport){
        return new DefaultTcpNetSSLSocketFactorySupport(tcpSSLContextSupport);
    }

}
