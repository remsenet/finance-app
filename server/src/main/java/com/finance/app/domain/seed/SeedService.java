package com.finance.app.domain.seed;

import com.finance.app.domain.asset.Asset;
import com.finance.app.domain.asset.AssetRepository;
import com.finance.app.domain.asset.AssetType;
import com.finance.app.domain.calendar.CalendarEvent;
import com.finance.app.domain.calendar.CalendarEventRepository;
import com.finance.app.domain.goal.Goal;
import com.finance.app.domain.goal.GoalRepository;
import com.finance.app.domain.ledger.LedgerTransaction;
import com.finance.app.domain.ledger.LedgerTransactionRepository;
import com.finance.app.domain.ledger.TransactionType;
import com.finance.app.domain.rebalancing.RebalancingTarget;
import com.finance.app.domain.rebalancing.RebalancingTargetRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SeedService {

    private final AssetRepository assetRepository;
    private final LedgerTransactionRepository ledgerRepository;
    private final CalendarEventRepository calendarRepository;
    private final RebalancingTargetRepository rebalancingRepository;
    private final GoalRepository goalRepository;
    private final EntityManager entityManager;

    @Transactional
    public Map<String, Object> clearAllData(Long portfolioId) {
        if (portfolioId == null) {
            entityManager.createNativeQuery(
                    "TRUNCATE TABLE ledger_transactions, calendar_events, assets, rebalancing_targets, goals RESTART IDENTITY CASCADE"
            ).executeUpdate();
        } else {
            entityManager.createNativeQuery("DELETE FROM ledger_transactions WHERE portfolio_id = :pid").setParameter("pid", portfolioId).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM calendar_events WHERE portfolio_id = :pid").setParameter("pid", portfolioId).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM rebalancing_targets WHERE portfolio_id = :pid").setParameter("pid", portfolioId).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM goals WHERE portfolio_id = :pid").setParameter("pid", portfolioId).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM assets WHERE portfolio_id = :pid").setParameter("pid", portfolioId).executeUpdate();
        }
        entityManager.flush();
        entityManager.clear();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "cleared");
        result.put("portfolioId", portfolioId);
        result.put("message", "모든 데이터가 초기화되었습니다.");
        return result;
    }

    @Transactional
    public Map<String, Object> resetAndLoadDefaultData(Long portfolioId) {
        Long pid = portfolioId != null ? portfolioId : 1L;
        String idPrefix = pid == 1L ? "" : ("P" + pid + "-");

        // 1. 해당 포트폴리오의 기존 데이터만 정리
        clearAllData(pid);

        // 2. 기본 자산 4건 저장
        Asset stockAsset = assetRepository.save(Asset.builder()
                .portfolioId(pid)
                .assetType(AssetType.STOCK)
                .category("주식")
                .name("삼성전자 외 4종")
                .purchaseAmount(45000000L)
                .currentValue(54200000L)
                .marketPrice(55100000L)
                .taxRate(new BigDecimal("0.2200"))
                .interestRate(BigDecimal.ZERO)
                .targetDate(LocalDate.of(2026, 11, 20))
                .dDay(null)
                .build());

        Asset kbDeposit = assetRepository.save(Asset.builder()
                .portfolioId(pid)
                .assetType(AssetType.DEPOSIT)
                .category("예금")
                .name("KB Star 정기예금")
                .purchaseAmount(30000000L)
                .currentValue(31140000L)
                .marketPrice(31140000L)
                .taxRate(new BigDecimal("0.1540"))
                .interestRate(BigDecimal.ZERO)
                .targetDate(LocalDate.of(2026, 11, 25))
                .dDay(3)
                .build());

        Asset shinhanDeposit = assetRepository.save(Asset.builder()
                .portfolioId(pid)
                .assetType(AssetType.DEPOSIT)
                .category("예금")
                .name("신한 쏠편한 정기예금")
                .purchaseAmount(20000000L)
                .currentValue(20780000L)
                .marketPrice(20780000L)
                .taxRate(new BigDecimal("0.1540"))
                .interestRate(BigDecimal.ZERO)
                .targetDate(LocalDate.of(2026, 11, 23))
                .dDay(1)
                .build());

        Asset realEstateAsset = assetRepository.save(Asset.builder()
                .portfolioId(pid)
                .assetType(AssetType.REAL_ESTATE)
                .category("부동산")
                .name("오피스텔 지분 투자")
                .purchaseAmount(80000000L)
                .currentValue(88500000L)
                .marketPrice(90000000L)
                .taxRate(new BigDecimal("0.3000"))
                .interestRate(BigDecimal.ZERO)
                .targetDate(LocalDate.of(2026, 11, 15))
                .dDay(null)
                .build());

        // 3. 리밸런싱 목표 비중 3건 저장
        rebalancingRepository.saveAll(List.of(
                RebalancingTarget.builder().portfolioId(pid).assetType(AssetType.STOCK).category("주식").targetRatio(new BigDecimal("40.00")).build(),
                RebalancingTarget.builder().portfolioId(pid).assetType(AssetType.DEPOSIT).category("예금").targetRatio(new BigDecimal("40.00")).build(),
                RebalancingTarget.builder().portfolioId(pid).assetType(AssetType.REAL_ESTATE).category("부동산").targetRatio(new BigDecimal("20.00")).build()
        ));

        // 4. 목표 시뮬레이터 1건 저장
        goalRepository.save(Goal.builder()
                .portfolioId(pid)
                .goalName("내 집 마련 (수도권 아파트)")
                .targetAmount(300000000L)
                .currentSeed(100000000L)
                .monthlyContribution(2000000L)
                .expectedReturnRate(new BigDecimal("6.00"))
                .durationYears(5)
                .build());

        // 5. 금융 캘린더 일정 6건 저장
        calendarRepository.saveAll(List.of(
                CalendarEvent.builder().id(idPrefix + "CE-1").portfolioId(pid).asset(realEstateAsset).title("강남 오피스텔 월세 입금").category("부동산").flowType("income").eventType("INCOME").amount(650000L).eventDate(LocalDate.of(2026, 11, 5)).memo("11월분 임대수익 정산").isCompleted(false).build(),
                CalendarEvent.builder().id(idPrefix + "CE-2").portfolioId(pid).asset(kbDeposit).title("KB Star 정기예금 월이자").category("예금").flowType("income").eventType("INTEREST").amount(105000L).eventDate(LocalDate.of(2026, 11, 12)).memo("11월차 월이자 계좌 입금").isCompleted(false).build(),
                CalendarEvent.builder().id(idPrefix + "CE-3").portfolioId(pid).asset(stockAsset).title("삼성전자 3분기 배당금").category("주식").flowType("income").eventType("DIVIDEND").amount(361000L).eventDate(LocalDate.of(2026, 11, 14)).memo("보유 500주 분기 배당금 입금").isCompleted(false).build(),
                CalendarEvent.builder().id(idPrefix + "CE-4").portfolioId(pid).asset(stockAsset).title("삼성전자 분기 배당락일").category("주식").flowType("neutral").eventType("MATURITY").amount(0L).eventDate(LocalDate.of(2026, 11, 20)).memo("4분기 배당권리 기준일").isCompleted(false).build(),
                CalendarEvent.builder().id(idPrefix + "CE-5").portfolioId(pid).asset(null).title("신용카드 대금 결제일").category("지출").flowType("expense").eventType("EXPENSE").amount(1850000L).eventDate(LocalDate.of(2026, 11, 27)).memo("10월 사용분 자동 결제").isCompleted(false).build(),
                CalendarEvent.builder().id(idPrefix + "CE-6").portfolioId(pid).asset(null).title("주택청약 및 연금저축 자동이체").category("저축").flowType("expense").eventType("SAVING").amount(500000L).eventDate(LocalDate.of(2026, 11, 30)).memo("월 정기 저축성 이체").isCompleted(false).build()
        ));

        // 6. 상세 원장 거래 내역 10건 저장
        ledgerRepository.saveAll(List.of(
                LedgerTransaction.builder().id(idPrefix + "TX-20261114-01").portfolioId(pid).asset(stockAsset).category("주식").transactionType(TransactionType.DIVIDEND).typeDisplay("배당").name("삼성전자 (005930)").amount(361000L).unitPrice(null).quantity("500주").tax(55590L).settledAmount(305410L).memo("2026년 3분기 정기배당금 지급").status("완료").transactionDate(LocalDate.of(2026, 11, 14)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261112-02").portfolioId(pid).asset(kbDeposit).category("예금").transactionType(TransactionType.INTEREST).typeDisplay("이자").name("KB Star 정기예금").amount(105000L).unitPrice(null).quantity("연 4.2%").tax(16170L).settledAmount(88830L).memo("11월차 정기 월이자 입금").status("완료").transactionDate(LocalDate.of(2026, 11, 12)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261110-03").portfolioId(pid).asset(null).category("주식").transactionType(TransactionType.BUY).typeDisplay("매수").name("현대차 (005380)").amount(5200000L).unitPrice(260000L).quantity("20주").tax(1250L).settledAmount(5201250L).memo("가치주 포트폴리오 추가 분할 매수").status("완료").transactionDate(LocalDate.of(2026, 11, 10)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261105-04").portfolioId(pid).asset(realEstateAsset).category("부동산").transactionType(TransactionType.INTEREST).typeDisplay("이자").name("강남 오피스텔 지분 투자").amount(650000L).unitPrice(null).quantity("1개 호실 (지분 25%)").tax(65000L).settledAmount(585000L).memo("11월 임대차 월세 배당 정산금").status("완료").transactionDate(LocalDate.of(2026, 11, 5)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261028-05").portfolioId(pid).asset(null).category("주식").transactionType(TransactionType.SELL).typeDisplay("매도").name("SK하이닉스 (000660)").amount(9800000L).unitPrice(196000L).quantity("50주").tax(17640L).settledAmount(9782360L).memo("목표가 달성 차익 실현 (수익률 28%)").status("완료").transactionDate(LocalDate.of(2026, 10, 28)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261020-06").portfolioId(pid).asset(shinhanDeposit).category("예금").transactionType(TransactionType.BUY).typeDisplay("매수").name("신한 쏠편한 정기예금").amount(20000000L).unitPrice(null).quantity("1년 만기 (연 3.85%)").tax(0L).settledAmount(20000000L).memo("단기 여유자금 안정형 정기예금 신규 예치").status("완료").transactionDate(LocalDate.of(2026, 10, 20)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20261015-07").portfolioId(pid).asset(null).category("부동산").transactionType(TransactionType.BUY).typeDisplay("매수").name("판교 오피스 공모 리츠").amount(15000000L).unitPrice(5000L).quantity("3,000주").tax(3000L).settledAmount(15003000L).memo("상업용 우량 오피스 지분 분산 투자").status("완료").transactionDate(LocalDate.of(2026, 10, 15)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20260930-08").portfolioId(pid).asset(null).category("예금").transactionType(TransactionType.SELL).typeDisplay("매도").name("하나 하나의정기예금").amount(10000000L).unitPrice(null).quantity("12개월 만기").tax(0L).settledAmount(10000000L).memo("예금 만기 도래에 따른 원금 자동 해지 회수").status("완료").transactionDate(LocalDate.of(2026, 9, 30)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20260930-09").portfolioId(pid).asset(null).category("예금").transactionType(TransactionType.INTEREST).typeDisplay("이자").name("하나 하나의정기예금").amount(400000L).unitPrice(null).quantity("만기 이자 정산").tax(61600L).settledAmount(338400L).memo("정기예금 만기 이자 수취").status("완료").transactionDate(LocalDate.of(2026, 9, 30)).build(),
                LedgerTransaction.builder().id(idPrefix + "TX-20260915-10").portfolioId(pid).asset(null).category("부동산").transactionType(TransactionType.SELL).typeDisplay("매도").name("마포 원룸 개발 펀드").amount(30000000L).unitPrice(null).quantity("지분 청산").tax(750000L).settledAmount(29250000L).memo("PF 사업장 준공 및 분양 완료에 따른 투자금 회수").status("완료").transactionDate(LocalDate.of(2026, 9, 15)).build()
        ));

        // 7. 해당 포트폴리오 최신 전체 데이터 반환
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("portfolioId", pid);
        result.put("assets", assetRepository.findByPortfolioIdOrderByCreatedAtDesc(pid));
        result.put("ledgerTransactions", ledgerRepository.findByPortfolioIdOrderByTransactionDateDescCreatedAtDesc(pid));
        result.put("calendarEvents", calendarRepository.findByPortfolioIdOrderByEventDateAsc(pid));
        result.put("rebalancingTargets", rebalancingRepository.findByPortfolioId(pid));
        result.put("goal", goalRepository.findFirstByPortfolioIdOrderByIdAsc(pid).orElse(null));
        return result;
    }
}
