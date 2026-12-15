package microarch.delivery.core.domain.model.kernel;

import libs.ddd.ValueObject;
import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import lombok.Getter;

import java.util.List;

@Getter
public class Location extends ValueObject<Location> {
    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 10;
    private Integer coordinateX;
    private Integer coordinateY;

    private Location() {
        //JPA
    }

    private Location(Integer coordinateX, Integer coordinateY) {
        this.coordinateX = coordinateX;
        this.coordinateY = coordinateY;
    }

    public static Result<Location, Error> create(Integer coordinateX, Integer coordinateY) {
        if (coordinateX == null || coordinateX < MIN_VALUE || coordinateX > MAX_VALUE) {
            return Result.failure(GeneralErrors.valueIsInvalid("coordinate x", "must be positive integer between " +  MIN_VALUE +  " and " + MAX_VALUE));
        }
        if (coordinateY == null || coordinateY < MIN_VALUE || coordinateY > MAX_VALUE) {
            return Result.failure(GeneralErrors.valueIsInvalid("coordinate y", "must be positive integer between " +  MIN_VALUE +  " and " + MAX_VALUE));
        }

        return Result.success(new Location(coordinateX, coordinateY));
    }

    @Override
    protected Iterable<Object> equalityComponents() {
        return List.of(coordinateX, coordinateY);
    }

    public Result<Integer, Error> calculateDistance(Location destination) {
        if (destination == null) {
            return Result.failure(GeneralErrors.valueIsRequired("destination"));
        }

        return Result.success(Math.abs(this.coordinateX - destination.getCoordinateX()) + Math.abs(this.coordinateY - destination.coordinateY));
    }
}
