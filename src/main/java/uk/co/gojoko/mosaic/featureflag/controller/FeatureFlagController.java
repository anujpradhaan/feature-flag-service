package uk.co.gojoko.mosaic.featureflag.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import uk.co.gojoko.mosaic.featureflag.mapper.FeatureFlagRequestMapper;
import uk.co.gojoko.mosaic.featureflag.service.FeatureFlagService;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.FeatureFlagApi;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlag;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.FeatureFlagResponse;
import uk.co.gojoko.mosaic.openapi.feature_flag_service.v0.server.models.UpdateFeatureFlagRequest;

@RestController
@RequiredArgsConstructor
public class FeatureFlagController implements FeatureFlagApi {

  private final FeatureFlagService featureFlagService;
  private final FeatureFlagRequestMapper featureFlagRequestMapper;

  @Override
  public ResponseEntity<FeatureFlag> createFeatureFlag(FeatureFlag createFeatureFlag) {
    return ResponseEntity.ok(featureFlagService.createFeatureFlag(createFeatureFlag));
  }

  @Override
  public ResponseEntity<FeatureFlagResponse> checkFeatureFlag(
      FeatureFlagCheckRequest featureFlagCheckRequest) {
    return ResponseEntity.ok(featureFlagService.getFeatureFlagResponse(featureFlagCheckRequest));
  }

  @Override
  public ResponseEntity<FeatureFlag> updateFeatureFlag(
      String featureFlagKey, UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    return ResponseEntity.ok(
        featureFlagRequestMapper.mapToApiModel(
            featureFlagService.updateFeatureFlag(featureFlagKey, updateFeatureFlagRequest)));
  }

  @Override
  public ResponseEntity<Void> deleteFeatureFlag(String featureFlagKey) {
    featureFlagService.deleteFeatureFlag(featureFlagKey);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @Override
  public ResponseEntity<FeatureFlag> getFeatureFlag(String featureFlagKey) {
    return ResponseEntity.ok(featureFlagService.getFeatureFlagDetails(featureFlagKey));
  }
}
