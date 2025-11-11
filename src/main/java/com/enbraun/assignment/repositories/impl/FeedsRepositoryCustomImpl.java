package com.enbraun.assignment.repositories.impl;

import com.enbraun.assignment.dto.CursorDto;
import com.enbraun.assignment.dto.FeedsResponseDto;
import com.enbraun.assignment.emums.CategoryEnum;
import com.enbraun.assignment.emums.SegmentEnum;
import com.enbraun.assignment.entity.Feeds;
import com.enbraun.assignment.entity.Users;
import com.enbraun.assignment.repositories.FeedsRepositoryCustom;
import com.enbraun.assignment.repositories.UsersRepository;
import com.enbraun.assignment.utils.FeedsServiceUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FeedsRepositoryCustomImpl implements FeedsRepositoryCustom {

    private final EntityManager em;
    private final UsersRepository usersRepository;
    private final FeedsServiceUtils feedsServiceUtils;

    @Override
    public Page<FeedsResponseDto> fetchFeedData(Long userId, String region, SegmentEnum segment, String cursor, Pageable pageable) {

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        List<CategoryEnum> categories = feedsServiceUtils.getCategoriesForSegment(segment, user);
        CursorDto cursorDto = feedsServiceUtils.getCursor(cursor);
        Double score = cursorDto.getPersonalisedScore();
        Instant ts = cursorDto.getTs();
        Long feedId = cursorDto.getId();
        Instant createdAtGreaterThanEqualTo = segment.getCreateTsGreaterThan();

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<FeedsResponseDto> cq = cb.createQuery(FeedsResponseDto.class);

        Root<Feeds> f = cq.from(Feeds.class);
        Root<Users> u = cq.from(Users.class);

        Expression<Double> globalScoreExpr = f.get("globalScore");
        Expression<Double> coalescedScore = cb.coalesce(globalScoreExpr, 0.0).as(Double.class);;

        Predicate categoryMatch = cb.and(
                cb.isNotNull(f.get("category")),
                cb.isNotNull(u.get("preferredCategory")),
                cb.equal(f.get("category"), u.get("preferredCategory")),
                cb.isNotNull(globalScoreExpr)
        );

        Expression<Double> boostedExpr = cb.<Double>selectCase()
                .when(categoryMatch, cb.prod(coalescedScore, 1.1d).as(Double.class))
                .otherwise(coalescedScore);

        // Projection → FeedsResponseDto(f, boosted)
        cq.select(cb.construct(
                FeedsResponseDto.class,
                f,
                boostedExpr
        ));


        List<Predicate> where = new ArrayList<>();
        where.add(cb.equal(u.get("id"), userId));
        where.add(cb.equal(f.get("region"), region));
        where.add(cb.greaterThanOrEqualTo(f.get("createdAt"), createdAtGreaterThanEqualTo));
        if (categories != null && !categories.isEmpty()) {
            CriteriaBuilder.In<CategoryEnum> in = cb.in(f.get("category"));
            for (CategoryEnum c : categories) in.value(c);
            where.add(in);
        }
        if (score != null || ts != null || feedId != null) {
            Predicate p1 = cb.lessThan(boostedExpr, score != null ? score : Double.POSITIVE_INFINITY);
            Predicate p2 = cb.and(
                    cb.equal(boostedExpr, score != null ? score : Double.POSITIVE_INFINITY),
                    cb.lessThan(f.get("createdAt"), ts != null ? ts : Instant.MAX)
            );

//            Predicate p3 = cb.and(
//                    cb.equal(coalescedScore, score != null ? score : coalescedScore),
//                    cb.equal(f.get("createdAt"), ts != null ? ts : Instant.MIN),
//                    cb.lessThan(f.get("id"), feedId != null ? feedId : Long.MAX_VALUE)
//            );

            where.add(cb.or(p1, p2));
        }
        cq.where(where.toArray(new Predicate[0]));


        cq.orderBy(
                cb.desc(boostedExpr),
                cb.desc(f.get("createdAt")),
                cb.desc(f.get("id"))
        );

        TypedQuery<FeedsResponseDto> query = em.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<FeedsResponseDto> content = query.getResultList();

        return new PageImpl<>(content, pageable, 0L); // I am using total as 0 cz in out case we are not returning total in response
    }
}
