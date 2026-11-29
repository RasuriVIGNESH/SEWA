package com.vig.sewa.ml;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ModelFeatureSchemaTest {
    @Test void schemaHasTheTrainingFeatureCount() { assertThat(ModelFeatureSchema.FEATURES).hasSize(36); assertThat(ModelFeatureSchema.SIZE).isEqualTo(36); }
    @Test void schemaStartsAndEndsWithExpectedTrainingFeatures() { assertThat(ModelFeatureSchema.FEATURES.getFirst()).isEqualTo("HR"); assertThat(ModelFeatureSchema.FEATURES.getLast()).isEqualTo("Gender"); }
}
