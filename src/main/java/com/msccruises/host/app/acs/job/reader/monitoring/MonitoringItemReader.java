package com.msccruises.host.app.acs.job.reader.monitoring;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Queue;

@Slf4j
@Component
@RequiredArgsConstructor
public class MonitoringItemReader implements ItemReader<User> {
    private final UserRepository userRepository;
    private Queue<User> queue = null;

    @Override
    public User read() {
        if(queue == null) {
            queue = new ArrayDeque<>(userRepository.accountsToMonitor());
            log.info("Started Monitoring accounts step, queue size: {}", queue.size());
        }

        return queue.poll();
    }
}
