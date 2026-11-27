package uk.co.gojoko.mosaic.featureflag.repository;

import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.Key;

@Component
@RequiredArgsConstructor
public class DynamoDBCrudRepository<T> {

  private final DynamoDbTemplate dynamoDbTemplate;

  public T save(T object) {
    return dynamoDbTemplate.save(object);
  }

  public T update(T object) {
    return dynamoDbTemplate.update(object);
  }

  public T get(String partitionKey, Class<T> clazz) {
    var key = Key.builder().partitionValue(partitionKey).build();
    return dynamoDbTemplate.load(key, clazz);
  }

  public void delete(String partitionKey, Class<T> clazz) {
    var key = Key.builder().partitionValue(partitionKey).build();
    dynamoDbTemplate.delete(key, clazz);
  }

  public void delete(T object) {
    dynamoDbTemplate.delete(object);
  }
}
