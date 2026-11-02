package com.gamesup.purchase;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
public class Purchase extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PurchaseStatus status = PurchaseStatus.PENDING;

	@Column(nullable = false)
	private boolean archived;

	@OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<PurchaseLine> lines = new ArrayList<>();

	public Purchase(User user) {
		this.user = user;
	}

	public void addLine(PurchaseLine line) {
		line.setPurchase(this);
		lines.add(line);
	}

	public BigDecimal getTotal() {
		return lines.stream()
				.map(PurchaseLine::getSubtotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	@PrePersist
	void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
