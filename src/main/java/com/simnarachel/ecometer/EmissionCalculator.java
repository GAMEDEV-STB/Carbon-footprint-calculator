package com.simnarachel.ecometer;

final class EmissionCalculator {
    static final int FACTOR_VERSION = 1;
    static final double CAR_KG_PER_KM = 0.192;
    static final double ELECTRICITY_KG_PER_KWH = 0.142;
    static final double MEAT_MEAL_KG = 2.5;
    static final double FLIGHT_KG = 250.0;

    private EmissionCalculator() { }

    record Input(double carKmPerMonth, double electricityKwhPerMonth,
                 int meatMealsPerMonth, int flightsPerYear) {
        Input {
            if (!Double.isFinite(carKmPerMonth) || carKmPerMonth < 0 || carKmPerMonth > 1_000_000) {
                throw new IllegalArgumentException("Car travel must be between 0 and 1,000,000 km per month.");
            }
            if (!Double.isFinite(electricityKwhPerMonth) || electricityKwhPerMonth < 0
                    || electricityKwhPerMonth > 1_000_000) {
                throw new IllegalArgumentException("Electricity must be between 0 and 1,000,000 kWh per month.");
            }
            if (meatMealsPerMonth < 0 || meatMealsPerMonth > 3_100) {
                throw new IllegalArgumentException("Meat meals must be between 0 and 3,100 per month.");
            }
            if (flightsPerYear < 0 || flightsPerYear > 1_200) {
                throw new IllegalArgumentException("Flights must be between 0 and 1,200 per year.");
            }
        }
    }

    record Result(double carKg, double electricityKg, double foodKg, double flightsKg) {
        public double totalKg() {
            return carKg + electricityKg + foodKg + flightsKg;
        }

        public String category() {
            if (totalKg() < 250) return "Low estimate";
            if (totalKg() < 600) return "Moderate estimate";
            if (totalKg() < 1_000) return "High estimate";
            return "Very high estimate";
        }
    }

    static Result calculate(Input input) {
        return new Result(
                input.carKmPerMonth() * CAR_KG_PER_KM,
                input.electricityKwhPerMonth() * ELECTRICITY_KG_PER_KWH,
                input.meatMealsPerMonth() * MEAT_MEAL_KG,
                input.flightsPerYear() * FLIGHT_KG / 12.0);
    }
}
