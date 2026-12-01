package com.bancoalimentos.doacao_service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventoPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventoPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public EventoPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publicar(String tipo, Doacao doacao) {
        DoacaoEvento evento = new DoacaoEvento(
                tipo,
                doacao.getId(),
                doacao.getAlimento(),
                doacao.getNomeDoador(),
                doacao.getStatus().name(),
                Instant.now().toString());

        String chave = "doacao." + tipo.toLowerCase();

        try {
            rabbitTemplate.convertAndSend(MensageriaConfig.EXCHANGE, chave, evento);
            log.info("Evento publicado: {} (doação {})", chave, doacao.getId());
        } catch (AmqpException e) {
            log.warn("Não foi possível publicar o evento {}: {}", chave, e.getMessage());
        }
    }
}