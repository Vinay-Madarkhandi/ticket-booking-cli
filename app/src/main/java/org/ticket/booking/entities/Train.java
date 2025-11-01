package org.ticket.booking.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.Timer;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Train {

    @Getter
    @Setter
    private String trainId;

    @Getter
    @Setter
    private String trainNumber;

    @Getter
    @Setter
    private List<List<Integer>> seats;

    @Getter
    @Setter
    private Map<String, Timer> stationsTime;

    @Getter
    @Setter
    private List<String> stations;

    public Train() {
    }

    public Train(String trainId, String trainNumber, List<List<Integer>> seats, Map<String, Timer> stationsTime,
            List<String> stations) {
        this.trainId = trainId;
        this.trainNumber = trainNumber;
        this.seats = seats;
        this.stationsTime = stationsTime;
        this.stations = stations;
    }

    public String getTrainInfo() {
        return String.format("Train id : %s , Train number : %s", trainId, trainNumber);
    }

    public int getAvailableSeats() {
        int availableSeats = 0;
        for (List<Integer> seatRow : seats) {
            for (Integer seat : seatRow) {
                if (seat == 0) { // Assuming 0 indicates an available seat
                    availableSeats++;
                }
            }
        }
        return availableSeats;
    }

}
