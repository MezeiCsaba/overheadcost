package overheadcost.overheadcost.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "lastgas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LastGasModel {
    public LastGasModel(LocalDate of, int i, boolean b) {
        this.date = of;
        this.gas = i;
        this.isGasMeterReplacement = b;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate date;
    private int gas;
    private Boolean isGasMeterReplacement;
    @Column(name = "year_month", unique = true)
    private String yearMonth;

    @PrePersist
    @PreUpdate
    private void updateYearMonth() {
        this.yearMonth = date == null ? null : date.toString().substring(0, 7);
    }
}
