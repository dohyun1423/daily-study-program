package com.devstudy.study;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.devstudy.study.service.DailyStudyQueryService;

@Controller
public class HomeController {

    private final DailyStudyQueryService dailyStudyQueryService;

    public HomeController(DailyStudyQueryService dailyStudyQueryService) {
        this.dailyStudyQueryService = dailyStudyQueryService;
    }

    @GetMapping("/")
    public String showHome(
            @RequestParam(name = "month", required = false) String requestedMonth,
            Model model) {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        YearMonth month = YearMonth.from(today);

        if (requestedMonth != null) {
            try {
                month = YearMonth.parse(requestedMonth);
            } catch (DateTimeParseException e) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "월은 YYYY-MM 형식으로 입력해 주세요.");
            }
        }

        Set<LocalDate> savedDates = dailyStudyQueryService.findStudyDates(month);
        boolean todayRecorded = month.equals(YearMonth.from(today))
                ? savedDates.contains(today)
                : dailyStudyQueryService.hasStudyOn(today);
        List<CalendarDay> days = new ArrayList<>();

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            days.add(new CalendarDay(
                    date,
                    day,
                    date.equals(today),
                    savedDates.contains(date),
                    date.isAfter(today)));
        }

        int firstColumn = month.atDay(1).getDayOfWeek().getValue() % 7 + 1;

        model.addAttribute("today", today);
        model.addAttribute("todayLabel", today.format(DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREAN)));
        model.addAttribute("todayRecorded", todayRecorded);
        model.addAttribute("monthLabel", month.getYear() + "년 " + month.getMonthValue() + "월");
        model.addAttribute("previousMonth", month.minusMonths(1).toString());
        model.addAttribute("nextMonth", month.plusMonths(1).toString());
        model.addAttribute("firstColumn", firstColumn);
        model.addAttribute("days", days);

        return "home";
    }

    public record CalendarDay(
        LocalDate date,
        int day,
        boolean today,
        boolean recorded,
        boolean future) {}
}
