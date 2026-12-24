package microarch.delivery.core.domain.model.kernel;

import libs.ddd.ValueObject;
import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class Volume extends ValueObject<Volume> {
    private BigDecimal liters;

    private Volume() {
        //JPA
    }

    private Volume(BigDecimal liters) {
        this.liters = liters;
    }

    public static Result<Volume, Error> create(BigDecimal liters) {
       if (liters.compareTo(BigDecimal.ZERO) <= 0) {
           return Result.failure(GeneralErrors.valueMustBeGreaterThan("liters", liters, BigDecimal.ZERO));
       }
        return Result.success(new Volume(liters.stripTrailingZeros()));
    }

    @Override
    protected Iterable<Object> equalityComponents() {
        return List.of(liters);
    }
}
