package com.example.booking.saga;

/**
 * One step of a saga.
 */
public interface SagaStep {

  void execute(SagaContext context);
}
