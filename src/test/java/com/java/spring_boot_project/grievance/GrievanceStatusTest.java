package com.java.spring_boot_project.grievance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GrievanceStatusTest {

    @ParameterizedTest
    @CsvSource({"OPEN,ASSIGNED", "OPEN,REJECTED", "ASSIGNED,RESOLVED", "ASSIGNED,REJECTED",
            "RESOLVED,CLOSED", "RESOLVED,OPEN", "REJECTED,CLOSED", "REJECTED,OPEN"})
    void allowsValidMoves(GrievanceStatus from, GrievanceStatus to) {
        assertThat(from.canMoveTo(to)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(GrievanceStatus.class)
    void closedIsFinalAndNothingMovesToItself(GrievanceStatus status) {
        assertThat(GrievanceStatus.CLOSED.canMoveTo(status)).isFalse();
        assertThat(status.canMoveTo(status)).isFalse();
    }

    @Test
    void rejectedMoveLeavesTheGrievanceUnchanged() {
        Grievance grievance = new Grievance("Streetlight", "Not working", "Ward 4");
        assertThatThrownBy(() -> grievance.moveTo(GrievanceStatus.CLOSED))
                .isInstanceOf(InvalidTransitionException.class);
        assertThat(grievance.getStatus()).isEqualTo(GrievanceStatus.OPEN);
    }
}
