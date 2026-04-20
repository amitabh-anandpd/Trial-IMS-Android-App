package com.trialims.models;

import com.google.gson.annotations.SerializedName;

public class SystemConfiguration {

    private long id;

    @SerializedName("grading_system")
    private String gradingSystem;

    @SerializedName("auto_unique_ids")
    private boolean autoUniqueIds;

    @SerializedName("unique_id_prefix")
    private String uniqueIdPrefix;

    @SerializedName("unique_id_padding")
    private int uniqueIdPadding;

    @SerializedName("default_country")
    private String defaultCountry;

    @SerializedName("default_currency")
    private String defaultCurrency;

    @SerializedName("default_time_zone")
    private String defaultTimeZone;

    @SerializedName("default_language")
    private String defaultLanguage;

    @SerializedName("updated_at")
    private String updatedAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getGradingSystem() {
        return gradingSystem;
    }

    public void setGradingSystem(String gradingSystem) {
        this.gradingSystem = gradingSystem;
    }

    public boolean isAutoUniqueIds() {
        return autoUniqueIds;
    }

    public void setAutoUniqueIds(boolean autoUniqueIds) {
        this.autoUniqueIds = autoUniqueIds;
    }

    public String getUniqueIdPrefix() {
        return uniqueIdPrefix;
    }

    public void setUniqueIdPrefix(String uniqueIdPrefix) {
        this.uniqueIdPrefix = uniqueIdPrefix;
    }

    public int getUniqueIdPadding() {
        return uniqueIdPadding;
    }

    public void setUniqueIdPadding(int uniqueIdPadding) {
        this.uniqueIdPadding = uniqueIdPadding;
    }

    public String getDefaultCountry() {
        return defaultCountry;
    }

    public void setDefaultCountry(String defaultCountry) {
        this.defaultCountry = defaultCountry;
    }

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = defaultCurrency;
    }

    public String getDefaultTimeZone() {
        return defaultTimeZone;
    }

    public void setDefaultTimeZone(String defaultTimeZone) {
        this.defaultTimeZone = defaultTimeZone;
    }

    public String getDefaultLanguage() {
        return defaultLanguage;
    }

    public void setDefaultLanguage(String defaultLanguage) {
        this.defaultLanguage = defaultLanguage;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
