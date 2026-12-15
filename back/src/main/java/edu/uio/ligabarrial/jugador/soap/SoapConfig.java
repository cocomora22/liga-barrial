package edu.uio.ligabarrial.jugador.soap;

import edu.uio.ligabarrial.auth.AuthService;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Publica el @WebService en /ws/jugadores (cxf.path=/ws) y protege /ws/* con SoapAuthFilter. */
@Configuration
public class SoapConfig {

    @Bean
    public Endpoint jugadorEndpoint(Bus bus, JugadorSoapService jugadorSoapService) {
        EndpointImpl endpoint = new EndpointImpl(bus, jugadorSoapService);
        endpoint.publish("/jugadores");
        return endpoint;
    }

    @Bean
    public FilterRegistrationBean<SoapAuthFilter> soapAuthFilter(AuthService authService) {
        FilterRegistrationBean<SoapAuthFilter> registro = new FilterRegistrationBean<>(new SoapAuthFilter(authService));
        registro.addUrlPatterns("/ws/*");
        return registro;
    }
}
