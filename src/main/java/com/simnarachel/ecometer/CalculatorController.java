package com.simnarachel.ecometer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;
import java.util.List;

@Controller
public class CalculatorController {
    private final AppUserRepository users;
    private final EmissionRecordRepository records;

    public CalculatorController(AppUserRepository users, EmissionRecordRepository records) {
        this.users = users;
        this.records = records;
    }

    @GetMapping("/")
    public String calculator(Authentication authentication, Model model) {
        AppUser user = findUser(authentication);
        model.addAttribute("username", user.getUsername());
        if (!model.containsAttribute("emissionForm")) {
            model.addAttribute("emissionForm", new EmissionForm());
        }
        return "index";
    }

    @PostMapping("/calculate")
    @Transactional
    public String calculate(@Valid @ModelAttribute("emissionForm") EmissionForm form,
                            BindingResult bindingResult,
                            Authentication authentication,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        AppUser user = findUser(authentication);
        YearMonth reportPeriod = null;
        if (form.getReportYear() != null && form.getReportMonth() != null
                && form.getReportYear() >= 1900 && form.getReportMonth() >= 1 && form.getReportMonth() <= 12) {
            reportPeriod = YearMonth.of(form.getReportYear(), form.getReportMonth());
            if (reportPeriod.isAfter(YearMonth.now())) {
                bindingResult.rejectValue("reportMonth", "report.future", "Choose the current month or an earlier month.");
            }
        }
        if (bindingResult.hasErrors() || reportPeriod == null) {
            model.addAttribute("username", user.getUsername());
            return "index";
        }

        EmissionCalculator.Input input = new EmissionCalculator.Input(
                form.getCarKmMonth(), form.getElectricityKwhMonth(),
                form.getMeatMealsMonth(), form.getFlightsPerYear());
        int reportYear = reportPeriod.getYear();
        int reportMonth = reportPeriod.getMonthValue();
        EmissionCalculator.Result result = EmissionCalculator.calculate(input);
        EmissionRecord record = records.findByUser_IdAndReportYearAndReportMonth(
                        user.getId(), reportYear, reportMonth)
                .orElseGet(() -> new EmissionRecord(user, reportYear, reportMonth, input, result));
        record.update(reportYear, reportMonth, input, result);
        records.save(record);

        redirectAttributes.addFlashAttribute("result", result);
        redirectAttributes.addFlashAttribute("savedPeriod", reportPeriod.toString());
        redirectAttributes.addFlashAttribute("reportMonthName", reportPeriod.getMonth().name());
        return "redirect:/";
    }

    @GetMapping("/history")
    public String history(Authentication authentication,
                          @RequestParam(required = false) Integer year,
                          Model model) {
        AppUser user = findUser(authentication);
        int selectedYear = year == null ? YearMonth.now().getYear() : year;
        model.addAttribute("username", user.getUsername());
        model.addAttribute("selectedYear", selectedYear);
        if (selectedYear < 1900 || selectedYear > YearMonth.now().getYear()) {
            model.addAttribute("records", List.of());
            model.addAttribute("error", "Choose a year between 1900 and the current year.");
            return "history";
        }
        List<EmissionRecord> yearRecords = records.findByUser_IdAndReportYearOrderByReportMonthAsc(user.getId(), selectedYear);
        double average = yearRecords.stream()
                .mapToDouble(record -> record.getTotalEmissionKg().doubleValue())
                .average().orElse(0.0);
        model.addAttribute("records", yearRecords);
        model.addAttribute("average", average);
        return "history";
    }

    private AppUser findUser(Authentication authentication) {
        return users.findByUsernameIgnoreCase(authentication.getName()).orElseThrow();
    }

    public static class EmissionForm {
        @NotNull(message = "Enter car travel for the month.")
        @DecimalMin(value = "0.0", message = "Use zero or a positive number.")
        @DecimalMax(value = "1000000.0", message = "Value is too large.")
        private Double carKmMonth = 0.0;

        @NotNull(message = "Enter electricity use for the month.")
        @DecimalMin(value = "0.0", message = "Use zero or a positive number.")
        @DecimalMax(value = "1000000.0", message = "Value is too large.")
        private Double electricityKwhMonth = 0.0;

        @NotNull(message = "Enter meat-based meals for the month.")
        @Min(value = 0, message = "Use zero or a positive number.")
        @Max(value = 3100, message = "Value is too large.")
        private Integer meatMealsMonth = 0;

        @NotNull(message = "Enter the flights taken during the year.")
        @Min(value = 0, message = "Use zero or a positive number.")
        @Max(value = 1200, message = "Value is too large.")
        private Integer flightsPerYear = 0;

        @NotNull
        @Min(value = 1)
        @Max(value = 12)
        private Integer reportMonth = YearMonth.now().getMonthValue();

        @NotNull
        @Min(value = 1900)
        @Max(value = 2200)
        private Integer reportYear = YearMonth.now().getYear();

        public Double getCarKmMonth() { return carKmMonth; }
        public void setCarKmMonth(Double value) { this.carKmMonth = value; }
        public Double getElectricityKwhMonth() { return electricityKwhMonth; }
        public void setElectricityKwhMonth(Double value) { this.electricityKwhMonth = value; }
        public Integer getMeatMealsMonth() { return meatMealsMonth; }
        public void setMeatMealsMonth(Integer value) { this.meatMealsMonth = value; }
        public Integer getFlightsPerYear() { return flightsPerYear; }
        public void setFlightsPerYear(Integer value) { this.flightsPerYear = value; }
        public Integer getReportMonth() { return reportMonth; }
        public void setReportMonth(Integer value) { this.reportMonth = value; }
        public Integer getReportYear() { return reportYear; }
        public void setReportYear(Integer value) { this.reportYear = value; }
    }
}
