package com.sanedge.repository.merchant;

import com.sanedge.domain.requests.merchant.FindAllMerchants;
import com.sanedge.domain.response.api.PagedResult;
import com.sanedge.entity.Merchant;

import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MerchantQueryRepository implements PanacheRepository<Merchant> {

    public Uni<PagedResult<Merchant>> findMerchants(FindAllMerchants req) {
        int page = req.getPage() != null && req.getPage() > 0 ? req.getPage() - 1 : 0;
        int size = req.getPageSize() != null && req.getPageSize() > 0 ? req.getPageSize() : 10;
        String keyword = (req.getSearch() != null && !req.getSearch().trim().isEmpty()) ? req.getSearch().trim() : null;

        var query = """
                    ?1 IS NULL
                    OR LOWER(name) LIKE LOWER(CONCAT('%', ?1, '%'))
                    OR LOWER(description) LIKE LOWER(CONCAT('%', ?1, '%'))
                    OR LOWER(address) LIKE LOWER(CONCAT('%', ?1, '%'))
                    OR LOWER(contactEmail) LIKE LOWER(CONCAT('%', ?1, '%'))
                    OR LOWER(contactPhone) LIKE LOWER(CONCAT('%', ?1, '%'))
                    ORDER BY createdAt ASC
                """;

        var panacheQuery = find(query, keyword)
                .page(page, size);

        return Uni.combine().all().unis(panacheQuery.list(), panacheQuery.count())
                .asTuple()
                .map(tuple -> new PagedResult<>(tuple.getItem1(), tuple.getItem2().intValue()));
    }

    public Uni<PagedResult<Merchant>> findActiveMerchants(FindAllMerchants req) {
        int page = req.getPage() != null && req.getPage() > 0 ? req.getPage() - 1 : 0;
        int size = req.getPageSize() != null && req.getPageSize() > 0 ? req.getPageSize() : 10;
        String keyword = (req.getSearch() != null && !req.getSearch().trim().isEmpty()) ? req.getSearch().trim() : null;

        var query = """
                    deletedAt IS NULL
                    AND (?1 IS NULL
                        OR LOWER(name) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(description) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(address) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(contactEmail) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(contactPhone) LIKE LOWER(CONCAT('%', ?1, '%')))
                    ORDER BY createdAt ASC
                """;

        var panacheQuery = find(query, keyword)
                .page(page, size);

        return Uni.combine().all().unis(panacheQuery.list(), panacheQuery.count())
                .asTuple()
                .map(tuple -> new PagedResult<>(tuple.getItem1(), tuple.getItem2().intValue()));
    }

    public Uni<PagedResult<Merchant>> findTrashedMerchants(FindAllMerchants req) {
        int page = req.getPage() != null && req.getPage() > 0 ? req.getPage() - 1 : 0;
        int size = req.getPageSize() != null && req.getPageSize() > 0 ? req.getPageSize() : 10;
        String keyword = (req.getSearch() != null && !req.getSearch().trim().isEmpty()) ? req.getSearch().trim() : null;

        var query = """
                    deletedAt IS NOT NULL
                    AND (?1 IS NULL
                        OR LOWER(name) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(description) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(address) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(contactEmail) LIKE LOWER(CONCAT('%', ?1, '%'))
                        OR LOWER(contactPhone) LIKE LOWER(CONCAT('%', ?1, '%')))
                    ORDER BY deletedAt DESC
                """;

        var panacheQuery = find(query, keyword)
                .page(page, size);

        return Uni.combine().all().unis(panacheQuery.list(), panacheQuery.count())
                .asTuple()
                .map(tuple -> new PagedResult<>(tuple.getItem1(), tuple.getItem2().intValue()));
    }

    public Uni<Merchant> findMerchantById(Long merchantId) {
        return find("id = ?1 AND deletedAt IS NULL", merchantId).firstResult();
    }

    public Uni<Merchant> findByUserId(Long userId) {
        return find("userId = ?1 AND deletedAt IS NULL", userId).firstResult();
    }
}
