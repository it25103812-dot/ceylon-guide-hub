package com.ceylonguidehub.config;

import java.util.List;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Reference lists shared by many templates. */
@ControllerAdvice
public class GlobalModelAttributes {
    public static final List<String> REGIONS = List.of("Colombo", "Negombo", "Kandy", "Galle", "Mirissa",
            "Ella", "Nuwara Eliya", "Sigiriya", "Anuradhapura", "Jaffna", "Trincomalee", "Yala");
    public static final List<String> SPECIALTIES = List.of("Cultural Heritage", "Wildlife Safari",
            "Hiking & Adventure", "Beach & Surf", "Tea Country", "Food & Culinary", "Photography",
            "Ayurveda & Wellness", "Birdwatching");

    public static final List<String> LANGUAGES = List.of("English", "Sinhala", "Tamil", "German", "French",
            "Japanese", "Chinese", "Russian", "Italian", "Spanish");

    @ModelAttribute("languageOptions")
    public List<String> languageOptions() { return LANGUAGES; }

    @ModelAttribute("regions")
    public List<String> regions() { return REGIONS; }

    @ModelAttribute("specialtyOptions")
    public List<String> specialtyOptions() { return SPECIALTIES; }
}
