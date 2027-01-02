

/**
 * Auto-close of RESOLVED claims after N business days, with the holiday calendar it needs.
 * Package-private: triggered only by the scheduler. Uses lifecycle (commands) and domain (repository).
 */
package com.sosmoch.schadenflow.claim.autoclose;