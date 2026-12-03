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
@Table(name = "lastElectricityRead")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LastElectricityRead {

    public LastElectricityRead(int t180, int t280, LocalDate date) {
        this.t180 = t180;
        this.t280 = t280;
        this.date = date;
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int t180;
    private int t280;
    private LocalDate date;
    @Column(name = "year_month", unique = true)
    private String yearMonth;

    @PrePersist
    @PreUpdate
    private void updateYearMonth() {
        this.yearMonth = date == null ? null : date.toString().substring(0, 7);
    }
}
