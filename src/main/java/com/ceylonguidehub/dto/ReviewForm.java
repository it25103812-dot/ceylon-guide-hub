package com.ceylonguidehub.dto;

import jakarta.validation.constraints.*;

public class ReviewForm {
    private Long bookingId;
    @Min(1) @Max(5)
    private int rating = 5;
    @NotBlank @Size(max = 2000)
    private String comment;

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
