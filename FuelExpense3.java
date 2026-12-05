package fuelexpense3;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class FuelExpense3 {
    private static final Logger logger = Logger.getLogger(FuelExpense3.class.getName());

    private final String carType;
    private final int startMiles;
    private final int endMiles;
    private final double gallons;
    private final double pricePerGallon;

    public FuelExpense3(String carType, int startMiles, int endMiles, double gallons, double pricePerGallon) {
        this.carType = carType;
        this.startMiles = startMiles;
        this.endMiles = endMiles;
        this.gallons = gallons;
        this.pricePerGallon = pricePerGallon;
    }

    public String getCarType() { return carType;  }

    public int getStartMiles() {   return startMiles;   }

    public int getEndMiles() {   return endMiles;   }

    public double getGallons() {   return gallons;   }

    public double getPricePerGallon() {   return pricePerGallon;   }

    public int calculateDistance() {   return endMiles - startMiles;   }

    public double calculateCost() {   return gallons * pricePerGallon;   }

    public double calculateMilesPerGallon() {
        if (gallons == 0.0) {
            return 0.0;
        }
        return calculateDistance() / gallons;
    }

    public double calculateGallonsPerMile() {
        int distance = calculateDistance();
        if (distance == 0) {
            return 0.0;
        }
        return gallons / distance;
    }

    public String formatRow() {
        return String.format(
                Locale.US,
                "%-18s | %-11d | %-9d | %-8d | %-7.1f | %-6.2f | %-7.2f | %-9.1f | %-8.4f",
                carType,
                startMiles,
                endMiles,
                calculateDistance(),
                gallons,
                pricePerGallon,
                calculateCost(),
                calculateMilesPerGallon(),
                calculateGallonsPerMile()
        );
    }

    public static String buildReport(List<FuelExpense3> cars) {
        String header = String.format(
                Locale.US,
                "%-18s | %-11s | %-9s | %-8s | %-7s | %-6s | %-7s | %-9s | %-8s",
                "Type of Car", "Start Miles", "End Miles", "Distance", "Gallons", "Price", "Cost", "Miles/Gal", "Gal/Mile"
        );
        String separator = "-----------------------------------------------------------------------------------------------------------";

        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator()).append("Mileage Calculations").append(System.lineSeparator());
        sb.append(header).append(System.lineSeparator());
        sb.append(separator).append(System.lineSeparator());

        Function<FuelExpense3, String> toFormattedLine = FuelExpense3::formatRow;
        cars.stream()
            .map(toFormattedLine)
            .forEach(line -> sb.append(line).append(System.lineSeparator()));

        sb.append(System.lineSeparator()).append("Cars with MPG > 25.0:").append(System.lineSeparator());
        cars.stream()
            .filter(car -> car.calculateMilesPerGallon() > 25.0)
            .map(FuelExpense3::getCarType)
            .forEach(carName -> sb.append(carName).append(System.lineSeparator()));

        return sb.toString();
    }

    public static void printResults(List<FuelExpense3> cars) {
        System.out.print(buildReport(cars));
    }

    public static void main(String[] args) {
        FileHandler fileHandler = null;
        try {
            fileHandler = new FileHandler("222Proj.Log", false);
            fileHandler.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return record.getMessage();
                }
            });
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
            logger.setUseParentHandlers(false);

            List<FuelExpense3> cars = Arrays.asList(
                    new FuelExpense3("09 Toyota Prius", 10000, 10440, 10.0, 2.99),
                    new FuelExpense3("08 Honda CRV", 50013, 50460, 14.8, 3.01),
                    new FuelExpense3("05 Ford Focus", 2007, 2250, 12.2, 2.98),
                    new FuelExpense3("02 Toyota Tacoma", 98234, 98589, 17.5, 3.09)
            );

            String report = buildReport(cars);
            System.out.print(report);
            logger.log(Level.INFO, report);
        } catch (IOException e) {
            System.err.println("Error writing log file: " + e.getMessage());
        } finally {
            if (fileHandler != null) {
                fileHandler.close();
            }
        }
    }
}