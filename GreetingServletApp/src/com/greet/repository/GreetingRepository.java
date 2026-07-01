package com.greet.repository;

import com.greet.model.Greeting;

import java.util.List;

/**
 * Data-access contract for the {@code greetings} table.
 */
public interface GreetingRepository {

    /**
     * Returns all greetings, newest first, with the author's username joined in.
     *
     * @return a (possibly empty) list of greetings
     */
    List<Greeting> findAll();

    /**
     * Finds a single greeting by its id.
     *
     * @param id the greeting id
     * @return the matching {@link Greeting}, or {@code null} if not found
     */
    Greeting findById(int id);

    /**
     * Inserts a new greeting.
     *
     * @param greeting the greeting to persist
     * @return the number of rows affected (1 on success)
     */
    int save(Greeting greeting);

    /**
     * Updates an existing greeting's message and image path.
     *
     * @param greeting the greeting carrying the id and new values
     * @return the number of rows affected (1 on success)
     */
    int update(Greeting greeting);

    /**
     * Deletes a greeting by id.
     *
     * @param id the greeting id
     * @return the number of rows affected (1 on success)
     */
    int deleteById(int id);
}
