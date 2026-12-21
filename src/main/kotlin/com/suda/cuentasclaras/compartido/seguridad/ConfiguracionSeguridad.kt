package com.suda.cuentasclaras.compartido.seguridad

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.web.servlet.HandlerExceptionResolver

private val RUTAS_PUBLICAS = arrayOf(
    "/api/auth/registro",
    "/api/auth/inicio-sesion",
    "/api/auth/refrescar",
    "/api/auth/cerrar-sesion",
)

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class ConfiguracionSeguridad(
    @param:Qualifier("handlerExceptionResolver")
    private val resolutorErrores: HandlerExceptionResolver,
) {

    @Bean
    fun cadenaFiltros(http: HttpSecurity): SecurityFilterChain {
        val puntoEntrada = AuthenticationEntryPoint { solicitud, respuesta, ex ->
            resolutorErrores.resolveException(solicitud, respuesta, null, ex)
        }
        val accesoDenegado = AccessDeniedHandler { solicitud, respuesta, ex ->
            resolutorErrores.resolveException(solicitud, respuesta, null, ex)
        }

        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.POST, *RUTAS_PUBLICAS).permitAll()
                    .anyRequest().authenticated()
            }
            .oauth2ResourceServer {
                it.jwt { jwt -> jwt.jwtAuthenticationConverter(convertidorAutenticacion()) }
                    .authenticationEntryPoint(puntoEntrada)
                    .accessDeniedHandler(accesoDenegado)
            }
            .exceptionHandling {
                it.authenticationEntryPoint(puntoEntrada).accessDeniedHandler(accesoDenegado)
            }
        return http.build()
    }

    @Bean
    fun codificadorClaves(): PasswordEncoder = BCryptPasswordEncoder()

    private fun convertidorAutenticacion(): JwtAuthenticationConverter {
        val autoridades = JwtGrantedAuthoritiesConverter().apply {
            setAuthoritiesClaimName("autoridades")
            setAuthorityPrefix("")
        }
        return JwtAuthenticationConverter().apply { setJwtGrantedAuthoritiesConverter(autoridades) }
    }
}