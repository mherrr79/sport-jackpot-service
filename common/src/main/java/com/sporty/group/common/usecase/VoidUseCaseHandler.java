package com.sporty.group.common.usecase;

import com.sporty.group.common.model.UseCase;

public interface VoidUseCaseHandler<T extends UseCase> {

    void handle(T useCase);
}
