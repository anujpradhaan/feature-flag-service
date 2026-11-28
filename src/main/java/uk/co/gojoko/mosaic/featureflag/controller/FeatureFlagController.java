package uk.co.gojoko.mosaic.featureflag.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.gojoko.mosaic.featureflag.mapper.FeatureFlagRequestMapper;
import uk.co.gojoko.mosaic.featureflag.model.FeatureFlag;
import uk.co.gojoko.mosaic.featureflag.model.FeatureFlagCheckRequest;
import uk.co.gojoko.mosaic.featureflag.model.FeatureFlagResponse;
import uk.co.gojoko.mosaic.featureflag.model.UpdateFeatureFlagRequest;
import uk.co.gojoko.mosaic.featureflag.service.FeatureFlagService;

@RestController
@RequestMapping("/v0/feature-flag")
@RequiredArgsConstructor
public class FeatureFlagController {

  private final FeatureFlagService featureFlagService;
  private final FeatureFlagRequestMapper featureFlagRequestMapper;

  @PostMapping
  public ResponseEntity<FeatureFlag> createFeatureFlag(
      @Valid @RequestBody FeatureFlag createFeatureFlag) {
    return ResponseEntity.ok(featureFlagService.createFeatureFlag(createFeatureFlag));
  }

  @PostMapping("/check")
  public ResponseEntity<FeatureFlagResponse> checkFeatureFlag(
      @Valid @RequestBody FeatureFlagCheckRequest featureFlagCheckRequest) {
    return ResponseEntity.ok(featureFlagService.getFeatureFlagResponse(featureFlagCheckRequest));
  }

  @PatchMapping("/{featureFlagKey}")
  public ResponseEntity<FeatureFlag> updateFeatureFlag(
      @PathVariable String featureFlagKey,
      @Valid @RequestBody UpdateFeatureFlagRequest updateFeatureFlagRequest) {
    return ResponseEntity.ok(
        featureFlagRequestMapper.mapToApiModel(
            featureFlagService.updateFeatureFlag(featureFlagKey, updateFeatureFlagRequest)));
  }

  @DeleteMapping("/{featureFlagKey}")
  public ResponseEntity<Void> deleteFeatureFlag(@PathVariable String featureFlagKey) {
    featureFlagService.deleteFeatureFlag(featureFlagKey);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/{featureFlagKey}")
  public ResponseEntity<FeatureFlag> getFeatureFlag(@PathVariable String featureFlagKey) {
    return ResponseEntity.ok(featureFlagService.getFeatureFlagDetails(featureFlagKey));
  }
}
