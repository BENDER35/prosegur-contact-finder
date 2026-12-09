package com.prosegur.contactfinder;

import java.util.List;

/** Data records used by the finder. */
public final class Models {
    private Models() {
    }

    public record Contact(
            String id,
            String countryCode,
            String country,
            String organization,
            String category,
            String name,
            String service,
            String phone,
            String email,
            String address,
            String city,
            String website,
            String sourceUrl,
            String notes) {
    }

    public record Person(
            String id,
            String name,
            String role,
            String organization,
            String countryCode,
            String country,
            String area,
            String email,
            String phone,
            String address,
            String website,
            String sourceUrl,
            String bio,
            String notes) {
    }

    public record Source(
            String id,
            String title,
            String url,
            String type,
            String lastChecked,
            String notes) {
    }

    /** Unified result row used by search/list/output. */
    public record Hit(
            String type,
            String id,
            String name,
            String role,
            String organization,
            String countryCode,
            String country,
            String category,
            String phone,
            String email,
            String address,
            String city,
            String website,
            String sourceUrl,
            String notes,
            String bio) {
    }

    public record CheckResult(String sourceId, String title, String url, boolean ok, int status, String error) {
    }

    public record Dataset(List<Contact> contacts, List<Person> people, List<Source> sources, String origin) {
    }
}
