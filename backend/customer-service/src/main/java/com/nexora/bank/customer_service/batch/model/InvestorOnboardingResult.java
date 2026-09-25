package com.nexora.bank.customer_service.batch.model;

import com.nexora.bank.customer_service.entity.investor.Investor;
import com.nexora.bank.customer_service.entity.investor.InvestorAccount;
import com.nexora.bank.customer_service.entity.investor.InvestorAddress;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Output của Processor: 1 investor hợp lệ kèm account/address đã map sẵn,
 * SẴN SÀNG để Writer persist theo đúng thứ tự FK.
 */
@Getter
@Builder
public class InvestorOnboardingResult {
    private Investor investor;
    private InvestorAddress address;
    private InvestorAccount account; // có thể null nếu CSV không có productId

    // Dùng khi cần log lại raw line number / source line cho audit
    private int sourceLineNumber;

    public static InvestorOnboardingResult of(Investor investor, InvestorAddress address,
                                              InvestorAccount account, int lineNumber) {
        return InvestorOnboardingResult.builder()
                .investor(investor)
                .address(address)
                .account(account)
                .sourceLineNumber(lineNumber)
                .build();
    }
}