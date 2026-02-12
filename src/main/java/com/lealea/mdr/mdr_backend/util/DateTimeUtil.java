package com.lealea.mdr.mdr_backend.util;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;

import org.springframework.http.HttpStatus;

import com.lealea.mdr.mdr_backend.exception.MyResponseException;

public class DateTimeUtil {

    // ("yyyy-MM-dd") String轉LocalDateTime
    static public LocalDateTime parseToLocalDate(String dateTimeString) throws DateTimeParseException {
        try {
            if (dateTimeString == null || "".equals(dateTimeString.trim())) {
                return null;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(dateTimeString, formatter);
            LocalDateTime result = date.atStartOfDay();
            return result;
        } catch (DateTimeParseException e) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "日期格式錯誤");
        }
    }

    // LocalDateTime轉String ("yyyy-MM-dd")
    static public String parseToDateString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return localDateTime.format(formatter);
    }

    // LocalDateTime轉String ("yyyyMMddHHmmss")
    static public String parseToDateTimeString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return localDateTime.format(formatter);
    }

    // LocalDateTime轉String ("yyyyMMdd")
    static public String parseToInvoiceDateString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return localDateTime.format(formatter);
    }

    // LocalDateTime轉String ("HH:mm:ss")
    static public String parseToInvoiceTimeString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return localDateTime.format(formatter);
    }

    // LocalDateTime轉String("yyyy-MM-dd HH:mm")
    static public String parseToString(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return localDateTime.format(formatter);
    }

    // ("yyyy-MM-dd HH:mm") String轉LocalDateTime
    static public LocalDateTime parseToLocalDateTime(String dateTimeString) throws Exception {
        try {
            if (dateTimeString == null || "".equals(dateTimeString.trim())) {
                return null;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime result = LocalDateTime.parse(dateTimeString, formatter);
            return result;
        } catch (DateTimeParseException e) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "日期格式錯誤");
        }
    }

    // LocalDateTime轉String 民國("yyy年MM月dd日 hh:mm")
    static public String parseToChineseDateTimeString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        int chineseYear = localDateTime.getYear() - 1911;
        int month = localDateTime.getMonthValue();
        int day = localDateTime.getDayOfMonth();

        String hour = String.format("%02d", localDateTime.getHour());
        String minute = String.format("%02d", localDateTime.getMinute());

        StringBuffer sb = new StringBuffer();
        StringBuffer result = sb.append(chineseYear).append("年").append(month).append("月").append(day).append("日")
                .append(" ").append(hour).append(":").append(minute);
        return result.toString();
    }

    // LocalDateTime轉String 民國("yyy-MM-dd")
    static public String parseToChineseYearDateString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        int chineseYear = localDateTime.getYear() - 1911;
        int month = localDateTime.getMonthValue();
        int day = localDateTime.getDayOfMonth();

        String yearString = String.format("%03d", chineseYear);
        String monthString = String.format("%02d", month);
        String dayString = String.format("%02d", day);

        StringBuffer sb = new StringBuffer();
        StringBuffer result = sb.append(yearString).append("-").append(monthString).append("-").append(dayString);
        return result.toString();
    }

    // LocalDateTime轉String 民國("yyy年MM月dd日")
    static public String parseToFullChineseYearDateString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        int chineseYear = localDateTime.getYear() - 1911;
        int month = localDateTime.getMonthValue();
        int day = localDateTime.getDayOfMonth();

        String yearString = String.format("%03d", chineseYear);
        String monthString = String.format("%02d", month);
        String dayString = String.format("%02d", day);

        StringBuffer sb = new StringBuffer();
        StringBuffer result = sb.append(yearString).append("年").append(monthString).append("月").append(dayString)
                .append("日");
        return result.toString();
    }

    // LocalDateTime轉String 民國("yyyMMdd")
    static public String parseToChineseYearDateSimpleString(LocalDateTime localDateTime) {

        if (localDateTime == null) {
            return null;
        }
        int chineseYear = localDateTime.getYear() - 1911;
        int month = localDateTime.getMonthValue();
        int day = localDateTime.getDayOfMonth();

        String yearString = String.format("%03d", chineseYear);
        String monthString = String.format("%02d", month);
        String dayString = String.format("%02d", day);

        StringBuffer sb = new StringBuffer();
        StringBuffer result = sb.append(yearString).append(monthString).append(dayString);
        return result.toString();
    }

    // YearMonth轉String "yyy-MM"
    static public String parseToChineseYearMonthString(Integer year, Integer month) {

        YearMonth yearMonth = null;
        try {
            yearMonth = YearMonth.of(year, month);
        } catch (Exception e) {
            return null;
        }
        int chineseYear = yearMonth.getYear() - 1911;
        String formattedMonth = String.format("%02d", yearMonth.getMonthValue());
        return chineseYear + "-" + formattedMonth;
    }

    // YearMonth轉String "yyy年MM月"
    static public String parseToChineseInvoiceYearMonth(Integer year, Integer month) {

        YearMonth yearMonth = null;
        try {
            yearMonth = YearMonth.of(year, month);
        } catch (Exception e) {
            return null;
        }
        String formattedYear = String.format("%03d", yearMonth.getYear() - 1911);
        String formattedMonth = String.format("%02d", yearMonth.getMonthValue());
        return formattedYear + "年" + formattedMonth + "月";
    }

    // YearMonth轉String "yyy年MM-MM月"
    static public String parseToChineseInvoiceYearMonths(Integer year, String months) {

        if (year == null) {
            return null;
        }
        String formattedYear = String.format("%03d", year - 1911);
        return formattedYear + "年" + months + "月";
    }

    // 計算起訖日期涵蓋幾個月，不滿一個月則不計
    static public Integer countMonthsQuantityBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate == null || endDate == null) {
            throw new MyResponseException(HttpStatus.BAD_REQUEST, "起訖日期不能為空");
        }
        LocalDate startLocalDate = startDate.toLocalDate();
        LocalDate endLocalDate = endDate.toLocalDate();

        if (endLocalDate.isBefore(startLocalDate)) {
            throw new IllegalArgumentException("起訖日期錯誤");
        }
        Period period = Period.between(startLocalDate, endLocalDate.plusDays(1));
        Integer months = period.getYears() * 12 + period.getMonths();
        return months;
    }

    // 確認目標日期是否落於區間(含)
    static public Boolean isBetweenDates(LocalDate targetDate, LocalDate startDate, LocalDate endDate) {
        if ((targetDate.isAfter(startDate) || targetDate.isEqual(startDate))
                && (targetDate.isBefore(endDate) || targetDate.isEqual(endDate))) {
            return true;
        }
        return false;
    }

    private static final DateTimeFormatter OUT = DateTimeFormatter.ofPattern("MM/dd");

    // 傳入 LocalDate
    public static String weekRange(LocalDate date) {
        LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return OUT.format(monday) + " ~ " + OUT.format(sunday);
    }

    // 傳入字串 (ISO yyyy-MM-dd)
    public static String weekRange(String isoDate) {
        return weekRange(LocalDate.parse(isoDate));
    }

}
