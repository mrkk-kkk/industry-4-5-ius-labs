package ua.kneu.creditconclusion.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.kneu.creditconclusion.entity.Borrower;
import ua.kneu.creditconclusion.entity.FinancialStatement;
import ua.kneu.creditconclusion.entity.PeriodType;
import ua.kneu.creditconclusion.repository.BorrowerRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Вигадані демо-дані для порожньої БД. Три позичальники з різним фінансовим станом:
 * стабільний, із високим борговим навантаженням і без актуальної річної звітності.
 */
@Configuration
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DataSeeder {

    @Bean
    CommandLineRunner seed(BorrowerRepository borrowerRepository) {
        return args -> {
            if (borrowerRepository.count() > 0) {
                return;
            }
            int y = LocalDate.now().getYear();

            Borrower agro = borrower("99000001", "«Агросвіт Плюс»", "ТОВ", "01.11");
            agro.addStatement(annual(y - 2, "74100000", "10200000", "5400000", "64000000", "28000000", "14900000", "20100000", "33000000"));
            agro.addStatement(annual(y - 1, "86400000", "12300000", "6900000", "71500000", "32800000", "15100000", "18600000", "39900000"));

            Borrower bud = borrower("99000002", "«Будмонтаж-Схід»", "ПП", "41.20");
            bud.addStatement(annual(y - 2, "58300000", "6000000", "1200000", "59000000", "25500000", "21000000", "24000000", "10300000"));
            bud.addStatement(annual(y - 1, "52700000", "4100000", "350000", "61200000", "24900000", "23400000", "26800000", "9800000"));

            Borrower logistic = borrower("99000003", "«Логістик Трейд»", "ТОВ", "49.41");
            logistic.addStatement(annual(y - 3, "31000000", "3900000", "1500000", "22000000", "12500000", "8100000", "7500000", "9800000"));
            logistic.addStatement(statement(LocalDate.of(y - 1, 9, 30), PeriodType.QUARTERLY,
                    "24600000", "2700000", "900000", "23400000", "13200000", "8900000", "8200000", "10400000"));

            borrowerRepository.save(agro);
            borrowerRepository.save(bud);
            borrowerRepository.save(logistic);
        };
    }

    private static Borrower borrower(String edrpou, String name, String legalForm, String kved) {
        Borrower b = new Borrower();
        b.setEdrpou(edrpou);
        b.setName(name);
        b.setLegalForm(legalForm);
        b.setKved(kved);
        b.setResident(true);
        return b;
    }

    private static FinancialStatement annual(int year, String... v) {
        return statement(LocalDate.of(year, 12, 31), PeriodType.ANNUAL, v);
    }

    /** Порядок значень: revenue, ebitda, netProfit, totalAssets, currentAssets, currentLiabilities, totalDebt, equity. */
    private static FinancialStatement statement(LocalDate end, PeriodType type, String... v) {
        FinancialStatement s = new FinancialStatement();
        s.setPeriodEnd(end);
        s.setPeriodType(type);
        s.setRevenue(new BigDecimal(v[0]));
        s.setEbitda(new BigDecimal(v[1]));
        s.setNetProfit(new BigDecimal(v[2]));
        s.setTotalAssets(new BigDecimal(v[3]));
        s.setCurrentAssets(new BigDecimal(v[4]));
        s.setCurrentLiabilities(new BigDecimal(v[5]));
        s.setTotalDebt(new BigDecimal(v[6]));
        s.setEquity(new BigDecimal(v[7]));
        return s;
    }
}
