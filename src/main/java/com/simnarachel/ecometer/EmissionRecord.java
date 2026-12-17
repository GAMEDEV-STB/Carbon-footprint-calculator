package com.simnarachel.ecometer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

@Entity
@Table(name = "emission_record", uniqueConstraints =
        @UniqueConstraint(name = "uq_emission_user_period", columnNames = {"user_id", "report_year", "report_month"}))
public class EmissionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_emission_user"))
    private AppUser user;

    @Column(name = "report_year", nullable = false)
    private int reportYear;

    @Column(name = "report_month", nullable = false)
    private int reportMonth;

    @Column(name = "car_km_month", nullable = false, precision = 12, scale = 2)
    private BigDecimal carKmMonth;

    @Column(name = "electricity_kwh_month", nullable = false, precision = 12, scale = 2)
    private BigDecimal electricityKwhMonth;

    @Column(name = "meat_meals_month", nullable = false)
    private int meatMealsMonth;

    @Column(name = "flights_per_year", nullable = false)
    private int flightsPerYear;

    @Column(name = "total_emission_kg", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalEmissionKg;

    @Column(name = "factor_version", nullable = false)
    private int factorVersion;

    protected EmissionRecord() { }

    public EmissionRecord(AppUser user, int reportYear, int reportMonth,
                          EmissionCalculator.Input input, EmissionCalculator.Result result) {
        this.user = user;
        update(reportYear, reportMonth, input, result);
    }

    public void update(int reportYear, int reportMonth,
                       EmissionCalculator.Input input, EmissionCalculator.Result result) {
        this.reportYear = reportYear;
        this.reportMonth = reportMonth;
        this.carKmMonth = BigDecimal.valueOf(input.carKmPerMonth());
        this.electricityKwhMonth = BigDecimal.valueOf(input.electricityKwhPerMonth());
        this.meatMealsMonth = input.meatMealsPerMonth();
        this.flightsPerYear = input.flightsPerYear();
        this.totalEmissionKg = BigDecimal.valueOf(result.totalKg());
        this.factorVersion = EmissionCalculator.FACTOR_VERSION;
    }

    public int getReportYear() {
        return reportYear;
    }

    public int getReportMonth() {
        return reportMonth;
    }

    public String getMonthName() {
        return Month.of(reportMonth).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }

    public BigDecimal getCarKmMonth() {
        return carKmMonth;
    }

    public BigDecimal getElectricityKwhMonth() {
        return electricityKwhMonth;
    }

    public int getMeatMealsMonth() {
        return meatMealsMonth;
    }

    public int getFlightsPerYear() {
        return flightsPerYear;
    }

    public BigDecimal getTotalEmissionKg() {
        return totalEmissionKg;
    }
}
