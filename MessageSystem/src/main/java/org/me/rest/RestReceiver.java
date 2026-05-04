package org.me.rest;

import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jms.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/messages")
public class RestReceiver {

    @Resource(lookup = "java:/ConnectionFactory")
    private ConnectionFactory connectionFactory;

    @Resource(lookup = "java:/jms/queue/TaskQueue")
    private Queue taskQueue;

    @Inject
    private JMSContext jmsContext;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response receiveMessage(MessageRequest request) {
        try {
            TextMessage message = jmsContext.createTextMessage();

            message.setStringProperty("fileType", request.getFileType());
            message.setStringProperty("version", request.getVersion());

            message.setText(request.getContent());

            TemporaryQueue replyQueue = jmsContext.createTemporaryQueue();
            message.setJMSReplyTo(replyQueue);

            jmsContext.createProducer().send(taskQueue, message);

            try (JMSConsumer consumer = jmsContext.createConsumer(replyQueue)) {
                Message reply = consumer.receive(10000);

                if (reply instanceof TextMessage) {
                    String resultText = ((TextMessage) reply).getText();
                    return Response.ok("{\"result\": \"" + resultText + "\"}").build();
                } else {
                    return Response.status(Response.Status.REQUEST_TIMEOUT)
                            .entity("{\"error\": \"Szerver nem válaszolt időben\"}").build();
                }
            }
        } catch (Exception e) {
            return Response.serverError().entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
    }
}