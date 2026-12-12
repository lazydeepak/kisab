package com.susankhya.kisab.ui

import com.susankhya.kisab.domain.Party
import com.susankhya.kisab.domain.PartyRole
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PartyEditorDirtyTest {

    @Test
    fun `closed cleared form is not dirty`() {
        // Regression: after saving a party the editor hides and clears the
        // form; this state must never trigger the discard guard again.
        assertFalse(
            isPartyFormDirty(
                editingPartyId = null,
                name = "",
                role = PartyRole.CUSTOMER,
                contact = "",
                notes = "",
                persisted = null,
            ),
        )
    }

    @Test
    fun `leftover text with no editing party counts as dirty`() {
        // Documents why hide must clear the inputs: leftover values against
        // empty baselines read as unsaved changes.
        assertTrue(
            isPartyFormDirty(
                editingPartyId = null,
                name = "Tester",
                role = PartyRole.CUSTOMER,
                contact = "",
                notes = "",
                persisted = null,
            ),
        )
    }

    @Test
    fun `unchanged existing party is not dirty`() {
        val party = Party(id = "p1", name = "Ram", role = PartyRole.SUPPLIER, contact = "98", notes = "shop")
        assertFalse(
            isPartyFormDirty(
                editingPartyId = "p1",
                name = "Ram",
                role = PartyRole.SUPPLIER,
                contact = "98",
                notes = "shop",
                persisted = party,
            ),
        )
    }

    @Test
    fun `changed fields of existing party are dirty`() {
        val party = Party(id = "p1", name = "Ram", role = PartyRole.CUSTOMER)
        assertTrue(
            isPartyFormDirty(
                editingPartyId = "p1",
                name = "Ram Kumar",
                role = PartyRole.CUSTOMER,
                contact = "",
                notes = "",
                persisted = party,
            ),
        )
        assertTrue(
            isPartyFormDirty(
                editingPartyId = "p1",
                name = "Ram",
                role = PartyRole.BOTH,
                contact = "",
                notes = "",
                persisted = party,
            ),
        )
    }

    @Test
    fun `new party blank is clean and typed is dirty`() {
        assertFalse(
            isPartyFormDirty(null, "", PartyRole.CUSTOMER, "", "", null),
        )
        assertTrue(
            isPartyFormDirty(null, "New", PartyRole.CUSTOMER, "", "", null),
        )
        assertTrue(
            isPartyFormDirty(null, "", PartyRole.SUPPLIER, "", "", null),
        )
    }
}
