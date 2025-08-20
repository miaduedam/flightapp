package dk.cphbusiness.flightdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.flightdemo.dtos.FlightDTO;
import dk.cphbusiness.flightdemo.dtos.FlightInfoDTO;
import dk.cphbusiness.utils.Utils;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Purpose:
 *
 * @author: Thomas Hartmann
 */
public class FlightReader {

    public static void main(String[] args) {
        List<FlightDTO> flightList = null;
        try {
            flightList = getFlightsFromFile("flights.json");
            List<FlightInfoDTO> flightInfoDTOList = getFlightInfoDetails(flightList);
            flightInfoDTOList.forEach(System.out::println);

            double avg = averageFligthTime(flightList, "ANA");
            System.out.println("Average Lufthansa flight time: " + avg + " minutes");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static List<FlightDTO> getFlightsFromFile(String filename) throws IOException {

        ObjectMapper objectMapper = Utils.getObjectMapper();

        // Deserialize JSON from a file into FlightDTO[]
        FlightDTO[] flightsArray = objectMapper.readValue(Paths.get("flights.json").toFile(), FlightDTO[].class);

        // Convert to a list
        List<FlightDTO> flightsList = List.of(flightsArray);
        return flightsList;
    }

    public static List<FlightInfoDTO> getFlightInfoDetails(List<FlightDTO> flightList) {
        List<FlightInfoDTO> flightInfoList = flightList.stream()
           .map(flight -> {
                LocalDateTime departure = flight.getDeparture().getScheduled();
                LocalDateTime arrival = flight.getArrival().getScheduled();
                Duration duration = Duration.between(departure, arrival);
                FlightInfoDTO flightInfo =
                        FlightInfoDTO.builder()
                            .name(flight.getFlight().getNumber())
                            .iata(flight.getFlight().getIata())
                            .airline(flight.getAirline().getName())
                            .duration(duration)
                            .departure(departure)
                            .arrival(arrival)
                            .origin(flight.getDeparture().getAirport())
                            .destination(flight.getArrival().getAirport())
                            .build();

                return flightInfo;
            })
        .toList();
        return flightInfoList;
    }

    static double averageFligthTime(List<FlightDTO> fligthList, String airlineName) {
        return fligthList.stream()
                .filter(f -> Optional.ofNullable(f.getAirline())
                        .map(a -> airlineName.equalsIgnoreCase(a.getName()))
                        .orElse(false)) // Tjekker om flyselskabet matcher
                .mapToLong(f -> Optional.ofNullable(f.getDeparture())
                        .map(d -> Duration.between(d.getScheduled(), f.getArrival().getScheduled()).toMinutes())
                        .orElse(0L)) // Beregner varigheden eller returnerer 0, hvis noget er null
                .average()
                .orElse(0); // Returnerer 0, hvis der ikke er nogen flyvninger
    }

}
