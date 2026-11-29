package com.duoc.solicitudes_ms.integration;

import com.duoc.solicitudes_ms.model.Solicitud;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
public class SolicitudSqsPublisher {

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final String queueUrl;

    public SolicitudSqsPublisher(
            SqsClient sqsClient,
            ObjectMapper objectMapper,
            @Value("${aws.sqs.queue-url}") String queueUrl) {
        this.sqsClient = sqsClient;
        this.objectMapper = objectMapper;
        this.queueUrl = queueUrl;
    }

    public String publicar(Solicitud solicitud) {
        SolicitudCreadaEvent evento = new SolicitudCreadaEvent(
                UUID.randomUUID().toString(),
                "SOLICITUD_CREADA",
                solicitud.getId(),
                solicitud.getFolio(),
                solicitud.getDireccion(),
                solicitud.getTipoResiduo(),
                solicitud.getHorarioPreferido(),
                solicitud.getVecinoId(),
                solicitud.getFechaCreacion() == null ? null : solicitud.getFechaCreacion().toString());

        final String mensaje;
        try {
            mensaje = objectMapper.writeValueAsString(evento);
        } catch (JacksonException e) {
            throw new IllegalStateException("No se pudo serializar el evento de solicitud", e);
        }

        return sqsClient.sendMessage(SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(mensaje)
                        .build())
                .messageId();
    }

    private record SolicitudCreadaEvent(
            String eventId,
            String eventType,
            Long solicitudId,
            String folio,
            String direccion,
            String tipoResiduo,
            String horarioPreferido,
            Long vecinoId,
            String fechaCreacion) {
    }
}
