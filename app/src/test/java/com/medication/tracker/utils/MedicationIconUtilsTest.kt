package com.medication.tracker.utils

import com.medication.tracker.R
import com.medication.tracker.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Test

class MedicationIconUtilsTest {

    // ── iconFor: spray ────────────────────────────────────────────────────────

    @Test
    fun iconFor_spray_returnsSprayIcon() {
        assertEquals(R.drawable.ic_spray, MedicationIconUtils.iconFor("Nasal Spray", "1 spray"))
    }

    // ── iconFor: drops / eye ──────────────────────────────────────────────────

    @Test
    fun iconFor_drops_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Eye Drops", "2 DROPS"))
    }

    @Test
    fun iconFor_eyeKeywordWithoutDrop_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Eye Wash", "1 dose"))
    }

    // ── iconFor: liquid family (ml / liquid / syrup / spoon / cc) ────────────

    @Test
    fun iconFor_milliliters_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Cough Medicine", "10 ML"))
    }

    @Test
    fun iconFor_liquid_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Pain Reliever", "Liquid"))
    }

    @Test
    fun iconFor_syrup_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Cough Syrup", "1 spoon"))
    }

    @Test
    fun iconFor_spoon_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Honey Remedy", "1 spoon"))
    }

    @Test
    fun iconFor_cc_returnsDropIcon() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Injection", "5 CC"))
    }

    // ── iconFor: tablet ───────────────────────────────────────────────────────

    @Test
    fun iconFor_tablet_returnsTabletIcon() {
        assertEquals(R.drawable.ic_tablet, MedicationIconUtils.iconFor("Aspirin", "1 TABLET"))
    }

    // ── iconFor: pills / capsule fall through to the generic pill icon ───────

    @Test
    fun iconFor_pills_returnsPillIcon() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Ibuprofen", "2 PILLS"))
    }

    @Test
    fun iconFor_capsule_returnsPillIcon() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Antibiotic", "1 CAPSULE"))
    }

    // ── iconFor: vitamin / supplement family ─────────────────────────────────

    @Test
    fun iconFor_vitamin_returnsLeafIcon() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Vitamin D3", "1000 IU"))
    }

    @Test
    fun iconFor_omega_returnsLeafIcon() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Omega 3", "1 CAPSULE"))
    }

    @Test
    fun iconFor_calcium_returnsLeafIcon() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Calcium Plus", "500 MG"))
    }

    @Test
    fun iconFor_magnesium_returnsLeafIcon() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Magnesium Citrate", "1 TABLET"))
    }

    @Test
    fun iconFor_supplement_returnsLeafIcon() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Daily Supplement", "1 PILL"))
    }

    // ── iconFor: unmatched units fall back to the generic pill icon ──────────

    @Test
    fun iconFor_carton_returnsPillIconFallback() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Medicine X", "1 CARTON"))
    }

    @Test
    fun iconFor_iuUnit_returnsPillIconFallback() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Medicine Y", "400 IU"))
    }

    @Test
    fun iconFor_mgUnit_returnsPillIconFallback() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Medicine Z", "50 MG"))
    }

    @Test
    fun iconFor_unrecognizedText_returnsPillIconFallback() {
        assertEquals(R.drawable.ic_pill, MedicationIconUtils.iconFor("Foo Bar", "Quantum Dose"))
    }

    // ── iconFor: case-insensitive matching ────────────────────────────────────

    @Test
    fun iconFor_uppercaseSpray_returnsSprayIcon() {
        assertEquals(R.drawable.ic_spray, MedicationIconUtils.iconFor("NASAL SPRAY", "1 SPRAY"))
    }

    @Test
    fun iconFor_mixedCaseTablet_returnsTabletIcon() {
        assertEquals(R.drawable.ic_tablet, MedicationIconUtils.iconFor("Paracetamol", "1 TaBLeT"))
    }

    // ── iconFor: matching from name text vs. dosage text ──────────────────────

    @Test
    fun iconFor_keywordOnlyInName_isMatched() {
        assertEquals(R.drawable.ic_spray, MedicationIconUtils.iconFor("Throat Spray", "1 unit"))
    }

    @Test
    fun iconFor_keywordOnlyInDosage_isMatched() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Medicine A", "10 ML"))
    }

    // ── iconFor: keyword priority order ────────────────────────────────────────

    @Test
    fun iconFor_sprayTakesPriorityOverDrop() {
        assertEquals(R.drawable.ic_spray, MedicationIconUtils.iconFor("Spray Drops", "1 dose"))
    }

    @Test
    fun iconFor_dropTakesPriorityOverVitamin() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Vitamin Eye Drops", "1 dose"))
    }

    @Test
    fun iconFor_vitaminTakesPriorityOverTablet() {
        assertEquals(R.drawable.ic_leaf, MedicationIconUtils.iconFor("Vitamin C", "1 TABLET"))
    }

    @Test
    fun iconFor_liquidFamilyTakesPriorityOverTablet() {
        assertEquals(R.drawable.ic_drop, MedicationIconUtils.iconFor("Chewable Tablet", "5 ML"))
    }

    // ── tileBackgroundFor ────────────────────────────────────────────────────

    @Test
    fun tileBackgroundFor_morning_returnsWarmTile() {
        assertEquals(R.drawable.bg_icon_tile_warm, MedicationIconUtils.tileBackgroundFor(TimeSlot.MORNING))
    }

    @Test
    fun tileBackgroundFor_afternoon_returnsMintTile() {
        assertEquals(R.drawable.bg_icon_tile_mint, MedicationIconUtils.tileBackgroundFor(TimeSlot.AFTERNOON))
    }

    @Test
    fun tileBackgroundFor_evening_returnsLavenderTile() {
        assertEquals(R.drawable.bg_icon_tile_lavender, MedicationIconUtils.tileBackgroundFor(TimeSlot.EVENING))
    }

    // ── tintColorFor ─────────────────────────────────────────────────────────

    @Test
    fun tintColorFor_morning_returnsMorningColor() {
        assertEquals(R.color.morning, MedicationIconUtils.tintColorFor(TimeSlot.MORNING))
    }

    @Test
    fun tintColorFor_afternoon_returnsPrimaryColor() {
        assertEquals(R.color.primary, MedicationIconUtils.tintColorFor(TimeSlot.AFTERNOON))
    }

    @Test
    fun tintColorFor_evening_returnsEveningColor() {
        assertEquals(R.color.evening, MedicationIconUtils.tintColorFor(TimeSlot.EVENING))
    }
}
