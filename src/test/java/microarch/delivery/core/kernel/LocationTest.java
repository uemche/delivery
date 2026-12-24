package microarch.delivery.core.kernel;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import microarch.delivery.core.domain.model.kernel.Location;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class LocationTest {
    @Test
    public void shouldBeCorrectWithCorrectParams() {
        Result<Location, Error> result = Location.create(5, 5);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getCoordinateX()).isEqualTo(5);
        assertThat(result.getValue().getCoordinateY()).isEqualTo(5);
    }

    @ParameterizedTest
    @MethodSource("provideInvalidArguments")
    public void shouldReturnErrorWithInvalidParams(Integer x, Integer y, String invalidFieldName, Integer invalidFieldValue) {
        Result<Location, Error> result = Location.create(x, y);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getError()).isEqualTo(GeneralErrors.valueIsInvalid(invalidFieldName, invalidFieldValue));
    }

    @Test
    public void shouldBeEqualWithEqualCoordinates() {
        Result<Location, Error> resultLocationA = Location.create(4, 3);
        Result<Location, Error> resultLocationB = Location.create(4, 3);

        assertThat(resultLocationA.isSuccess()).isTrue();
        assertThat(resultLocationB.isSuccess()).isTrue();
        assertThat(resultLocationA.getValue().equals(resultLocationB.getValue())).isTrue();
    }

    @ParameterizedTest
    @MethodSource("provideDistanceCalculationArguments")
    public void shouldCalculateDistanceCorrect(Integer startX, Integer startY, Integer destX, Integer destY, Integer distance) {
        Location startLocation = Location.create(startX, startY).getValue();
        Location destLocation = Location.create(destX, destY).getValue();

        Result<Integer, Error> distanceResult = startLocation.calculateDistance(destLocation);
        assertThat(distanceResult.isSuccess()).isTrue();
        assertThat(distanceResult.getValue().equals(distance)).isTrue();
    }

    @Test
    public void shouldReturnErrorWithWrongDestinationForDistance() {
        Location startLocation = Location.create(1, 1).getValue();

        Result<Integer, Error> distanceResult = startLocation.calculateDistance(null);
        assertThat(distanceResult.isSuccess()).isFalse();
        assertThat(distanceResult.getError()).isEqualTo(GeneralErrors.valueIsRequired("destination"));
    }

    private static Stream<Arguments> provideInvalidArguments() {
        return Stream.of(
                Arguments.of(null, null, "coordinate x", null),
                Arguments.of(0, 0, "coordinate x", 0),
                Arguments.of(11, 11, "coordinate x", 11),
                Arguments.of(5, null, "coordinate y", null),
                Arguments.of(null, 5, "coordinate x", null)
        );
    }

    private static Stream<Arguments> provideDistanceCalculationArguments() {
        return Stream.of(
                Arguments.of(1, 1, 10, 10, 18),
                Arguments.of(10, 10, 1, 1, 18),
                Arguments.of(4, 9, 2, 6, 5)
        );
    }
}
