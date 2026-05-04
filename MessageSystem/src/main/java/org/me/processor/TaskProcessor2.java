package org.me.processor;

import org.me.util.FileProcessor;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject; // Fontos az Inject-hez
import javax.jms.*;

@MessageDriven(activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Queue"),
        @ActivationConfigProperty(propertyName = "destination", propertyValue = "java:/jms/queue/TaskQueue")
})
public class TaskProcessor2 implements MessageListener {
    private final String VERSION = "1.1";

    @Inject
    private JMSContext jmsContext; // Ezzel tudunk válaszüzenetet küldeni

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof MapMessage) {
                MapMessage msg = (MapMessage) message;
                String msgVersion = msg.getString("version");

                // 1. Verzió ellenőrzése
                if (!VERSION.equals(msgVersion)) {
                    System.out.println("Processor 1: Hibás verzió (" + msgVersion + "), továbbküldés...");
                    sendToQueue(message, "java:/jms/queue/InvalidQueue");
                    return;
                }

                // 2. Feldolgozás a FileProcessor segítségével
                String type = msg.getString("fileType");
                String content = msg.getString("content");
                String result = FileProcessor.process(type, content);

                System.out.println("Processor 1 Eredmény: " + result);

                // 3. VÁLASZ KÜLDÉSE a feladónak (Request-Reply minta)
                if (message.getJMSReplyTo() != null) {
                    TextMessage replyMsg = jmsContext.createTextMessage(result);
                    // Nagyon fontos: a CorrelationID alapján tudja a REST, melyik kérésre jött a válasz
                    replyMsg.setJMSCorrelationID(message.getJMSCorrelationID());

                    // Küldés a válaszsorra (ami egy ideiglenes sor)
                    jmsContext.createProducer().send(message.getJMSReplyTo(), replyMsg);
                }
            }
        } catch (JMSException e) {
            e.printStackTrace();
        }
    }

    // Segédmetódus a hibás üzenetek átirányításához
    private void sendToQueue(Message message, String queueLookup) {
        try {
            // Itt egy egyszerű Queue objektumot kell keresnünk a JNDI névből
            Queue targetQueue = jmsContext.createQueue(queueLookup);
            jmsContext.createProducer().send(targetQueue, message);
        } catch (Exception e) {
            System.err.println("Hiba a továbbküldés során: " + e.getMessage());
        }
    }
}