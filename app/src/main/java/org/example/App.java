package org.example;

import jakarta.jms.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class App {

    private static final Logger LOGGER    = LoggerFactory.getLogger(App.class);
    private static final String CLIENT_ID = "AppEj";
    private static final String USUARIO   = "iplacex";
    private static final String PASSWORD  = "Iplacex25";
    private static final String DESTINO   = "queues/cola_ejemplo";
    private static final String KEY_FACTORY = "ConnectionFactory";

    public static void main(String[] args) {
        (new App()).run();
    }

    public void run() {
        try {
            InitialContext jndi = new InitialContext();
            ConnectionFactory connectionFactory = (ConnectionFactory) jndi.lookup(KEY_FACTORY);
            Destination destination = (Destination) jndi.lookup(DESTINO);

            // bloque try-with-resources (cierra la conexión automáticamente)
            try (Connection connection = connectionFactory.createConnection(USUARIO, PASSWORD)) {
                Session session = connection.createSession();
                //sendMessage(session, destination, generarStringRandom());

                sendMessageAsync(session, destination, generarStringRandom(), new CompletionListener() {
                    @Override
                    public void onCompletion(Message message) {
                        LOGGER.info("Mensaje enviado satisfactoriamente");
                    }

                    @Override
                    public void onException(Message message, Exception e) {
                        LOGGER.error("Se produjo un error al enviar el mensaje: {}", e.getMessage());
                    }
                });
            }
        } catch (NamingException e) {
            throw new RuntimeException(e);
        } catch (JMSException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendMessage(Session sesion, Destination destino, String mensaje) throws JMSException {
        MessageProducer producer = sesion.createProducer(destino);
        TextMessage textMessage = sesion.createTextMessage(mensaje);
        producer.send(textMessage);
    }

    private void sendMessageAsync(Session sesion, Destination destino, String mensaje, CompletionListener listener) throws JMSException {
        MessageProducer producer = sesion.createProducer(destino);
        TextMessage textMessage = sesion.createTextMessage(mensaje);
        producer.send(textMessage, listener);
    }

    private String generarStringRandom() {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String fechaHoraFormateada = ahora.format(formato);
        return "Hola Mundo!!! - " + fechaHoraFormateada;
    }

}
