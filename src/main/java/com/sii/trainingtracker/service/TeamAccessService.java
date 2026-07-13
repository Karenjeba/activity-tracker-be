package com.sii.trainingtracker.service;

public interface TeamAccessService {

    /**
     * Throws TeamAccessException unless userId is an admin (no Employee record,
     * e.g. the frontend's "admin" sentinel) or belongs to the given team.
     * A null/blank team is unowned/legacy content and is always accessible.
     */
    void checkAccess(String userId, String team);
}
