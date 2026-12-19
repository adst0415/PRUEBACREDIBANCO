package com.credibanco.qa.screenplay;

import java.util.Arrays;

public class Actor {
  private final String name;
  private CallRestfulBooker apiAbility;

  private Actor(String name) {
    this.name = name;
  }

  public static Actor named(String name) {
    return new Actor(name);
  }

  public Actor whoCanUse(CallRestfulBooker apiAbility) {
    this.apiAbility = apiAbility;
    return this;
  }

  public String getName() {
    return name;
  }

  public CallRestfulBooker api() {
    if (apiAbility == null) {
      throw new IllegalStateException("El actor " + name + " no tiene la habilidad CallRestfulBooker");
    }
    return apiAbility;
  }

  public void attemptsTo(Performable... tasks) {
    Arrays.stream(tasks).forEach(task -> task.performAs(this));
  }

  public <T> T asksFor(Question<T> question) {
    return question.answeredBy(this);
  }
}