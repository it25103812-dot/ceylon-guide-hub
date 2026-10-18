package com.ceylonguidehub.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class BookingForm {
    @NotNull
    private Long guideId;
    @NotNull @Future(message = "Tour date must be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tourDate;
    @Min(1) @Max(12)
    private int durationHours = 4;
    @Min(1) @Max(30)
    private int numberOfPeople = 1;
    @Size(max = 200)
    private String meetingPoint;
    @Size(max = 1000)
    private String notes;

    public Long getGuideId() { return guideId; }
    public void setGuideId(Long guideId) { this.guideId = guideId; }
    public LocalDate getTourDate() { return tourDate; }
    public void setTourDate(LocalDate tourDate) { this.tourDate = tourDate; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public int getNumberOfPeople() { return numberOfPeople; }
    public void setNumberOfPeople(int numberOfPeople) { this.numberOfPeople = numberOfPeople; }
    public String getMeetingPoint() { return meetingPoint; }
    public void setMeetingPoint(String meetingPoint) { this.meetingPoint = meetingPoint; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
