package microarch.delivery.core.courier;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import microarch.delivery.core.domain.model.courier.Assignment;
import microarch.delivery.core.domain.model.courier.AssignmentStatus;
import microarch.delivery.core.domain.model.kernel.Location;
import microarch.delivery.core.domain.model.kernel.Volume;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class AssignmentTest {
    private final UUID orderId = UUID.randomUUID();
    private final Volume volume = Volume.create(BigDecimal.ONE).getValue();
    private final Location location = Location.create(5, 5).getValue();

    @Test
    public void shouldCreateAssignmentWithAssignedStatus() {
        Result<Assignment, Error> result = Assignment.create(orderId, volume, location, AssignmentStatus.ASSIGNED);

        assertThat(result.isSuccess()).isTrue();
        Assignment assignment = result.getValue();
        assertThat(assignment.getId()).isNotNull();
        assertThat(assignment.getOrderId()).isEqualTo(orderId);
        assertThat(assignment.getVolume()).isEqualTo(volume);
        assertThat(assignment.getLocation()).isEqualTo(location);
        assertThat(assignment.getStatus()).isEqualTo(AssignmentStatus.ASSIGNED);
    }

    @ParameterizedTest(name = "Missing {3}")
    @MethodSource("provideMissingRequiredArguments")
    public void shouldReturnErrorWhenRequiredArgumentIsMissing(UUID orderId, Volume volume,
                                                               Location location, String missingField) {
        Result<Assignment, Error> result = Assignment.create(orderId, volume, location, AssignmentStatus.ASSIGNED);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(GeneralErrors.valueIsRequired(missingField));
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(value = AssignmentStatus.class, names = "COMPLETED")
    public void shouldReturnErrorWithInvalidInitialStatus(AssignmentStatus status) {
        Result<Assignment, Error> result = Assignment.create(orderId, volume, location, status);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(GeneralErrors.valueIsInvalid("status", status));
    }

    @ParameterizedTest
    @MethodSource("provideLocationsWithinOneStep")
    public void shouldAllowCompletionWithinOneStep(int courierX, int courierY) {
        Assignment assignment = Assignment.create(orderId, volume, location, AssignmentStatus.ASSIGNED).getValue();
        Location courierLocation = Location.create(courierX, courierY).getValue();

        Result<Void, Error> result = assignment.complete(courierLocation);

        assertThat(result.isSuccess()).isTrue();
    }

    @ParameterizedTest
    @MethodSource("provideLocationsBeyondOneStep")
    public void shouldRejectCompletionBeyondOneStep(int courierX, int courierY, int distance) {
        Assignment assignment = Assignment.create(orderId, volume, location, AssignmentStatus.ASSIGNED).getValue();
        Location courierLocation = Location.create(courierX, courierY).getValue();

        Result<Void, Error> result = assignment.complete(courierLocation);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(GeneralErrors.valueMustBeLessOrEqual("distance", distance, 1));
        assertThat(assignment.getStatus()).isEqualTo(AssignmentStatus.ASSIGNED);
    }

    private static Stream<Arguments> provideMissingRequiredArguments() {
        UUID orderId = UUID.randomUUID();
        Volume volume = Volume.create(BigDecimal.ONE).getValue();
        Location location = Location.create(5, 5).getValue();

        return Stream.of(
                Arguments.of(null, volume, location, "orderId"),
                Arguments.of(orderId, null, location, "volume"),
                Arguments.of(orderId, volume, null, "location")
        );
    }

    private static Stream<Arguments> provideLocationsWithinOneStep() {
        return Stream.of(
                Arguments.of(5, 5),
                Arguments.of(5, 6)
        );
    }

    private static Stream<Arguments> provideLocationsBeyondOneStep() {
        return Stream.of(
                Arguments.of(6, 6, 2),
                Arguments.of(1, 1, 8)
        );
    }
}
