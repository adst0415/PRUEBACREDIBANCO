package com.credibanco.qa.screenplay;

@FunctionalInterface
public interface Question<T> {
  T answeredBy(Actor actor);
}