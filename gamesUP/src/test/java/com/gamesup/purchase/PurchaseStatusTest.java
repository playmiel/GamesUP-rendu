package com.gamesup.purchase;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PurchaseStatusTest {

	@ParameterizedTest
	@CsvSource({
			"PENDING, PAID, true",
			"PENDING, CANCELLED, true",
			"PENDING, DELIVERED, false",
			"PAID, DELIVERED, true",
			"PAID, CANCELLED, true",
			"PAID, PENDING, false",
			"DELIVERED, CANCELLED, false",
			"CANCELLED, PAID, false"})
	void canTransitionTo(PurchaseStatus from, PurchaseStatus to, boolean expected) {
		assertThat(from.canTransitionTo(to)).isEqualTo(expected);
	}

	@Test
	void totalIsSumOfLineSubtotals() {
		Purchase purchase = new Purchase();
		purchase.addLine(new PurchaseLine(null, 2, new java.math.BigDecimal("10.50")));
		purchase.addLine(new PurchaseLine(null, 1, new java.math.BigDecimal("4.00")));
		assertThat(purchase.getTotal()).isEqualByComparingTo("25.00");
		assertThat(purchase.getLines()).allMatch(line -> line.getPurchase() == purchase);
	}
}
