package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * SR-05: every (current status, target status, role) combination checked against FS-01 section 2.
 * The expected table is written here by hand from FS-01, independently of TransitionRules.
 */
class TransitionTableTest {

    private static final Set<Role> NOBODY = Set.of(); // system timer only (T-05)

    private static final Map<String, Set<Role>> FS01 = Map.ofEntries(
            Map.entry("OPEN>ASSIGNED", Set.of(Role.MANAGER, Role.TECHNICIAN)),                     // T-01
            Map.entry("ASSIGNED>IN_PROGRESS", Set.of(Role.TECHNICIAN)),                            // T-02
            Map.entry("IN_PROGRESS>WAITING_FOR_REQUESTER", Set.of(Role.TECHNICIAN)),               // T-03
            Map.entry("WAITING_FOR_REQUESTER>IN_PROGRESS", Set.of(Role.REQUESTER, Role.TECHNICIAN)), // T-04
            Map.entry("WAITING_FOR_REQUESTER>CLOSED", NOBODY),                                     // T-05
            Map.entry("IN_PROGRESS>RESOLVED", Set.of(Role.TECHNICIAN)),                            // T-06
            Map.entry("RESOLVED>CLOSED", Set.of(Role.REQUESTER)),                                  // T-07
            Map.entry("RESOLVED>ASSIGNED", Set.of(Role.REQUESTER, Role.MANAGER)),                  // T-08
            Map.entry("CLOSED>ASSIGNED", Set.of(Role.REQUESTER, Role.MANAGER)),                    // T-08
            Map.entry("OPEN>CANCELLED", Set.of(Role.REQUESTER)),                                   // T-09
            Map.entry("ASSIGNED>CANCELLED", Set.of(Role.REQUESTER)),                               // T-09
            Map.entry("IN_PROGRESS>CANCELLED", Set.of(Role.REQUESTER)),                            // T-09
            Map.entry("WAITING_FOR_REQUESTER>CANCELLED", Set.of(Role.REQUESTER)));                 // T-09

    static Stream<Arguments> allCombinations() {
        List<Arguments> all = new ArrayList<>();
        for (Status from : Status.values()) {
            for (Status to : Status.values()) {
                for (Role role : Role.values()) {
                    all.add(Arguments.of(from, to, role));
                }
            }
        }
        return all.stream();
    }

    @ParameterizedTest(name = "{0} -> {1} by {2}")
    @MethodSource("allCombinations")
    void matchesFs01(Status from, Status to, Role role) {
        Ticket ticket = ticketIn(from);
        Set<Role> permitted = FS01.get(from + ">" + to);

        if (permitted != null && permitted.contains(role)) {
            ticket.changeStatus(to, role);
            assertEquals(to, ticket.getStatus());
        } else {
            InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                    () -> ticket.changeStatus(to, role));
            assertEquals(permitted == null ? "E-01" : "E-02", ex.getCode());
            assertEquals(from, ticket.getStatus());
        }
    }

    /** Brings a new ticket into the given status using only permitted transitions. */
    private static Ticket ticketIn(Status status) {
        Ticket ticket = Ticket.open();
        if (status == Status.OPEN) {
            return ticket;
        }
        if (status == Status.CANCELLED) {
            ticket.changeStatus(Status.CANCELLED, Role.REQUESTER);
            return ticket;
        }
        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);
        if (status == Status.ASSIGNED) {
            return ticket;
        }
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);
        if (status == Status.IN_PROGRESS) {
            return ticket;
        }
        if (status == Status.WAITING_FOR_REQUESTER) {
            ticket.changeStatus(Status.WAITING_FOR_REQUESTER, Role.TECHNICIAN);
            return ticket;
        }
        ticket.changeStatus(Status.RESOLVED, Role.TECHNICIAN);
        if (status == Status.CLOSED) {
            ticket.changeStatus(Status.CLOSED, Role.REQUESTER);
        }
        return ticket;
    }
}
