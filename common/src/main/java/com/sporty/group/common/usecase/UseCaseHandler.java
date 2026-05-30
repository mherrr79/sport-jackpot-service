package com.sporty.group.common.usecase;

import com.sporty.group.common.model.UseCase;

public interface UseCaseHandler<R, T extends UseCase> {

    R handle(T useCase);
}
