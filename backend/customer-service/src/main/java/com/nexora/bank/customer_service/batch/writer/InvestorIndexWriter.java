package com.nexora.bank.customer_service.batch.writer;

import com.nexora.bank.customer_service.document.InvestorDocument;
import com.nexora.bank.customer_service.repository.elasticsearch.InvestorSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InvestorIndexWriter
        implements ItemWriter<InvestorDocument> {

    private final InvestorSearchRepository searchRepository;

    @Override
    public void write(
            Chunk<? extends InvestorDocument> chunk
    ) {
        searchRepository.saveAll(chunk.getItems());
    }
}