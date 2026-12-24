package microarch.delivery.core.kernel;

import libs.errs.Error;
import libs.errs.GeneralErrors;
import libs.errs.Result;
import microarch.delivery.core.domain.model.kernel.Volume;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class VolumeTest {
    @ParameterizedTest
    @ValueSource(strings = {"0.01", "1", "2.5"})
    public void shouldCreateVolumeWithPositiveLiters(BigDecimal liters) {
        Result<Volume, Error> result = Volume.create(liters);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getLiters()).isEqualByComparingTo(liters);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01", "-1"})
    public void shouldReturnErrorWithNonPositiveLiters(BigDecimal liters) {
        Result<Volume, Error> result = Volume.create(liters);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(GeneralErrors.valueMustBeGreaterThan("liters", liters, BigDecimal.ZERO));
    }

    @Test
    public void shouldCompareVolumesByLiters() {
        Volume volume = Volume.create(BigDecimal.ONE).getValue();

        assertThat(volume).isEqualTo(Volume.create(BigDecimal.ONE).getValue());
        assertThat(volume).isNotEqualTo(Volume.create(BigDecimal.TEN).getValue());
    }

    @Test
    public void shouldTreatEqualLitersWithDifferentScalesAsEqual() {
        Volume volumeA = Volume.create(new BigDecimal("1.0")).getValue();
        Volume volumeB = Volume.create(new BigDecimal("1.00")).getValue();

        assertThat(volumeA).isEqualTo(volumeB).hasSameHashCodeAs(volumeB);
        assertThat(volumeA.compareTo(volumeB)).isZero();
    }
}
