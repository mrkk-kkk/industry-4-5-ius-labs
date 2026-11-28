package ua.kneu.creditconclusion.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Позичальник: юридична особа, щодо якої формується кредитний висновок. */
@Entity
@Table(name = "borrower")
@Getter
@Setter
@NoArgsConstructor
public class Borrower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Код ЄДРПОУ (8 цифр) або інший реєстраційний код (10 цифр). */
    @Column(nullable = false, unique = true, length = 10)
    private String edrpou;

    @Column(nullable = false, length = 200)
    private String name;

    /** Організаційно-правова форма: ТОВ, ПП, АТ тощо. */
    @Column(name = "legal_form", length = 20)
    private String legalForm;

    /** Основний вид діяльності за КВЕД. */
    @Column(length = 10)
    private String kved;

    @Column(nullable = false)
    private boolean resident = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("periodEnd DESC")
    private List<FinancialStatement> statements = new ArrayList<>();

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void addStatement(FinancialStatement statement) {
        statements.add(statement);
        statement.setBorrower(this);
    }
}
