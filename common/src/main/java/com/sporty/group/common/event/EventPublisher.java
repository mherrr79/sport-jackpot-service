package com.sporty.group.common.event;


public interface EventPublisher<T extends Event> {

    void publish(T event);

}
