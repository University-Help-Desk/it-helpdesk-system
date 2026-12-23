package edu.university.helpdesk.web;

/**
 * Form backing object for the "Submit ticket" Thymeleaf page (BL-23, #23).
 * Category and requestType are bound as Strings so unknown values produce a
 * clean field-level validation error (SR-01) rather than a raw binding error.
 * Requester identity always comes from the authenticated {@code CurrentUser} (SR-16, NFR-03),
 * never from client-submitted form fields.
 */
public class SubmitTicketForm {

    private String title;
    private String description;
    private String category;
    private String requestType;
    private String location;
    private boolean blocksWorkflow;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isBlocksWorkflow() {
        return blocksWorkflow;
    }

    public void setBlocksWorkflow(boolean blocksWorkflow) {
        this.blocksWorkflow = blocksWorkflow;
    }
}
