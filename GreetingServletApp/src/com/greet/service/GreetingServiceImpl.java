package com.greet.service;

import com.greet.model.Greeting;
import com.greet.repository.GreetingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default {@link GreetingService} implementation.
 *
 * <p>Write operations are wrapped in {@link Transactional} so that a failure
 * mid-operation rolls back cleanly.</p>
 */
@Service
public class GreetingServiceImpl implements GreetingService {

    private final GreetingRepository greetingRepository;

    @Autowired
    public GreetingServiceImpl(GreetingRepository greetingRepository) {
        this.greetingRepository = greetingRepository;
    }

    @Override
    public List<Greeting> getAllGreetings() {
        return greetingRepository.findAll();
    }

    @Override
    public Greeting getGreetingById(int id) {
        return greetingRepository.findById(id);
    }

    @Override
    @Transactional
    public void createGreeting(Greeting greeting) {
        greetingRepository.save(greeting);
    }

    @Override
    @Transactional
    public void updateGreeting(Greeting greeting) {
        greetingRepository.update(greeting);
    }

    @Override
    @Transactional
    public void deleteGreeting(int id) {
        greetingRepository.deleteById(id);
    }
}
