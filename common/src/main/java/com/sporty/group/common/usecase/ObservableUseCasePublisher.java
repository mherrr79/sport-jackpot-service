package com.sporty.group.common.usecase;


import com.sporty.group.common.model.UseCase;

public class ObservableUseCasePublisher extends BeanAwareUseCasePublisher {

    public <R, T extends UseCase> void register(Class<T> useCaseClass, UseCaseHandler<R, T> useCaseHandler) {
        UseCaseHandlerRegistry.INSTANCE.register(useCaseClass, useCaseHandler);
    }
}
