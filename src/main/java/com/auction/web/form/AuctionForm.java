package com.auction.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class AuctionForm {

    @NotBlank(message = "{auction.title.required}")
    @Size(max = 200, message = "{auction.title.size}")
    private String title;

    @Size(max = 2000, message = "{auction.description.size}")
    private String description;

    @NotNull(message = "{auction.startsAt.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startsAt;

    @NotNull(message = "{auction.endsAt.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime endsAt;

    @NotNull(message = "{auction.antiSnipe.required}")
    @Min(value = 0, message = "{auction.antiSnipe.range}")
    @Max(value = 3600, message = "{auction.antiSnipe.range}")
    private Integer antiSnipeWindowSec = 120;

    @NotNull(message = "{auction.extension.required}")
    @Min(value = 0, message = "{auction.extension.range}")
    @Max(value = 3600, message = "{auction.extension.range}")
    private Integer extensionSec = 120;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
    public LocalDateTime getEndsAt() { return endsAt; }
    public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }
    public Integer getAntiSnipeWindowSec() { return antiSnipeWindowSec; }
    public void setAntiSnipeWindowSec(Integer antiSnipeWindowSec) { this.antiSnipeWindowSec = antiSnipeWindowSec; }
    public Integer getExtensionSec() { return extensionSec; }
    public void setExtensionSec(Integer extensionSec) { this.extensionSec = extensionSec; }
}