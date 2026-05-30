package com.sporty.group.jackpot.bet;

import com.sporty.group.jackpot.bet.model.Bet;
import com.sporty.group.jackpot.bet.port.BetCreationEventPort;
import com.sporty.group.jackpot.bet.usecase.CreateBet;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CreateBetHandlerTest {

    private final BetCreationEventPort betCreationEventPort = mock(BetCreationEventPort.class);
    private final CreateBetHandler handler = new CreateBetHandler(betCreationEventPort);

    @Test
    void publishesBetAndReturnsIt() {
        // given
        var useCase = new CreateBet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("12.50"));
        var expected = new Bet(useCase.betId(), useCase.userId(), useCase.jackpotId(), useCase.amount());

        // when
        Bet result = handler.handle(useCase);

        // then
        verify(betCreationEventPort).publish(expected);
        assertThat(result).isEqualTo(expected);
    }
}
