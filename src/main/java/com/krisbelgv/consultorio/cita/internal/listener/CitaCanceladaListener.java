package com.krisbelgv.consultorio.cita.internal.listener;

import com.krisbelgv.consultorio.cita.internal.event.CitaCanceladaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CitaCanceladaListener {

    private static final Logger log = LoggerFactory.getLogger(CitaCanceladaListener.class);

    @TransactionalEventListener
    public void handleCitaCancelada(CitaCanceladaEvent event) {
        log.info("Notificación simulada: cita {} cancelada. Usuario {} ({}), doctor {} ({}).",
            event.citaId(), event.usuarioId(), event.usuarioCorreo(),
            event.doctorId(), event.doctorNombre());
    }
}
