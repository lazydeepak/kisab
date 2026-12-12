package com.susankhya.kisab.ui

import com.susankhya.kisab.domain.Party
import com.susankhya.kisab.domain.PartyRole

/**
 * Pure dirty check for the party editor form, extracted for JVM tests.
 *
 * A closed/cleared form ([editingPartyId] null, blank texts, CUSTOMER role)
 * is never dirty — the hide path in the activity guarantees that state.
 * Otherwise the form is dirty when its trimmed values differ from the
 * persisted party (or from empty defaults for a new party).
 */
internal fun isPartyFormDirty(
    editingPartyId: String?,
    name: String,
    role: PartyRole,
    contact: String,
    notes: String,
    persisted: Party?,
): Boolean {
    if (editingPartyId == null && name.isBlank() && contact.isBlank() && notes.isBlank() &&
        role == PartyRole.CUSTOMER
    ) {
        return false
    }
    val baselineName = persisted?.name ?: ""
    val baselineRole = persisted?.role ?: PartyRole.CUSTOMER
    val baselineContact = persisted?.contact ?: ""
    val baselineNotes = persisted?.notes ?: ""
    return name.trim() != baselineName ||
        role != baselineRole ||
        contact.trim() != baselineContact ||
        notes.trim() != baselineNotes
}
