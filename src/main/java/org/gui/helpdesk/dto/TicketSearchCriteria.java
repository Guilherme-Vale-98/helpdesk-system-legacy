package org.gui.helpdesk.dto;

import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;

public class TicketSearchCriteria implements Serializable {

    // user-set filters (bound to the search form)
    private String searchText;
    private TicketStatus status;
    private TicketPriority priority;

    // pagination
    private int page = 0;
    private int pageSize = 10;

    // sorting — sortField is matched against a whitelist in the repository,
    // never concatenated into JPQL as-is
    private String sortField = "createdAt";
    private boolean sortAscending = false;

    // visibility scope — set ONLY by the service from the current user's
    // roles; never trusted from the web layer
    private Long creatorId;
    private Long agentId;
    private List<Long> departmentIds;

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public boolean isSortAscending() {
        return sortAscending;
    }

    public void setSortAscending(boolean sortAscending) {
        this.sortAscending = sortAscending;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public List<Long> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }
}
