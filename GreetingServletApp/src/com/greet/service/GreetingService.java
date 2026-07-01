package com.greet.service;

import com.greet.model.Greeting;

import java.util.List;

/**
 * Business-logic contract for greeting CRUD operations.
 */
public interface GreetingService {

    /** @return all greetings, newest first. */
    List<Greeting> getAllGreetings();

    /**
     * @param id the greeting id
     * @return the greeting, or {@code null} if it does not exist
     */
    Greeting getGreetingById(int id);

    /** Creates a new greeting. */
    void createGreeting(Greeting greeting);

    /** Updates an existing greeting's message and image. */
    void updateGreeting(Greeting greeting);

    /** Deletes a greeting by id. */
    void deleteGreeting(int id);
}
