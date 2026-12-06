package co.fixgo.client.service;

/** Writes audit records (BD-06). Callers pass ids and action names only, never personal data. */
public interface AuditService {

    /** Joins the caller's transaction, so the record commits or rolls back with the operation. */
    void success(Long userId, String action);

    /** Own transaction: the record survives even when the caller's operation is rolled back. */
    void failure(Long userId, String action);
}
