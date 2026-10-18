package com.ceylonguidehub.dto;

import com.ceylonguidehub.entity.GuideProfile;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class GuideForm {
    @NotBlank @Size(max = 150)
    private String headline;
    @NotBlank @Size(max = 4000)
    private String bio;
    @NotBlank @Size(max = 60)
    private String region;
    @NotBlank @Size(max = 200)
    private String languages;
    @NotBlank @Size(max = 300)
    private String specialties;
    @NotNull @DecimalMin("1.00") @DecimalMax("1000.00")
    private BigDecimal hourlyRate;
    @Min(0) @Max(60)
    private int yearsExperience;
    @Size(max = 30)
    private String phone;

    public static GuideForm from(GuideProfile g) {
        GuideForm f = new GuideForm();
        f.headline = g.getHeadline();
        f.bio = g.getBio();
        f.region = g.getRegion();
        f.languages = g.getLanguages();
        f.specialties = g.getSpecialties();
        f.hourlyRate = g.getHourlyRate();
        f.yearsExperience = g.getYearsExperience();
        f.phone = g.getPhone();
        return f;
    }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getLanguages() { return languages; }
    public void setLanguages(String languages) { this.languages = languages; }
    public String getSpecialties() { return specialties; }
    public void setSpecialties(String specialties) { this.specialties = specialties; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
    public int getYearsExperience() { return yearsExperience; }
    public void setYearsExperience(int yearsExperience) { this.yearsExperience = yearsExperience; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
