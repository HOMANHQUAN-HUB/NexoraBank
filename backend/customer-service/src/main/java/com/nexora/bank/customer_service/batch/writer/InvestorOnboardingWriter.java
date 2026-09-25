package com.nexora.bank.customer_service.batch.writer;

import com.nexora.bank.customer_service.batch.model.InvestorOnboardingResult;
import com.nexora.bank.customer_service.entity.investor.Investor;
import com.nexora.bank.customer_service.entity.investor.InvestorAccount;
import com.nexora.bank.customer_service.repository.investor.InvestorAccountRepository;
import com.nexora.bank.customer_service.repository.investor.InvestorAddressRepository;
import com.nexora.bank.customer_service.repository.investor.InvestorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Ghi theo đúng thứ tự FK: Investor trước (để có id) -> Address -> Account.
 * Dùng saveAll theo từng danh sách thay vì save() từng dòng lồng nhau,
 * để tận dụng JDBC batch insert (cần thêm batch_size + order_inserts trong
 * application.yml, xem ghi chú cuối job).
 *
 * @Transactional ở đây là transaction của 1 CHUNK (Spring Batch tự quản lý
 * commit/rollback theo chunk-size, không phải theo từng item).
 */
@Component
@RequiredArgsConstructor
public class InvestorOnboardingWriter implements ItemWriter<InvestorOnboardingResult> {

    private final InvestorRepository investorRepository;
    private final InvestorAddressRepository investorAddressRepository;
    private final InvestorAccountRepository investorAccountRepository;

    @Override
    @Transactional
    public void write(Chunk<? extends InvestorOnboardingResult> chunk) {
        List<Investor> investors = new ArrayList<>();
        List<com.nexora.bank.customer_service.entity.investor.InvestorAddress> addresses = new ArrayList<>();
        List<InvestorAccount> accounts = new ArrayList<>();

        for (InvestorOnboardingResult result : chunk) {
            investors.add(result.getInvestor());
            addresses.add(result.getAddress());
            if (result.getAccount() != null) {
                accounts.add(result.getAccount());
            }
        }

        // 1. Investor trước để sinh ID (IDENTITY strategy -> id có ngay sau save)
        investorRepository.saveAll(investors);

        // 2. Address/Account tham chiếu investor.id vừa sinh
        investorAddressRepository.saveAll(addresses);
        if (!accounts.isEmpty()) {
            investorAccountRepository.saveAll(accounts);
        }
    }
}