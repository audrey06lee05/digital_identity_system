package com.ec25745.digitalid.model;

public class Organisation {

    private String organisationName;
    private OrganisationType organisationType;

    public Organisation(String organisationName,
                        OrganisationType organisationType) {

        this.organisationName = organisationName;
        this.organisationType = organisationType;
    }

    public String getOrganisationName() {
        return organisationName;
    }

    public OrganisationType getOrganisationType() {
        return organisationType;
    }
}