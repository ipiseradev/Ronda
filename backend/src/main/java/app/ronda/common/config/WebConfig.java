package app.ronda.common.config;

import app.ronda.common.limite.LimitadorDeSolicitudes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LimitadorDeSolicitudes limitador;
    private final int authPorMinuto;

    public WebConfig(LimitadorDeSolicitudes limitador,
                     @Value("${ronda.limites.auth-por-minuto}") int authPorMinuto) {
        this.limitador = limitador;
        this.authPorMinuto = authPorMinuto;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                limitador.consumir("auth:" + request.getRemoteAddr(), authPorMinuto);
                return true;
            }
        }).addPathPatterns("/api/v1/auth/**");
    }
}
