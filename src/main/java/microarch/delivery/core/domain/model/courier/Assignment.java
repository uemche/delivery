package microarch.delivery.core.domain.model.courier;

import libs.ddd.BaseEntity;
import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import lombok.Getter;
import microarch.delivery.core.domain.model.kernel.Location;
import microarch.delivery.core.domain.model.kernel.Volume;

import java.util.UUID;

@Getter
public class Assignment extends BaseEntity<UUID> {
    private UUID orderId;
    private Volume volume;
    private Location location;
    private AssignmentStatus status;

    private Assignment() {
        //JPA
    }

    private Assignment(UUID orderId, Volume volume, Location location, AssignmentStatus status) {
        super(UUID.randomUUID());
        this.orderId = orderId;
        this.volume = volume;
        this.location = location;
        this.status = status;
    }

    public static Result<Assignment, Error> create(UUID orderId, Volume volume, Location location, AssignmentStatus status) {
        if (orderId == null) {
            return Result.failure(GeneralErrors.valueIsRequired("orderId"));
        }
        if (volume == null) {
            return Result.failure(GeneralErrors.valueIsRequired("volume"));
        }
        if (location == null) {
            return Result.failure(GeneralErrors.valueIsRequired("location"));
        }
        if (!AssignmentStatus.ASSIGNED.equals(status)) {
            return Result.failure(GeneralErrors.valueIsInvalid("status", status));
        }
        return Result.success(new Assignment(orderId, volume, location, status));
    }

    public Result<Void, Error> complete(Location courierLocation) {
        if (courierLocation == null) {
            return Result.failure(GeneralErrors.valueIsRequired("courier location"));
        }
        Result<Integer, Error> distanceResult = courierLocation.calculateDistance(location);
        if (distanceResult.isFailure() || distanceResult.isSuccess() && distanceResult.getValue() > 1) {
            return Result.failure(GeneralErrors.valueMustBeLessOrEqual("distance", distanceResult.getValue(), 1));
        }
        status = AssignmentStatus.COMPLETED;
        return Result.success();
    }
}
