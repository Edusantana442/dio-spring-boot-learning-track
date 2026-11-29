package dio.budgeting.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ListTransactionsTest {

    @Autowired
    private ListTransactionsByCategoryUseCase useCase;

    @Test
    void testList() {
        useCase.testList();
    }
}
