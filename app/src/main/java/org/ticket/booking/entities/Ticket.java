package org.ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Ticket {
    @Getter
    @Setter
    private String ticketId;

    @Getter
    @Setter
    private String userId;

    @Getter
    @Setter
    private String source;
    @Getter
    @Setter
    private String destination;

    @Getter
    @Setter
    private String dateOfTravel;

    @Getter
    @Setter
    private String deptTime;

    @Getter
    @Setter
    private String arrivalTime;

    @Getter
    @Setter
    private Train train;

    public Ticket() {
    }

    public Ticket(String ticketId, String userId, String source, String destination, String dateOfTravel,
            String deptTime, String arrivalTime, Train train) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.source = source;
        this.destination = destination;
        this.dateOfTravel = dateOfTravel;
        this.deptTime = deptTime;
        this.arrivalTime = arrivalTime;
        this.train = train;
    }

    public String getTicketInfo() {
        return String.format("Info -> TicketId : %s, userId : %s, Source : %s, Destination : %s, Train : %s", ticketId,
                userId, source, destination, train.getTrainNumber());
    }

}
