package com.saucedemo.lib.utils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JavaUtils {

    public static String getDateAndTime() {
        return new SimpleDateFormat("MMdd_HHmmss_SSS").format(Calendar.getInstance().getTime());
    }

    public static String getDate() {
        return new SimpleDateFormat("MMdd").format(Calendar.getInstance().getTime());
    }

    public static String getDateYMD() {
        long millis = System.currentTimeMillis();
        java.sql.Date date = new java.sql.Date(millis);
        return String.valueOf(date);
    }

    public static String getTime() {
        return new SimpleDateFormat("HHmmss").format(Calendar.getInstance().getTime());
    }

    public static String getTimeInTimezone(String timezone) {
        LocalTime currentTime = LocalTime.now(ZoneId.of(timezone));
        String[] time = currentTime.toString().split(":");
        return time[0] + ":" + time[1];
    }

    public static String dateFromEpoch(long epochInSeconds) {
        Date date = new Date(epochInSeconds);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+5:30"));
        return sdf.format(date);
    }

    public static String dateFromEpochInTimezone(long epochInSeconds, String timezone) {
        Date date = new Date(epochInSeconds);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone(timezone));
        return sdf.format(date);
    }

    public static String timeFromEpochInTimezone(long epochInSeconds, String timezone) {
        Date date = new Date(epochInSeconds);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        sdf.setTimeZone(TimeZone.getTimeZone(timezone));
        return sdf.format(date);
    }

    public static List<Long> getEpochAsRange(int minutes) {
        List<Long> epochList = new ArrayList<>();
        long endTime = Instant.now().toEpochMilli();
        epochList.add(endTime);
        long startTime = new Date((endTime - (minutes * 60000L))).toInstant().toEpochMilli();
        epochList.add(startTime);
        return epochList;
    }

    public static String getDateInTimezone(String patternFormat, String timezone) {
        Date date = new Date();
        DateFormat df = new SimpleDateFormat(patternFormat);
        df.setTimeZone(TimeZone.getTimeZone(timezone));
        return df.format(date);
    }

    public static String dateTimeFormat(String inputDateTime, String inputFormat, String outputFormat)
            throws ParseException {
        SimpleDateFormat inFmt = new SimpleDateFormat(inputFormat);
        SimpleDateFormat outFmt = new SimpleDateFormat(outputFormat);
        Date parsed = inFmt.parse(inputDateTime);
        return outFmt.format(parsed);
    }

    public static String changeTime(String inputTime, String pattern, String unit, int amount)
            throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        Date parsed = sdf.parse(inputTime);
        Calendar c = Calendar.getInstance();
        c.setTime(parsed);

        int field = switch (unit.toUpperCase()) {
            case "YEAR" -> Calendar.YEAR;
            case "MONTH" -> Calendar.MONTH;
            case "DATE" -> Calendar.DATE;
            case "HOUR" -> Calendar.HOUR;
            case "MINUTE" -> Calendar.MINUTE;
            case "SECOND" -> Calendar.SECOND;
            default -> -1;
        };
        if (field == -1) {
            return inputTime;
        }
        c.add(field, amount);
        return sdf.format(c.getTime());
    }

    public static String getFirstMatchRegex(String input, String regex) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(input);
        String firstMatch = null;
        while (m.find()) {
            firstMatch = m.group(0);
        }
        return firstMatch;
    }

    public static String encodeBase64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    public static int getStatusCode(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.connect();
        return conn.getResponseCode();
    }

    public static List<Integer> getTimeDifference(String time1Str, String time2Str) {
        LocalTime t1 = LocalTime.of(
                Integer.parseInt(time1Str.substring(0, 2)),
                Integer.parseInt(time1Str.substring(3, 5)));
        LocalTime t2 = LocalTime.of(
                Integer.parseInt(time2Str.substring(0, 2)),
                Integer.parseInt(time2Str.substring(3, 5)));
        int hours = (int) ChronoUnit.HOURS.between(t1, t2);
        int minutes = (int) ChronoUnit.MINUTES.between(t1, t2) % 60;
        List<Integer> result = new ArrayList<>();
        result.add(hours);
        result.add(minutes);
        return result;
    }
}
