package org.ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    @Setter
    @Getter
    private String name;

    @Setter
    @Getter
    private String password;

    @Setter
    @Getter
    private String hashedPassword;

    @Setter
    @Getter
    private List<Ticket> tickets;

    @Getter
    @Setter
    private String uuid;

    public User(String name, String password, String hashedPassword, List<Ticket> ticketsBooked, String userId) {
        this.name = name;
        this.password = password;
        this.hashedPassword = hashedPassword;
        this.tickets = ticketsBooked;
        this.uuid = userId;
    }

    public User() {
    }

    public void printTicket() {
        for (Ticket ticket : tickets) {
            System.out.println(ticket.getTicketInfo());
        }
    }
}
