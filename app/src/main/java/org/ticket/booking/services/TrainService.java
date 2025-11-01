package org.ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService {

    private List<Train> trainList;
    private ObjectMapper objectMapper = new ObjectMapper();
    // CRITICAL FIX: Changed from "../localDB/trains.json" to "localDB/trains.json"
    // to match UserBookingService path and prevent saving to parent directory
    private static final String TRAIN_DB_PATH = "localDB/trains.json";

    public TrainService() throws IOException {
        loadTrains();
    }

    /**
     * Load trains from database file
     * CRITICAL FIX: Separated loading logic to allow reloading fresh data
     */
    private void loadTrains() throws IOException {
        File trains = new File(TRAIN_DB_PATH);

        // create parent dir and file with empty array if missing
        if (!trains.exists()) {
            File parent = trains.getParentFile();
            if (parent != null && !parent.exists())
                parent.mkdirs();
            objectMapper.writeValue(trains, new ArrayList<Train>());
        }

        // read file safely and ensure non-null list
        List<Train> read = objectMapper.readValue(trains, new TypeReference<List<Train>>() {
        });
        if (read == null)
            trainList = new ArrayList<>();
        else
            trainList = read;
    }

    public List<Train> searchTrains(String source, String destination) throws IOException {
        // done: Search the available trains form the trainList
        return trainList.stream().filter(train -> validTrain(train, source, destination)).collect(Collectors.toList());
    }

    public void addTrain(Train newTrain) throws IOException {
        // CRITICAL FIX: Reload from database to get latest data before adding
        loadTrains();

        // done: add the available train in the trainList
        if (newTrain == null || newTrain.getTrainId() == null) {
            throw new IllegalArgumentException("Train or trainId cannot be null");
        }

        Optional<Train> existingTrain = trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId())).findFirst();

        if (existingTrain.isPresent()) {
            updateTrain(newTrain);
        } else {
            trainList.add(newTrain);
            saveTrainListToFile();
        }
    }

    public void updateTrain(Train updatedTrain) throws IOException {
        // CRITICAL FIX: Reload from database to get latest data before updating
        loadTrains();

        // done: update the train details provided by the user
        if (updatedTrain == null || updatedTrain.getTrainId() == null) {
            throw new IllegalArgumentException("Train or trainId cannot be null");
        }

        OptionalInt index = IntStream.range(0, trainList.size())
                .filter(i -> trainList.get(i).getTrainId() != null
                        && trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
                .findFirst();

        if (index.isPresent()) {
            trainList.set(index.getAsInt(), updatedTrain);
            saveTrainListToFile();
        } else {
            // add if not present
            trainList.add(updatedTrain);
            saveTrainListToFile();
        }
    }

    private synchronized void saveTrainListToFile() throws IOException {
        // done : Make sure to save the trainList to the trains.json
        File trainsFile = new File(TRAIN_DB_PATH);
        objectMapper.writeValue(trainsFile, trainList);
    }

    private boolean validTrain(Train train, String source, String destination) {
        // done : tells weather the trains we are booking is in valid order or not
        List<String> stationOrder = train.getStations();

        int sourceIndex = stationOrder.indexOf(source);
        int destinationIndex = stationOrder.indexOf(destination);

        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }
}
