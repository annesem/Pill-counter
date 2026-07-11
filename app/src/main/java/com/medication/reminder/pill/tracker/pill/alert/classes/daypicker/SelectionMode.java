package com.medication.reminder.pill.tracker.pill.alert.classes.daypicker;

public interface SelectionMode {
    SelectionState getSelectionStateAfterSelecting(SelectionState lastSelectionState, MaterialDayPicker.Weekday dayToSelect);
    SelectionState getSelectionStateAfterDeselecting(SelectionState lastSelectionState, MaterialDayPicker.Weekday dayToDeselect);
}
