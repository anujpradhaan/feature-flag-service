package uk.co.gojoko.mosaic.featureflag.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location {
  private List<String> countries;

  public Location countries(List<String> countries) {
    this.countries = countries;
    return this;
  }
}
