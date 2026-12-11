/**
 * JWT lifecycle: access-token issuance, signature and claim validation, expiration, issuer/audience validation, and refresh-token integration.
 *
 * <p>Cross-cutting requirements: centralized exception mapping, structured
 * module-specific logging, correlation-ID propagation, input validation,
 * authorization, and automated tests appropriate to each use case.</p>
 *
 * <p>This package establishes the module boundary. Business functionality
 * will be implemented and verified in the planned delivery sequence.</p>
 */
package com.aikya.userservice.module.token;
