package com.sii.trainingtracker.service;

import java.util.List;

public interface TeamAccessService {

    /**
     * Throws TeamAccessException unless userId is an admin (no Employee record,
     * e.g. the frontend's "admin" sentinel) or belongs to the given team.
     * A null/blank team is unowned/legacy content and is always accessible.
     */
    void checkAccess(String userId, String team);

    /**
     * Throws TeamAccessException unless userId is an admin or belongs to at
     * least one of the given teams. A null/empty list is unowned/legacy
     * content and is always accessible.
     */
    void checkAccessAny(String userId, List<String> teams);
}
