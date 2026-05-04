package org.me.rest;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.inject.Inject;
import jakarta.jms.*;

@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/queue/TaskQueue"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue")
})
public class MessageProcessor implements MessageListener {

    @Inject
    private JMSContext jmsContext;

    @Override
    public void onMessage(Message msg) {
        try {
            String fileType = msg.getStringProperty("fileType");
            String content = "";

            if (msg instanceof TextMessage) {
                content = ((TextMessage) msg).getText();
            }

            String result;
            System.out.println(">>> Feldolgozás indítva: Típus=" + fileType);

            if ("bmp".equalsIgnoreCase(fileType)) {
                byte[] imageBytes = java.util.Base64.getDecoder().decode(content);
                result = "A BMP kép valódi mérete: " + imageBytes.length + " byte.";
            } else {
                if (content == null || content.trim().isEmpty()) {
                    result = "A szöveg üres, 0 szó.";
                } else {
                    String[] words = content.trim().split("\\s+");
                    result = "A szavak száma összesen: " + words.length;
                }
            }

            TextMessage replyMsg = jmsContext.createTextMessage(result);
            Destination replyDestination = msg.getJMSReplyTo();

            if (replyDestination != null) {
                jmsContext.createProducer().send(replyDestination, replyMsg);
                System.out.println(">>> Eredmény visszaküldve: " + result);
            }

        } catch (Exception e) {
            System.err.println("Hiba a feldolgozás során: " + e.getMessage());
        }
    }
}